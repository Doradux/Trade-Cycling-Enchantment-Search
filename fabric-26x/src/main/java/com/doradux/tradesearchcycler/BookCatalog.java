package com.doradux.tradesearchcycler;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffers;
import java.text.Normalizer;
import java.util.*;
import java.util.function.Predicate;

final class BookCatalog {
    record Book(Identifier id, Holder<Enchantment> enchantment, Predicate<Holder<Enchantment>> allowed,
                int level, String label, String modName, String searchText, ItemStack icon) {}

    static List<Book> buildFor(RegistryAccess access, Predicate<Holder<Enchantment>> allowed, int min, int max) {
        List<Book> books = new ArrayList<>();
        access.lookupOrThrow(Registries.ENCHANTMENT).listElements().forEach(holder -> {
            if (!allowed.test(holder)) return;
            Identifier id = holder.key().identifier();
            String modName = PlatformModNames.displayName(id.getNamespace());
            for (int level = Math.max(min, holder.value().getMinLevel()); level <= Math.min(max, holder.value().getMaxLevel()); level++) {
                ItemStack icon = new ItemStack(Items.ENCHANTED_BOOK);
                var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                stored.set(holder, level);
                icon.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
                String label = Enchantment.getFullname(holder, level).getString();
                books.add(new Book(id, holder, allowed, level, label, modName,
                        normalize(label + " " + id + " " + modName), icon));
            }
        });
        books.sort(Comparator.comparing(Book::label, String.CASE_INSENSITIVE_ORDER).thenComparingInt(Book::level));
        return List.copyOf(books);
    }

    static boolean tradeable(Book book) { return book.allowed().test(book.enchantment()); }

    static boolean contains(MerchantOffers offers, Book book) {
        for (var offer : offers) {
            ItemStack item = offer.getResult();
            if (offer.isOutOfStock() || item.isEmpty()) continue;
            var stored = item.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (stored.getLevel(book.enchantment()) == book.level()) return true;
        }
        return false;
    }

    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).trim();
    }
}
