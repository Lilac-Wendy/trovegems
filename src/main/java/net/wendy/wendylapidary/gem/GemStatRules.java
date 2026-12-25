package net.wendy.wendylapidary.gem;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class GemStatRules {

    public static final ResourceLocation FILE =
            ResourceLocation.fromNamespaceAndPath("wendylapidary", "gem_stat_rules.json");

    private static volatile Map<GemElement, Set<ResourceLocation>> ALLOWED = loadFallback();

    private GemStatRules() {}

    public static boolean isAllowed(GemElement element, ResourceLocation statId) {
        return ALLOWED.getOrDefault(element, Set.of()).contains(statId);
    }

    public static Set<ResourceLocation> allowedFor(GemElement element) {
        return ALLOWED.getOrDefault(element, Set.of());
    }

    public static void reload(ResourceManager manager) {
        ALLOWED = load(manager);
    }

    private static Map<GemElement, Set<ResourceLocation>> loadFallback() {
        String path = "/data/wendylapidary/gem_stat_rules.json";
        try (InputStream in = GemStatRules.class.getResourceAsStream(path)) {
            if (in == null) {
                return Map.of();
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return finalizeMap(parseFrom(JsonParser.parseReader(reader).getAsJsonObject()));
            }
        } catch (Exception e) {
            return Map.of();
        }
    }

    private static Map<GemElement, Set<ResourceLocation>> load(ResourceManager manager) {
        Map<GemElement, Set<ResourceLocation>> merged = new EnumMap<>(GemElement.class);
        for (Map.Entry<GemElement, Set<ResourceLocation>> entry : loadFallback().entrySet()) {
            merged.put(entry.getKey(), new HashSet<>(entry.getValue()));
        }
        for (Resource resource : manager.getResourceStack(FILE)) {
            try (Reader reader = resource.openAsReader()) {
                Map<GemElement, Set<ResourceLocation>> parsed =
                        parseFrom(JsonParser.parseReader(reader).getAsJsonObject());
                for (Map.Entry<GemElement, Set<ResourceLocation>> entry : parsed.entrySet()) {
                    merged.put(entry.getKey(), new HashSet<>(entry.getValue()));
                }
            } catch (Exception e) {
                throw new RuntimeException(
                        "Failure to read " + FILE + " of " + resource.sourcePackId() + ": " + e.getMessage(), e);
            }
        }
        return finalizeMap(merged);
    }

    private static Map<GemElement, Set<ResourceLocation>> finalizeMap(Map<GemElement, Set<ResourceLocation>> source) {
        Map<GemElement, Set<ResourceLocation>> result = new EnumMap<>(GemElement.class);
        source.forEach((element, stats) ->
                result.put(element, Collections.unmodifiableSet(new HashSet<>(stats))));
        return Collections.unmodifiableMap(result);
    }

    private static Map<GemElement, Set<ResourceLocation>> parseFrom(JsonObject root) {
        Map<GemElement, Set<ResourceLocation>> map = new EnumMap<>(GemElement.class);
        JsonObject rules = GsonHelper.getAsJsonObject(root, "rules");
        for (Map.Entry<String, JsonElement> entry : rules.entrySet()) {
            GemElement element;
            try {
                element = GemElement.valueOf(entry.getKey().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                continue;
            }
            Set<ResourceLocation> stats = new HashSet<>();
            for (JsonElement statEl : entry.getValue().getAsJsonArray()) {
                String s = statEl.getAsString();
                ResourceLocation id = s.contains(":")
                        ? ResourceLocation.parse(s)
                        : ResourceLocation.fromNamespaceAndPath("wendylapidary", s);
                stats.add(id);
            }
            map.put(element, stats);
        }
        return map;
    }

    public static final class ReloadListener
            extends SimplePreparableReloadListener<Map<GemElement, Set<ResourceLocation>>> {

        @Override
        protected Map<GemElement, Set<ResourceLocation>> prepare(ResourceManager manager, ProfilerFiller profiler) {
            return load(manager);
        }

        @Override
        protected void apply(Map<GemElement, Set<ResourceLocation>> data, ResourceManager manager,
                             ProfilerFiller profiler) {
            ALLOWED = data;
        }
    }
}