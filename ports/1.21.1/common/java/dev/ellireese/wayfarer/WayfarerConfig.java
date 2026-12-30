package dev.ellireese.wayfarer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.EnumMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.PotionContents;
import org.slf4j.LoggerFactory;

public final class WayfarerConfig {
    private static final double DEFAULT_HEAD_DROP_CHANCE = 0.5;
    private static final String CONFIG_HEADER = "// Wayfarer Potions configuration";
    private static final Gson CONFIG_GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

    public enum Potion {
        HOME("home", "compass", "splashToThrowerBed"),
        RETURNING("returning", "ender_pearl", null),
        WANDERLUST("wanderlust", "chorus_fruit", "splashSharedDestination"),
        FRIENDSHIP("friendship", "ender_eye", "splashEnabled");

        public final String id;
        public final String defaultReagent;
        private final String splashSetting;

        Potion(String id, String defaultReagent, String splashSetting) {
            this.id = id;
            this.defaultReagent = defaultReagent;
            this.splashSetting = splashSetting;
        }
    }

    public record Settings(boolean enabled, ResourceLocation basePotion, ResourceLocation reagent,
                           Set<ResourceLocation> disabledDimensions, boolean clericTradeEnabled, boolean specialSplash) {
        public boolean customRecipe(Potion potion) {
            return !basePotion.equals(vanilla("awkward")) || !reagent.equals(vanilla(potion.defaultReagent));
        }
    }

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger("wayfarer");
    private static Map<Potion, Settings> settings = Map.copyOf(defaults());

    private static double playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
    private static boolean playerHeadDropsEnabled;
    private static boolean potionStackingEnabled;

    public static boolean potionStackingEnabled() {
        return potionStackingEnabled;
    }

    public static double playerHeadDropChance() {
        return playerHeadDropChance;
    }

    public static boolean playerHeadDropsEnabled() {
        return playerHeadDropsEnabled;
    }

    private WayfarerConfig() {}

