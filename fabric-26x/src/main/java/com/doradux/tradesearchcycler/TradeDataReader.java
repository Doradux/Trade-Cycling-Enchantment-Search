package com.doradux.tradesearchcycler;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/** Read frozen registry data when available, otherwise local vanilla and mod datapack resources.
 * Never evaluates loot functions or creates offers in a live server world. */
final class TradeDataReader {
    private final RegistryAccess access;
    private final boolean rebalance;
    private boolean incomplete;
    private final Map<String, List<JsonObject>> cache = new HashMap<>();

    TradeDataReader(Villager villager) {
        Minecraft mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        var client = villager.level().registryAccess();
        access = server != null ? server.registryAccess() : client;
        rebalance = villager.level().enabledFeatures().contains(FeatureFlags.TRADE_REBALANCE);
        incomplete = access.lookup(Registries.TRADE_SET).isEmpty();
    }
    RegistryAccess access() { return access; }
    boolean incomplete() { return incomplete; }
    void markIncomplete() { incomplete = true; }

    List<JsonObject> trades(ResourceKey<TradeSet> key) {
        if (key == null) return List.of();
        var registry = access.lookup(Registries.TRADE_SET);
        if (registry.isPresent()) {
            var set = registry.get().get(key.identifier());
            if (set.isPresent()) {
                List<JsonObject> result = new ArrayList<>();
                var ops = RegistryOps.create(JsonOps.INSTANCE, access);
                PlatformTradeData.trades(set.get().value()).stream().limit(2048).forEach(holder -> {
                    var json = VillagerTrade.CODEC.encodeStart(ops, holder.value()).result();
                    if (json.isPresent() && json.get().isJsonObject()) result.add(json.get().getAsJsonObject());
                    else incomplete = true;
                });
                return result;
            }
        }
        incomplete = true;
        JsonObject data = last("trade_set", key.identifier());
        if (data == null) return List.of();
        List<JsonObject> result = new ArrayList<>();
        resolve(data.get("trades"), new HashSet<>(), result, 0);
        return result;
    }

    private void resolve(JsonElement value, Set<String> visiting, List<JsonObject> out, int depth) {
        if (value == null || value.isJsonNull() || depth > 12 || out.size() >= 2048) return;
        if (value.isJsonArray()) {
            for (var element : value.getAsJsonArray()) resolve(element, visiting, out, depth + 1);
            return;
        }
        if (value.isJsonObject()) {
            var object = value.getAsJsonObject();
            if (object.has("id")) resolve(object.get("id"), visiting, out, depth + 1);
            else if (object.has("gives") && object.has("wants")) out.add(object);
            return;
        }
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) return;
        String id = value.getAsString();
        boolean tag = id.startsWith("#");
        Identifier key = Identifier.tryParse(tag ? id.substring(1) : id);
        if (key == null || !visiting.add(id)) return;
        try {
            if (tag) {
                List<JsonElement> items = new ArrayList<>();
                for (var json : all("tags/villager_trade", key)) {
                    if (json.has("replace") && json.get("replace").getAsBoolean()) items.clear();
                    if (json.has("values") && json.get("values").isJsonArray())
                        json.getAsJsonArray("values").forEach(items::add);
                }
                for (var item : items) resolve(item, visiting, out, depth + 1);
            } else {
                var json = last("villager_trade", key);
                if (json != null) out.add(json);
                else incomplete = true;
            }
        } finally { visiting.remove(id); }
    }

    private JsonObject last(String directory, Identifier key) {
        List<JsonObject> values = all(directory, key);
        return values.isEmpty() ? null : values.getLast();
    }
    private List<JsonObject> all(String directory, Identifier key) {
        String path = directory + "/" + key.getPath() + ".json";
        String cacheKey = key.getNamespace() + ":" + path;
        return cache.computeIfAbsent(cacheKey, ignored -> {
            List<JsonObject> out = new ArrayList<>();
            String resource = "data/" + key.getNamespace() + "/" + path;
            try {
                var supplier = PlatformTradeData.vanillaResources().getResource(
                        PackType.SERVER_DATA, Identifier.fromNamespaceAndPath(key.getNamespace(), path));
                if (supplier != null) read(supplier.get(), out);
                else read(VillagerTrade.class.getResourceAsStream("/" + resource), out);
            } catch (Exception unavailable) { incomplete = true; }
            if (rebalance) read(VillagerTrade.class.getResourceAsStream(
                    "/data/minecraft/datapacks/trade_rebalance/" + resource), out);
            for (var mod : FabricLoader.getInstance().getAllMods()) {
                if (mod.getMetadata().getId().equals("minecraft")) continue;
                try {
                    var file = mod.findPath(resource);
                    if (file.isPresent() && Files.isRegularFile(file.get())) read(Files.newInputStream(file.get()), out);
                } catch (Exception unavailable) { incomplete = true; }
            }
            return List.copyOf(out);
        });
    }
    private void read(InputStream input, List<JsonObject> out) {
        if (input == null) return;
        try (var stream = input; var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            var value = JsonParser.parseReader(reader);
            if (value.isJsonObject()) out.add(value.getAsJsonObject());
            else incomplete = true;
        } catch (Exception unavailable) { incomplete = true; }
    }
}
