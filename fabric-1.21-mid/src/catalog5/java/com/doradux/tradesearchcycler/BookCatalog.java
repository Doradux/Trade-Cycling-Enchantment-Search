package com.doradux.tradesearchcycler;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffers;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

final class BookCatalog {
    record Book(ResourceLocation id, Holder<Enchantment> enchantment, net.minecraft.tags.TagKey<Enchantment> tag, int level, String label,
                String modName, String searchText, ItemStack icon) { }

    static List<Book> build(net.minecraft.tags.TagKey<Enchantment> tag, int minimum, int maximum) {
        var level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<Book> books = new ArrayList<>();
        registry.listElements().forEach(holder -> {
            if (!holder.is(tag)) return;
            ResourceLocation id = holder.key().location();
            String modName = PlatformModNames.displayName(id.getNamespace());
            for (int enchantmentLevel = Math.max(minimum, holder.value().getMinLevel()); enchantmentLevel <= Math.min(maximum, holder.value().getMaxLevel()); enchantmentLevel++) {
                ItemStack icon = new ItemStack(Items.ENCHANTED_BOOK);
                var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                stored.set(holder, enchantmentLevel);
                icon.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
                String label = Enchantment.getFullname(holder, enchantmentLevel).getString();
                books.add(new Book(id, holder, tag, enchantmentLevel, label, modName,
                        normalize(label + " " + id + " " + modName), icon));
            }
        });
        books.sort(Comparator.comparing(Book::label, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(book -> book.id().toString()).thenComparingInt(Book::level));
        return List.copyOf(books);
    }

    static boolean tradeable(Book book) { return book.enchantment().is(book.tag()); }

    static boolean contains(MerchantOffers offers, Book book) {
        for (var offer : offers) {
            ItemStack item = offer.getResult();
            if (offer.isOutOfStock() || item.isEmpty()) continue;
            var enchantments = item.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (enchantments.getLevel(book.enchantment()) == book.level()) return true;
        }
        return false;
    }

    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).trim();
    }
}
