package net.wendy.trovegems.gem;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GemStatCatalog {

    /** Lido de cada pack: data/trovegems/gem_stats.json. */
    public static final ResourceLocation FILE =
            ResourceLocation.fromNamespaceAndPath("trovegems", "gem_stats.json");

    private static volatile Map<ResourceLocation, GemStatDef> STATS = loadFallback();

    private GemStatCatalog() {}

    public static Map<ResourceLocation, GemStatDef> all() {
        return STATS;
    }

    public static GemStatDef get(ResourceLocation id) {
        return STATS.get(id);
    }

    public static boolean contains(ResourceLocation id) {
        return STATS.containsKey(id);
    }

    /** Recarrega o catalogo a partir dos packs ativos (usado por /trovegems reload). */
    public static void reload(ResourceManager manager) {
        STATS = load(manager);
    }

    /** Le os defaults embutidos no jar (data/trovegems/gem_stats.json). */
    private static Map<ResourceLocation, GemStatDef> loadFallback() {
        String path = "/data/trovegems/gem_stats.json";
        try (InputStream in = GemStatCatalog.class.getResourceAsStream(path)) {
            if (in == null) return Map.of();
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return parseFrom(JsonParser.parseReader(reader).getAsJsonObject());
            }
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static Map<ResourceLocation, GemStatDef> load(ResourceManager manager) {
        Map<ResourceLocation, GemStatDef> merged = new LinkedHashMap<>(loadFallback());
        for (Resource resource : manager.getResourceStack(FILE)) {
            try (Reader reader = resource.openAsReader()) {
                merged.putAll(parseFrom(JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception e) {
                throw new RuntimeException(
                        "Failure to read " + FILE + " of " + resource.sourcePackId() + ": " + e.getMessage(), e);
            }
        }
        return Collections.unmodifiableMap(merged);
    }

    private static Map<ResourceLocation, GemStatDef> parseFrom(JsonObject root) {
        Map<ResourceLocation, GemStatDef> map = new LinkedHashMap<>();
        JsonObject stats = GsonHelper.getAsJsonObject(root, "stats");
        for (Map.Entry<String, JsonElement> entry : stats.entrySet()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("trovegems", entry.getKey());
            GemStatDef def = GemStatDef.INNER_CODEC
                    .parse(JsonOps.INSTANCE, entry.getValue())
                    .getOrThrow(msg -> new IllegalArgumentException(
                            "Invalid Definition for " + id + ": " + msg));
            map.put(id, def.withId(id));
        }
        return Collections.unmodifiableMap(map);
    }

    public static final class ReloadListener
            extends SimplePreparableReloadListener<Map<ResourceLocation, GemStatDef>> {

        @Override
        protected Map<ResourceLocation, GemStatDef> prepare(ResourceManager manager, ProfilerFiller profiler) {
            return load(manager);
        }

        @Override
        protected void apply(Map<ResourceLocation, GemStatDef> data, ResourceManager manager,
                             ProfilerFiller profiler) {
            STATS = data;
        }
    }
}