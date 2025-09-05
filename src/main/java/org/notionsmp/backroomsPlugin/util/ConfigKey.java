package org.notionsmp.backroomsPlugin.util;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public enum ConfigKey {
    // Debug
    DEBUG("backrooms.debug", false),

    // Generator settings
    DEFAULT_Y_LEVEL("backrooms.generator.default_y_level", 232),
    POOLROOMS_OFFSET("backrooms.generator.poolrooms_offset", 64),
    GENERATION_RADIUS("backrooms.generator.generation_radius", 4),
    WALL_HEIGHT("backrooms.generator.wall_height", 4),
    ROOM_SIZE("backrooms.generator.room_size", 6),

    // Chances
    OFFICE_CHANCE("backrooms.generator.chances.office", 0.5),
    EMPTY_CHANCE("backrooms.generator.chances.empty", 2.5),
    PILLAR_CHANCE("backrooms.generator.chances.pillar", 0.75),
    DECORATION_CHANCE("backrooms.generator.chances.decoration", 10.0),

    // Decoration
    DECORATION_MIN_COUNT("backrooms.generator.decoration.min_count", 1),
    DECORATION_MAX_COUNT("backrooms.generator.decoration.max_count", 3),
    DECORATION_SPAWN_RADIUS("backrooms.generator.decoration.spawn_radius", 6),

    // Poolrooms
    POOLROOMS_SIZE("backrooms.generator.poolrooms.size", 32),
    POOLROOMS_WALL_HEIGHT("backrooms.generator.poolrooms.wall_height", 10),
    POOLROOMS_WATER_FILL_CHANCE("backrooms.generator.poolrooms.water_fill_chance", 50.0),
    POOLROOMS_PILLAR_SPACING("backrooms.generator.poolrooms.pillar_spacing", 8),

    // Office
    OFFICE_SIZE("backrooms.generator.office.size", 32),
    OFFICE_WALL_SPACING("backrooms.generator.office.wall_spacing", 8),

    // Blocks - Backrooms
    FLOOR_BLOCK("backrooms.generator.blocks.backrooms.floor", "level_0_carpet"),
    CEILING_BLOCK("backrooms.generator.blocks.backrooms.ceiling", "level_0_ceiling"),
    WALL_TRIM_BLOCK("backrooms.generator.blocks.backrooms.wall_trim", "level_0_wall_trim"),
    WALL_BLOCK("backrooms.generator.blocks.backrooms.wall", "level_0_wall"),
    LIGHT_BLOCK("backrooms.generator.blocks.backrooms.light", "SEA_LANTERN"),

    // Blocks - Poolrooms
    TILE_BLOCK("backrooms.generator.blocks.poolrooms.tiles", "poolrooms_tiles");

    private final String path;
    private final Object defaultValue;

    ConfigKey(String path, Object defaultValue) {
        this.path = path;
        this.defaultValue = defaultValue;
    }

    public String getPath() {
        return path;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public boolean getBoolean(FileConfiguration config) {
        return config.getBoolean(path, (Boolean) defaultValue);
    }

    public int getInt(FileConfiguration config) {
        return config.getInt(path, (Integer) defaultValue);
    }

    public double getDouble(FileConfiguration config) {
        return config.getDouble(path, (Double) defaultValue);
    }

    public String getString(FileConfiguration config) {
        return config.getString(path, (String) defaultValue);
    }

    public List<String> getStringList(FileConfiguration config) {
        List<String> result = config.getStringList(path);
        return result.isEmpty() ? (List<String>) defaultValue : result;
    }
}