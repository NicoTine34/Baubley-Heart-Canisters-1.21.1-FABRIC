package pw.smto.bhc.common.util;

import com.google.gson.*;
import java.io.Reader;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import pw.smto.bhc.common.BaubleyHeartCanisters;
import pw.smto.bhc.common.Registry;
import pw.smto.bhc.common.config.BHCConfig;

public class CobblemonDrops implements ModInitializer {
    private static final String ENTITY = "com.cobblemon.mod.common.entity.pokemon.PokemonEntity";
    private static final String DEFAULTS = """
        {
          "enabled": true,
          "rarities": {
            "legendary": {
              "heart": "yellow",
              "chance": 1.0
            },
            "mythical": {
              "heart": "blue",
              "chance": 1.0
            },
            "paradox": {
              "heart": "green",
              "chance": 1.0
            },
            "alpha": {
              "heart": "red",
              "chance": 1.0
            }
           },
          "types": {
            "normal":   { "heart": "red", "chance": 0.00 },
            "fire":     { "heart": "red", "chance": 0.00 },
            "water":    { "heart": "blue", "chance": 0.00 },
            "grass":    { "heart": "green", "chance": 0.00},
            "electric": { "heart": "yellow", "chance": 0.00 },
            "ice":      { "heart": "blue", "chance": 0.00 },
            "fighting": { "heart": "red", "chance": 0.00 },
            "poison":   { "heart": "green", "chance": 0.00 },
            "ground":   { "heart": "yellow", "chance": 0.00 },
            "flying":   { "heart": "green", "chance": 0.00 },
            "psychic":  { "heart": "red", "chance": 0.00 },
            "bug":      { "heart": "green", "chance": 0.00 },
            "rock":     { "heart": "yellow", "chance": 0.00 },
            "ghost":    { "heart": "blue", "chance": 0.00 },
            "dragon":   { "heart": "yellow", "chance": 0.00 },
            "dark":     { "heart": "blue", "chance": 0.00 },
            "steel":    { "heart": "red", "chance": 0.00 },
            "fairy":    { "heart": "red", "chance": 0.00 }
          }
        }
        """;
    private static JsonObject cobblemon;
    private static FileTime cobblemonTime, vanillaTime;

    public void onInitialize() {
        if (FabricLoader.getInstance().isModLoaded("cobblemon")) {
            try {
                Path file = dir().resolve("cobblemon_drops.json");
                Files.createDirectories(dir());
                if (!Files.exists(file)) Files.writeString(file, DEFAULTS);
            } catch (Exception e) {
                BaubleyHeartCanisters.LOGGER.warn("Cannot create cobblemon_drops.json", e);
            }
        }
        ServerLivingEntityEvents.AFTER_DEATH.register(CobblemonDrops::afterDeath);
    }

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("bhc");
    }

    public static boolean isPokemon(Entity entity) {
        for (Class<?> c = entity.getClass(); c != null; c = c.getSuperclass())
            if (c.getName().equals(ENTITY)) return true;
        return false;
    }

    /** Reloads drops.json (vanilla mobs) when the file was edited. */
    public static void reloadVanilla() {
        try {
            Path file = dir().resolve("drops.json");
            FileTime time = Files.getLastModifiedTime(file);
            if (time.equals(vanillaTime)) return;
            vanillaTime = time;
            try (Reader r = Files.newBufferedReader(file)) {
                BHCConfig loaded = new Gson().fromJson(r, BHCConfig.class);
                if (loaded != null) BaubleyHeartCanisters.config = loaded;
            }
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Invalid drops.json, keeping previous values", e);
        }
    }

    private static void reloadCobblemon() {
        try {
            Path file = dir().resolve("cobblemon_drops.json");
            FileTime time = Files.getLastModifiedTime(file);
            if (time.equals(cobblemonTime)) return;
            cobblemonTime = time;
            try (Reader r = Files.newBufferedReader(file)) {
                cobblemon = JsonParser.parseReader(r).getAsJsonObject();
            }
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Invalid cobblemon_drops.json, keeping previous values", e);
        }
    }

    private static Object call(Object target, String method) throws Exception {
        return target.getClass().getMethod(method).invoke(target);
    }

    private static boolean hasLabel(Object pokemon, String label) throws Exception {
        for (String owner : new String[]{"getSpecies", "getForm"})
            if (((java.util.Collection<?>) call(call(pokemon, owner), "getLabels")).contains(label)) return true;
        return false;
    }

    private static boolean isAlpha(Object pokemon) {
        try {
            return (Boolean) call(pokemon, "isAlpha");
        } catch (Exception e) {
            return false; // Cobblemon < 1.8
        }
    }

    private static void roll(World world, LivingEntity entity, JsonObject rule) {
        if (ThreadLocalRandom.current().nextDouble() >= rule.get("chance").getAsDouble()) return;
        Item heart = switch (rule.get("heart").getAsString()) {
            case "red" -> Registry.Items.RED_HEART;
            case "yellow" -> Registry.Items.YELLOW_HEART;
            case "green" -> Registry.Items.GREEN_HEART;
            case "blue" -> Registry.Items.BLUE_HEART;
            default -> null;
        };
        if (heart == null) return;
        world.spawnEntity(new ItemEntity(world, entity.getX(), entity.getY(),
                entity.getZ(), new ItemStack(heart)));
    }

    private static void afterDeath(LivingEntity entity, DamageSource source) {
        World world = entity.getWorld();
        if (world.isClient || !isPokemon(entity)) return;
        if (!(source.getAttacker() instanceof PlayerEntity) && world.getClosestPlayer(entity, 128.0) == null) return;
        reloadCobblemon();
        if (cobblemon == null) return;
        try {
            if (cobblemon.has("enabled") && !cobblemon.get("enabled").getAsBoolean()) return;
            Object pokemon = call(entity, "getPokemon");
            if (!(Boolean) call(pokemon, "isWild")) return;
            if (cobblemon.has("types")) {
                JsonObject types = cobblemon.getAsJsonObject("types");
                for (Object type : (Iterable<?>) call(pokemon, "getTypes")) {
                    String name = String.valueOf(call(type, "getName")).toLowerCase(java.util.Locale.ROOT);
                    if (types.has(name)) roll(world, entity, types.getAsJsonObject(name));
                }
            }
            if (cobblemon.has("rarities")) {
                JsonObject rarities = cobblemon.getAsJsonObject("rarities");
                for (String label : new String[]{"legendary", "mythical", "paradox"})
                    if (rarities.has(label) && hasLabel(pokemon, label)) roll(world, entity, rarities.getAsJsonObject(label));
                if (rarities.has("alpha") && isAlpha(pokemon)) roll(world, entity, rarities.getAsJsonObject("alpha"));
            }
        } catch (Exception e) {
            BaubleyHeartCanisters.LOGGER.warn("Cobblemon heart drop failed", e);
        }
    }
}
