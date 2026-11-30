package com.doradux.tradesearchcycler;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.*;
import java.util.*;

final class TradeCatalog {
    record Entry(String id, int level, String label, String modName, String searchText,
                 ItemStack icon, ItemStack costA, ItemStack costB, BookCatalog.Book book) {
        boolean locked() { return !TradeRules.selectable(level); }
        boolean matches(MerchantOffer offer) {
            if (offer.isOutOfStock() || !samePayment(costA, offer.getBaseCostA()) ||
                    !samePayment(costB, offer.getCostB())) return false;
            if (book != null) {
                MerchantOffers single = new MerchantOffers();
                single.add(offer);
                return BookCatalog.contains(single, book);
            }
            return itemKey(icon).equals(itemKey(offer.getResult()));
        }
    }
    record Result(List<Entry> entries, boolean incomplete) {}
    static String normalize(String s) { return BookCatalog.normalize(s); }
    private static String key(ItemStack stack) {
        return stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
    private static String itemKey(ItemStack stack) {
        if (stack.isEmpty()) return "";
        String id = key(stack);
        for (var type : List.of(DataComponents.POTION_CONTENTS, DataComponents.STORED_ENCHANTMENTS,
                DataComponents.CUSTOM_MODEL_DATA, DataComponents.ENTITY_DATA, DataComponents.BLOCK_ENTITY_DATA)) {
            var value = stack.get(type);
            if (value != null) id += "|" + type + "=" + value;
        }
        if (stack.is(Items.FILLED_MAP)) {
            var name = stack.get(DataComponents.ITEM_NAME);
            if (name == null) name = stack.get(DataComponents.CUSTOM_NAME);
            if (name != null) id += "|name=" + name;
        }
        return id;
    }
    private static boolean samePayment(ItemStack a, ItemStack b) { return key(a).equals(key(b)); }
    private static String label(ItemStack result, ItemStack a, ItemStack b) {
        String name = result.getHoverName().getString();
        var stored = result.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        List<String> enchantments = new ArrayList<>();
        for (var e : stored.entrySet()) enchantments.add(Enchantment.getFullname(e.getKey(), e.getIntValue()).getString());
        if (!enchantments.isEmpty()) name = String.join(", ", enchantments);
        if (result.is(Items.EMERALD)) name = a.getHoverName().getString() + " -> " + name;
        return name;
    }
    private static Entry entry(MerchantOffer offer, int level, BookCatalog.Book book) {
        ItemStack icon = (book == null ? offer.getResult() : book.icon()).copy();
        ItemStack a = offer.getBaseCostA().copy(), b = offer.getCostB().copy();
        String id = itemKey(icon) + "|" + key(a) + "|" + key(b);
        String mod = book == null ? PlatformModNames.displayName(BuiltInRegistries.ITEM.getKey(icon.getItem()).getNamespace()) : book.modName();
        String name = book == null ? label(icon, a, b) : book.label();
        return new Entry(id, level, name, mod, normalize(name + " " + key(icon) + " " +
                a.getHoverName().getString() + " " + (b.isEmpty() ? "" : b.getHoverName().getString()) + " " + mod),
                icon, a, b, book);
    }
    private static void add(Map<String, Entry> out, Entry e) {
        out.merge(e.id(), e, (old, next) -> TradeRules.prefer(old.level(), next.level()) ? next : old);
    }
    private static List<Entry> sorted(Map<String, Entry> out) {
        return out.values().stream().sorted(Comparator.comparingInt((Entry e) -> e.level() == 0 ? 6 : e.level())
                .thenComparing(Entry::label, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id)).toList();
    }

    static Result build(Villager villager, MerchantOffers observed) {
        Map<String, Entry> out = new LinkedHashMap<>();
        boolean incomplete = villager == null;
        if (villager != null) {
            try {
                var reader = new TradeDataReader(villager);
                var profession = villager.getVillagerData().profession().value();
                for (int level = 1; level <= 5; level++) {
                    for (var data : reader.trades(profession.getTrades(level))) {
                        try { preview(reader, villager, data, level, out); }
                        catch (RuntimeException | LinkageError unavailable) { reader.markIncomplete(); }
                    }
                }
                incomplete = reader.incomplete();
            } catch (RuntimeException | LinkageError unavailable) { incomplete = true; }
        }
        for (var offer : observed) if (!offer.getResult().isEmpty()) add(out, entry(offer, 0, null));
        return new Result(sorted(out), incomplete);
    }

    /** Preview data rather than executing server loot functions, which may generate maps or change state. */
    private static void preview(TradeDataReader reader, Villager villager, JsonObject data, int tier, Map<String, Entry> out) {
        Boolean eligible = condition(villager, data.get("merchant_predicate"));
        if (Boolean.FALSE.equals(eligible)) return;
        boolean uncertain = eligible == null;
        var ops = RegistryOps.create(JsonOps.INSTANCE, reader.access());
        var wants = TradeCost.CODEC.parse(ops, data.get("wants")).result().orElseThrow();
        ItemCost cost = new ItemCost(wants.item(), count(data.getAsJsonObject("wants").get("count")), wants.components());
        Optional<ItemCost> additional = Optional.empty();
        if (data.has("additional_wants")) {
            var w = TradeCost.CODEC.parse(ops, data.get("additional_wants")).result().orElseThrow();
            additional = Optional.of(new ItemCost(w.item(), count(data.getAsJsonObject("additional_wants").get("count")), w.components()));
        }
        ItemStack icon = ItemStackTemplate.CODEC.parse(ops, data.get("gives")).result().orElseThrow().create();
        if (icon.isEmpty()) return;
        JsonObject enchantRandomly = null, enchantFixed = null, potionRandom = null;
        var modifiers = data.get("given_item_modifiers");
        if (modifiers != null && modifiers.isJsonArray()) for (var value : modifiers.getAsJsonArray()) {
            if (!value.isJsonObject()) { uncertain = true; continue; }
            var fn = value.getAsJsonObject();
            String type = string(fn.get("function"));
            if (type.startsWith("minecraft:")) type = type.substring(10);
            if (fn.has("conditions") && !fn.getAsJsonArray("conditions").isEmpty()) uncertain = true;
            switch (type) {
                case "enchant_randomly" -> enchantRandomly = fn;
                case "set_enchantments" -> enchantFixed = fn;
                case "exploration_map" -> icon = new ItemStack(Items.FILLED_MAP);
                case "set_name" -> {
                    var name = fn.get("name");
                    Component text = name != null && name.isJsonObject() && name.getAsJsonObject().has("translate")
                        ? Component.translatable(name.getAsJsonObject().get("translate").getAsString())
                        : Component.literal(string(name));
                    icon.set(DataComponents.ITEM_NAME, text);
                }
                case "set_potion" -> {
                    var potion = BuiltInRegistries.POTION.get(Identifier.parse(string(fn.get("id"))));
                    if (potion.isPresent()) icon.set(DataComponents.POTION_CONTENTS, new PotionContents(potion.get()));
                    else uncertain = true;
                }
                case "set_random_potion" -> potionRandom = fn;
                // The selected target is the item, not the random equipment enchantment/dye or stew effect.
                case "enchant_with_levels", "set_random_dyes", "set_stew_effect", "filtered" -> { }
                default -> uncertain = true;
            }
        }
        if (uncertain) reader.markIncomplete();
        int level = uncertain && tier == 1 ? 0 : tier;
        if (icon.is(Items.ENCHANTED_BOOK) && enchantRandomly != null) {
            JsonElement options = enchantRandomly.get("options");
            if (options == null) { reader.markIncomplete(); return; }
            for (var book : BookCatalog.buildFor(reader.access(), holder -> matchesSelector(holder, Registries.ENCHANTMENT, options), 1, Integer.MAX_VALUE))
                add(out, entry(offer(cost, additional, book.icon()), level, book));
            return;
        }
        if (icon.is(Items.ENCHANTED_BOOK) && enchantFixed != null && enchantFixed.has("enchantments")) {
            for (var e : enchantFixed.getAsJsonObject("enchantments").entrySet()) {
                int n = count(e.getValue());
                JsonPrimitive option = new JsonPrimitive(e.getKey());
                for (var book : BookCatalog.buildFor(reader.access(), holder -> matchesSelector(holder, Registries.ENCHANTMENT, option), n, n))
                    add(out, entry(offer(cost, additional, book.icon()), level, book));
            }
            return;
        }
        if (potionRandom != null) {
            JsonElement options = potionRandom.get("options");
            if (options == null) { reader.markIncomplete(); return; }
            var base = icon; var extra = additional;
            BuiltInRegistries.POTION.listElements().filter(h -> matchesSelector(h, Registries.POTION, options)).forEach(h -> {
                var variant = base.copy();
                variant.set(DataComponents.POTION_CONTENTS, new PotionContents(h));
                add(out, entry(offer(cost, extra, variant), level, null));
            });
            return;
        }
        add(out, entry(offer(cost, additional, icon), level, null));
    }
    private static MerchantOffer offer(ItemCost cost, Optional<ItemCost> additional, ItemStack icon) {
        return new MerchantOffer(cost, additional, icon.copy(), 1, 0, 0f);
    }
    private static int count(JsonElement v) {
        if (v == null || v.isJsonNull()) return 1;
        if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isNumber()) return Math.max(1, v.getAsInt());
        if (v.isJsonObject() && v.getAsJsonObject().has("min")) return count(v.getAsJsonObject().get("min"));
        return 1;
    }
    private static String string(JsonElement v) {
        return v != null && v.isJsonPrimitive() ? v.getAsString() : "";
    }
    private static <T> boolean matchesSelector(Holder<T> holder, ResourceKey<? extends net.minecraft.core.Registry<T>> registry, JsonElement options) {
        if (options == null || options.isJsonNull()) return false;
        if (options.isJsonArray()) {
            for (var o : options.getAsJsonArray()) if (matchesSelector(holder, registry, o)) return true;
            return false;
        }
        String id = string(options);
        if (id.startsWith("#")) {
            var key = Identifier.tryParse(id.substring(1));
            return key != null && holder.is(TagKey.create(registry, key));
        }
        var key = Identifier.tryParse(id);
        return key != null && holder.unwrapKey().map(k -> k.identifier().equals(key)).orElse(false);
    }
    /** Only evaluate simple, explicit villager variant predicates locally; other conditions are unknown. */
    private static Boolean condition(Villager villager, JsonElement condition) {
        if (condition == null || condition.isJsonNull()) return true;
        if (!condition.isJsonObject()) return null;
        var c = condition.getAsJsonObject();
        String type = string(c.get("condition"));
        if (type.equals("minecraft:entity_properties") && "this".equals(string(c.get("entity"))) && c.has("predicate")) {
            var predicate = c.getAsJsonObject("predicate");
            if (predicate.size() == 1 && predicate.has("predicates")) {
                var parts = predicate.getAsJsonObject("predicates");
                if (parts.size() == 1 && parts.has("minecraft:villager/variant"))
                    return matchesSelector(villager.getVillagerData().type(), Registries.VILLAGER_TYPE, parts.get("minecraft:villager/variant"));
            }
        }
        return null;
    }
    static List<Entry> withObserved(List<Entry> previous, MerchantOffers offers) {
        Map<String, Entry> out = new LinkedHashMap<>();
        previous.forEach(e -> add(out, e));
        for (var offer : offers) if (!offer.getResult().isEmpty()) add(out, entry(offer, 0, null));
        return sorted(out);
    }
    static boolean contains(MerchantOffers offers, Entry selected) {
        for (var offer : offers) if (selected.matches(offer)) return true;
        return false;
    }
}
