package com.doradux.tradesearchcycler;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import java.util.*;

final class TradeCatalog {
    private static final int SAMPLES = 12;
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
    // Preserve item variants that distinguish trades; do not require random prices, counts or gear enchantments.
    private static String itemKey(ItemStack stack) {
        if (stack.isEmpty()) return "";
        String id = key(stack);
        for (var type : List.of(DataComponents.POTION_CONTENTS, DataComponents.STORED_ENCHANTMENTS,
                DataComponents.CUSTOM_MODEL_DATA, DataComponents.ENTITY_DATA, DataComponents.BLOCK_ENTITY_DATA)) {
            var value = stack.get(type);
            if (value != null) id += "|" + type + "=" + value;
        }
        if (stack.is(Items.FILLED_MAP) && stack.has(DataComponents.CUSTOM_NAME))
            id += "|name=" + stack.get(DataComponents.CUSTOM_NAME);
        return id;
    }
    private static boolean samePayment(ItemStack a, ItemStack b) { return key(a).equals(key(b)); }
    private static String label(ItemStack result, ItemStack a, ItemStack b) {
        String name = result.getHoverName().getString();
        var stored = result.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        List<String> enchantments = new ArrayList<>();
        for (var e : stored.entrySet()) enchantments.add(net.minecraft.world.item.enchantment.Enchantment.getFullname(e.getKey(), e.getIntValue()).getString());
        if (!enchantments.isEmpty()) name = String.join(", ", enchantments);
        // Buying and selling the same result (especially emeralds) must be distinguishable.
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
    static Result build(Villager villager, MerchantOffers observed) {
        Map<String, Entry> out = new LinkedHashMap<>();
        boolean incomplete = villager == null;
        if (villager != null) {
            var profession = villager.getVillagerData().profession().unwrapKey().orElse(null);
            var table = VillagerTrades.TRADES.get(profession);
            if (villager.level().enabledFeatures().contains(net.minecraft.world.flag.FeatureFlags.TRADE_REBALANCE))
                table = VillagerTrades.EXPERIMENTAL_TRADES.getOrDefault(profession, table);
            incomplete = table == null;
            if (table != null) {

                for (int level = 1; level <= 5; level++) {
                    var listings = table.get(level);
                    if (listings == null) continue;
                    for (int index = 0; index < listings.length; index++) {
                        var listing = listings[index];
                        if (listing instanceof TradeListingMetadata metadata) {
                            if (metadata.tradeSearch$bookTag() != null) {
                                for (var book : BookCatalog.build(metadata.tradeSearch$bookTag(), metadata.tradeSearch$bookMin(), metadata.tradeSearch$bookMax())) {
                                    int price = Math.min(64, (2 + 3 * book.level()) * (book.enchantment().is(net.minecraft.tags.EnchantmentTags.DOUBLE_TRADE_PRICE) ? 2 : 1));
                                    var offer = new MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD, price),
                                            Optional.of(new net.minecraft.world.item.trading.ItemCost(Items.BOOK)), book.icon().copy(), 12, metadata.tradeSearch$bookXp(), 0.2f);
                                    add(out, entry(offer, level, book));
                                }
                                continue;
                            }
                            MerchantOffer map = metadata.tradeSearch$previewMap();
                            if (map != null) {
                                add(out, entry(map, level, null));
                                continue;
                            }
                        }
                        boolean generated = false;
                        // Never call a server-side factory against a real server world: exploration maps
                        // and arbitrary mod trades can have side effects. Client-only samples are estimates.
                        for (int sample = 0; sample < SAMPLES; sample++) {
                            try {
                                MerchantOffer offer = listings[index].getOffer(null, villager,
                                        RandomSource.create(1009L * level + 7919L * index + sample));
                                if (offer == null || offer.getResult().isEmpty()) continue;
                                generated = true;
                                add(out, entry(offer, level, null));
                            } catch (RuntimeException | LinkageError unavailable) {
                                incomplete = true;
                                break;
                            }
                        }
                        if (!generated) incomplete = true;
                    }
                }
            }
        }
        // Observed offers are real, but their originating tier is unknown if the table did not expose them.
        for (var offer : observed) {
            if (!offer.getResult().isEmpty()) add(out, entry(offer, 0, null));
        }
        var entries = new ArrayList<>(out.values());
        entries.sort(Comparator.comparingInt((Entry e) -> e.level() == 0 ? 6 : e.level())
                .thenComparing(Entry::label, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id));
        return new Result(List.copyOf(entries), incomplete);
    }
    static List<Entry> withObserved(List<Entry> previous, MerchantOffers offers) {
        Map<String, Entry> out = new LinkedHashMap<>();
        previous.forEach(e -> add(out, e));
        for (var offer : offers) if (!offer.getResult().isEmpty()) add(out, entry(offer, 0, null));
        return out.values().stream().sorted(Comparator.comparingInt((Entry e) -> e.level() == 0 ? 6 : e.level())
                .thenComparing(Entry::label, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id)).toList();
    }

    static boolean contains(MerchantOffers offers, Entry selected) {
        for (var offer : offers) if (selected.matches(offer)) return true;
        return false;
    }
}