    public static void load(Path directory) {
        Path file = directory.resolve("wayfarer-potions.json");
        var loaded = defaults();
        playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
        playerHeadDropsEnabled = false;
        potionStackingEnabled = false;
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(directory);
                Files.writeString(file, formatConfig(defaultConfig(loaded)),
                        StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } else {
                String original = Files.readString(file);
                var json = JsonParser.parseString(original).getAsJsonObject();
                playerHeadDropsEnabled = readBoolean(json, "playerHeadDropsEnabled", "playerHeadDropsEnabled", false);
                potionStackingEnabled = readBoolean(json, "potionStackingEnabled", "potionStackingEnabled", false);
                var chance = json.get("playerHeadDropChance");
                if (chance != null) {
                    if (chance.isJsonPrimitive() && chance.getAsJsonPrimitive().isNumber()
                            && chance.getAsDouble() >= 0 && chance.getAsDouble() <= 1) {
                        playerHeadDropChance = chance.getAsDouble();
                    } else {
                        LOGGER.warn("Invalid playerHeadDropChance. Expected a number from 0 to 1. Using 0.5.");
                    }
                }
                for (Potion potion : Potion.values()) {
                    if (!json.has(potion.id)) {
                        continue;
                    }
                    var section = json.get(potion.id);
                    if (!section.isJsonObject()) {
                        LOGGER.warn("Invalid config section {}. Using defaults.", potion.id);
                        continue;
                    }
                    var fields = section.getAsJsonObject();
                    var fallback = loaded.get(potion);
                    loaded.put(potion, new Settings(
                            readBoolean(fields, potion.id + ".enabled", "enabled", fallback.enabled()),
                            readId(fields, potion, "basePotion", fallback.basePotion()),
                            readId(fields, potion, "reagent", fallback.reagent()),
                            readDimensions(fields, potion),
                            readBoolean(fields, potion.id + ".clericTradeEnabled", "clericTradeEnabled", fallback.clericTradeEnabled()),
                            potion.splashSetting != null && readBoolean(fields, potion.id + "." + potion.splashSetting, potion.splashSetting, false)));
                }
                if (!original.stripLeading().startsWith(CONFIG_HEADER) || json.has("_notes")) {
                    updateConfigFile(file, json);
                }
            }
        } catch (IOException | com.google.gson.JsonParseException | IllegalStateException e) {
            LOGGER.warn("Could not load Wayfarer Potions config. Using defaults.", e);
            loaded = defaults();
            playerHeadDropChance = DEFAULT_HEAD_DROP_CHANCE;
            playerHeadDropsEnabled = false;
            potionStackingEnabled = false;
        }
        settings = Map.copyOf(loaded);
    }

    private static JsonObject defaultConfig(Map<Potion, Settings> defaults) {
        var config = new JsonObject();
        config.addProperty("playerHeadDropsEnabled", false);
        config.addProperty("playerHeadDropChance", DEFAULT_HEAD_DROP_CHANCE);
        config.addProperty("potionStackingEnabled", false);
        defaults.forEach((potion, values) -> {
            var section = new JsonObject();
            section.addProperty("enabled", values.enabled());
            section.addProperty("basePotion", values.basePotion().toString());
            section.addProperty("reagent", values.reagent().toString());
            section.add("disabledDimensions", new JsonArray());
            section.addProperty("clericTradeEnabled", values.clericTradeEnabled());
            if (potion.splashSetting != null) {
                section.addProperty(potion.splashSetting, values.specialSplash());
            }
            config.add(potion.id, section);
        });
        return config;
    }

    private static final Map<String, String> TOP_LEVEL_NOTES = Map.of(
            "playerHeadDropsEnabled", "Allows named heads to drop when one player kills another. Keep Inventory prevents drops. Default: false.",
            "playerHeadDropChance", "Chance per eligible kill, from 0 (never) to 1 (always). Applies only when head drops are enabled. Default: 0.5 (50%).",
            "potionStackingEnabled", "Allows stacks of up to 16. Match the setting on the client and server for consistent inventory previews. Default: false.",
            "home", "Teleports each affected player to their last recorded bed by default.",
            "returning", "Teleports each affected player to their last recorded death location.",
            "wanderlust", "Chooses a separate random destination for each player in the current dimension by default. Built-in travel is unavailable in the End.",
            "friendship", "Craft an unlinked potion with a player head. The linked player must be online and accept the request.");

    private static final Map<String, String> POTION_NOTES = Map.of(
            "enabled", "Allows brewing and use, plus any supported cleric trade or Friendship linking. Default: true.",
            "basePotion", "Potion ID for the brewing base. Default: minecraft:awkward.",
            "disabledDimensions", "Dimension IDs where the potion cannot be used or take effect, such as \"minecraft:the_nether\". Default: [].",
            "clericTradeEnabled", "Allows the Expert cleric trade, including existing offers. Friendship has no cleric trade. Default: true.",
            "splashToThrowerBed", "Sends players caught in a splash to the thrower's recorded bed. Requires a player thrower with a recorded bed. Default: false.",
            "splashSharedDestination", "Shares one Wayfarer destination per splash. The built-in End restriction and cooldown apply even with FTB Essentials. Default: false.",
            "splashEnabled", "Allows brewing Friendship with gunpowder. An unlinked splash can be bound with a head. A linked splash sends one consent request for the affected players. Default: false.");

    private static String formatConfig(JsonObject config) {
        var output = new StringBuilder(CONFIG_HEADER).append('\n')
                .append("// Edit the server config for multiplayer or this instance's config for single-player. Restart after editing.\n")
                .append("{\n");
        var fields = config.entrySet().iterator();
        while (fields.hasNext()) {
            var field = fields.next();
            String key = field.getKey();
            var value = field.getValue();
            var potion = findPotion(key);
            writeComment(output, TOP_LEVEL_NOTES.get(key));
            if (potion != null && value.isJsonObject()) {
                for (String setting : value.getAsJsonObject().keySet()) {
                    String note = setting.equals("reagent")
                            ? "Item ID for the brewing ingredient. Default: minecraft:" + potion.defaultReagent + "."
                            : POTION_NOTES.get(setting);
                    if (note != null) {
                        writeComment(output, setting + " - " + note);
                    }
                }
            }
            output.append("  ").append(CONFIG_GSON.toJson(key)).append(": ")
                    .append(CONFIG_GSON.toJson(value).replace("\n", "\n  "));
            output.append(fields.hasNext() ? ",\n\n" : "\n");
        }
        return output.append("}\n").toString();
    }

    private static void writeComment(StringBuilder output, String note) {
        if (note != null) {
            output.append("  // ").append(note).append('\n');
        }
    }

    private static Potion findPotion(String key) {
        for (var potion : Potion.values()) {
            if (potion.id.equals(key)) {
                return potion;
            }
        }
        return null;
    }

    private static void updateConfigFile(Path file, JsonObject json) {
        var updated = defaultConfig(defaults());
        for (var field : json.entrySet()) {
            String key = field.getKey();
            if (key.equals("_notes")) {
                continue;
            }
            var value = field.getValue();
            if (findPotion(key) != null && value.isJsonObject()) {
                var section = updated.getAsJsonObject(key);
                value.getAsJsonObject().entrySet().forEach(setting -> section.add(setting.getKey(), setting.getValue()));
            } else {
                updated.add(key, value);
            }
        }
        try {
            Path temporary = Files.createTempFile(file.getParent(), "wayfarer-potions-", ".tmp");
            try {
                Files.writeString(temporary, formatConfig(updated));
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not add inline Wayfarer Potions config notes to {}.", file, e);
        }
    }

    private static EnumMap<Potion, Settings> defaults() {
        var defaults = new EnumMap<Potion, Settings>(Potion.class);
        for (Potion potion : Potion.values()) {
            defaults.put(potion, new Settings(true, vanilla("awkward"), vanilla(potion.defaultReagent), Set.of(), true, false));
        }
        return defaults;
    }

    public static Settings get(Potion potion) {
        return settings.get(potion);
    }

    public static boolean enabled(Potion potion) {
        return get(potion).enabled();
    }

    public static Potion identify(ResourceLocation item, PotionContents contents) {
        ResourceLocation id = contents == null ? item
                : contents.potion().flatMap(net.minecraft.core.Holder::unwrapKey).map(net.minecraft.resources.ResourceKey::location).orElse(item);
        if (!id.getNamespace().equals("wayfarer")) {
            return null;
        }
        return switch (id.getPath()) {
            case "home" -> Potion.HOME;
            case "returning" -> Potion.RETURNING;
            case "wanderlust" -> Potion.WANDERLUST;
            case "friendship", "splash_friendship" -> Potion.FRIENDSHIP;
            default -> null;
        };
    }

    public static Potion identify(net.minecraft.world.item.ItemStack stack) {
        return identify(BuiltInRegistries.ITEM.getKey(stack.getItem()),
                stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS));
    }

    public static boolean isWayfarerPotion(net.minecraft.world.item.ItemStack stack) {
        var item = stack.getItem();
        return (item instanceof net.minecraft.world.item.PotionItem || item instanceof net.minecraft.world.item.ThrowablePotionItem)
                && identify(stack) != null;
    }

    public static boolean isDisabled(net.minecraft.world.item.ItemStack stack) {
        var potion = identify(stack);
        return potion != null && !enabled(potion);
    }

    public static boolean blockedIn(Potion potion, net.minecraft.world.level.Level level) {
        return potion != null && get(potion).disabledDimensions().contains(level.dimension().location());
    }

    public static boolean blockClericTrade(net.minecraft.world.entity.Entity merchant, net.minecraft.world.item.ItemStack stack) {
        if (!(merchant instanceof net.minecraft.world.entity.npc.Villager villager)
                || villager.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.CLERIC) {
            return false;
        }
        var potion = identify(stack);
        return potion != null && !get(potion).clericTradeEnabled();
    }

    private static boolean readBoolean(JsonObject fields, String setting, String key, boolean fallback) {
        var value = fields.get(key);
        if (value == null) {
            return fallback;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
            return value.getAsBoolean();
        }
        LOGGER.warn("Invalid {}. Using {}.", setting, fallback);
        return fallback;
    }

    private static Set<ResourceLocation> readDimensions(JsonObject fields, Potion potion) {
        var field = fields.get("disabledDimensions");
        if (field == null) {
            return Set.of();
        }
        if (!field.isJsonArray()) {
            LOGGER.warn("Invalid {}.disabledDimensions. Expected an array of dimension IDs.", potion.id);
            return Set.of();
        }
        var dimensions = new HashSet<ResourceLocation>();
        for (var value : field.getAsJsonArray()) {
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() && !value.getAsString().isBlank()) {
                var id = ResourceLocation.tryParse(value.getAsString());
                if (id != null) {
                    dimensions.add(id);
                    continue;
                }
            }
            LOGGER.warn("Ignoring invalid dimension ID in {}.disabledDimensions: {}", potion.id, value);
        }
        return Set.copyOf(dimensions);
    }

    private static ResourceLocation readId(JsonObject fields, Potion potion, String key, ResourceLocation fallback) {
        var value = fields.get(key);
        if (value == null) {
            return fallback;
        }
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            var id = ResourceLocation.tryParse(value.getAsString());
            if (id != null && !value.getAsString().isBlank()) {
                return id;
            }
        }
        LOGGER.warn("Invalid {}.{}. Using {}.", potion.id, key, fallback);
        return fallback;
    }

    private static ResourceLocation vanilla(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", path);
    }
}
