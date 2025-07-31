package org.notionsmp.backroomsPlugin.util;

import com.nexomc.nexo.api.NexoFurniture;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.notionsmp.backroomsPlugin.BackroomsPlugin;
import org.bukkit.configuration.file.FileConfiguration;

import com.nexomc.nexo.api.NexoBlocks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class BackroomsGenerator {

    @Getter
    private boolean generating = false;
    private final Set<Location> generatedChunks = new HashSet<>();
    private final Random random = new Random();

    private boolean debugMode;

    private int defaultBackroomsYLevel;
    private int poolroomsOffset;
    private int generationRadius;
    private int defaultWallHeight;
    private int defaultRoomSize;
    private double officeChance;
    private double emptyChance;
    private double pillarChance;
    private double decorationChance;
    private int decorationMinCount;
    private int decorationMaxCount;
    private int decorationSpawnRadius;
    private int poolroomsSize;
    private int poolroomsWallHeight;
    private double poolroomsWaterFillChance;
    private int poolroomsPillarSpacing;
    private int officeSize;
    private int officeWallSpacing;

    private String floorBlock;
    private String ceilingBlock;
    private String wallTrimBlock;
    private String wallBlock;
    private String lightBlock;
    private List<String> decorationBlocks;

    private String tileBlock;

    private int currentBackroomsYLevel;

    public BackroomsGenerator() {
        loadConfig();
        this.currentBackroomsYLevel = defaultBackroomsYLevel;
    }

    public void loadConfig() {
        BackroomsPlugin.getInstance().reloadConfig();
        FileConfiguration config = BackroomsPlugin.getInstance().getConfig();

        this.debugMode = config.getBoolean("backrooms.debug", false);

        this.defaultBackroomsYLevel = config.getInt("backrooms.generator.default_y_level", 232);
        this.poolroomsOffset = config.getInt("backrooms.generator.poolrooms_offset", 64);
        this.generationRadius = config.getInt("backrooms.generator.generation_radius", 4);
        this.defaultWallHeight = config.getInt("backrooms.generator.wall_height", 4);
        this.defaultRoomSize = config.getInt("backrooms.generator.room_size", 6);
        this.officeChance = config.getDouble("backrooms.generator.chances.office", 0.5);
        this.emptyChance = config.getDouble("backrooms.generator.chances.empty", 2.5);
        this.pillarChance = config.getDouble("backrooms.generator.chances.pillar", 0.75);
        this.decorationChance = config.getDouble("backrooms.generator.chances.decoration", 10.0);
        this.decorationMinCount = config.getInt("backrooms.generator.decoration.min_count", 1);
        this.decorationMaxCount = config.getInt("backrooms.generator.decoration.max_count", 3);
        this.decorationSpawnRadius = config.getInt("backrooms.generator.decoration.spawn_radius", 6);
        this.poolroomsSize = config.getInt("backrooms.generator.poolrooms.size", 32);
        this.poolroomsWallHeight = config.getInt("backrooms.generator.poolrooms.wall_height", 10);
        this.poolroomsWaterFillChance = config.getDouble("backrooms.generator.poolrooms.water_fill_chance", 50.0);
        this.poolroomsPillarSpacing = config.getInt("backrooms.generator.poolrooms.pillar_spacing", 8);
        this.officeSize = config.getInt("backrooms.generator.office.size", 32);
        this.officeWallSpacing = config.getInt("backrooms.generator.office.wall_spacing", 8);

        this.floorBlock = config.getString("backrooms.generator.blocks.backrooms.floor", "level_0_carpet");
        this.ceilingBlock = config.getString("backrooms.generator.blocks.backrooms.ceiling", "level_0_ceiling");
        this.wallTrimBlock = config.getString("backrooms.generator.blocks.backrooms.wall_trim", "level_0_wall_trim");
        this.wallBlock = config.getString("backrooms.generator.blocks.backrooms.wall", "level_0_wall");
        this.lightBlock = config.getString("backrooms.generator.blocks.backrooms.light", "SEA_LANTERN");
        this.decorationBlocks = config.getStringList("backrooms.generator.blocks.backrooms.decorations");

        this.tileBlock = config.getString("backrooms.generator.blocks.poolrooms.tiles", "poolrooms_tiles");

    }

    public void startGenerating(Player player, int backroomsYLevel) {
        this.currentBackroomsYLevel = backroomsYLevel;
        generating = true;
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!generating) {
                    this.cancel();
                    return;
                }

                Location location = player.getLocation().clone();

                for (int dx = -generationRadius; dx <= generationRadius; dx++) {
                    for (int dz = -generationRadius; dz <= generationRadius; dz++) {
                        int chunkX = (location.getBlockX() >> 4) + dx;
                        int chunkZ = (location.getBlockZ() >> 4) + dz;
                        Location chunkLoc = new Location(location.getWorld(), chunkX, 0, chunkZ);

                        if (!generatedChunks.contains(chunkLoc)) {
                            generatedChunks.add(chunkLoc);
                            generateBackrooms(location.getWorld(), chunkX * 16, chunkZ * 16, currentBackroomsYLevel);
                        }
                    }
                }
            }
        }.runTaskTimer(BackroomsPlugin.getInstance(), 0L, 20L);
    }

    public void stopGenerating() {
        generating = false;
        generatedChunks.clear();
    }

    public Location findSafeBackroomsLocation(Location location) {
        Location backroomsLocation = new Location(location.getWorld(), location.getX(), currentBackroomsYLevel + 1, location.getZ());

        if (isLocationSafe(backroomsLocation)) {
            return backroomsLocation;
        }

        int radius = 1;
        while (radius <= 16) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius || Math.abs(dz) == radius) {
                        Location checkLocation = backroomsLocation.clone().add(dx, 0, dz);
                        if (isLocationSafe(checkLocation)) {
                            return checkLocation;
                        }
                    }
                }
            }
            radius++;
        }
        return null;
    }

    private boolean isLocationSafe(Location location) {
        Block feetBlock = location.getBlock();
        Block headBlock = feetBlock.getRelative(0, 1, 0);
        Block groundBlock = feetBlock.getRelative(0, -1, 0);

        return isBlockNonSolid(feetBlock.getType()) &&
                isBlockNonSolid(headBlock.getType()) &&
                groundBlock.getType().isSolid();
    }

    private boolean isBlockNonSolid(Material material) {
        return material == Material.AIR || material == Material.WATER || material == Material.LAVA;
    }

    private void placeConfiguredBlock(World world, Location loc, String blockString) {
        try {
            Material material = Material.valueOf(blockString.toUpperCase());
            world.getBlockAt(loc).setType(material);
        } catch (IllegalArgumentException e) {
            if (BackroomsPlugin.getInstance().isNexoLoaded()) {
                if (NexoBlocks.isCustomBlock(blockString)) {
                    NexoBlocks.place(blockString, loc);
                } else if (NexoFurniture.isFurniture(blockString)) {
                    NexoFurniture.place(blockString, loc, Rotation.NONE, BlockFace.NORTH);
                }
            }
        } catch (Throwable t) {
            if (debugMode) {
                BackroomsPlugin
                        .getInstance()
                        .getLogger()
                        .severe("There was a problem placing the block '" + blockString + "' at " + loc.toString() + "\n" + t.getMessage());
            }
        }
    }

    private void generateBackrooms(World world, int startX, int startZ, int backroomsYLevel) {

        int wallHeight = this.defaultWallHeight;
        int roomSize = this.defaultRoomSize;

        if (random.nextDouble() * 100 < officeChance) {
            generateOfficeSpace(world, startX, startZ, backroomsYLevel, wallHeight);
            return;
        }

        if (random.nextDouble() * 100 < emptyChance) {
            generateEmptyRoom(world, startX, startZ, backroomsYLevel, wallHeight);
            return;
        }

        if (random.nextDouble() * 100 < pillarChance) {
            generatePillarRoom(world, startX, startZ, backroomsYLevel, wallHeight);
            return;
        }

        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                placeConfiguredBlock(world, new Location(world, x, backroomsYLevel, z), floorBlock);
                placeConfiguredBlock(world, new Location(world, x, backroomsYLevel + wallHeight, z), ceilingBlock);

                for (int y = backroomsYLevel + 1; y < backroomsYLevel + wallHeight; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }

        for (int x = startX; x < startX + 16; x += roomSize) {
            for (int z = startZ; z < startZ + 16; z += roomSize) {
                if (random.nextBoolean()) {
                    for (int i = 0; i < roomSize; i++) {
                        for (int y = backroomsYLevel + 1; y < backroomsYLevel + wallHeight; y++) {
                            Location loc = new Location(world, x + i, y, z);
                            if (y == backroomsYLevel + 1) {
                                placeConfiguredBlock(world, loc, wallTrimBlock);
                            } else {
                                placeConfiguredBlock(world, loc, wallBlock);
                            }
                        }
                    }
                } else {
                    for (int i = 0; i < roomSize; i++) {
                        for (int y = backroomsYLevel + 1; y < backroomsYLevel + wallHeight; y++) {
                            Location loc = new Location(world, x, y, z + i);
                            if (y == backroomsYLevel + 1) {
                                placeConfiguredBlock(world, loc, wallTrimBlock);
                            } else {
                                placeConfiguredBlock(world, loc, wallBlock);
                            }
                        }
                    }
                }

                if (random.nextDouble() * 100 < decorationChance) {
                    addDecoration(world, x, z, backroomsYLevel);
                }
            }
        }

        for (int x = startX; x < startX + 16; x += 4) {
            for (int z = startZ; z < startZ + 16; z += 4) {
                Location loc = new Location(world, x, backroomsYLevel + wallHeight, z);
                placeConfiguredBlock(world, loc, lightBlock);
            }
        }
    }

    private void generateEmptyRoom(World world, int startX, int startZ, int height, int wallHeight) {

        int roomSize = this.officeSize;

        for (int x = startX; x < startX + roomSize; x++) {
            for (int z = startZ; z < startZ + roomSize; z++) {
                placeConfiguredBlock(world, new Location(world, x, height, z), floorBlock);
                placeConfiguredBlock(world, new Location(world, x, height + wallHeight, z), ceilingBlock);

                for (int y = height + 1; y < height + wallHeight; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }

        for (int x = startX; x < startX + roomSize; x += 4) {
            for (int z = startZ; z < startZ + roomSize; z += 4) {
                Location loc = new Location(world, x, height + wallHeight, z);
                placeConfiguredBlock(world, loc, lightBlock);
            }
        }
    }

    private void generatePillarRoom(World world, int startX, int startZ, int height, int wallHeight) {

        int roomSize = this.officeSize;

        for (int x = startX; x < startX + roomSize; x++) {
            for (int z = startZ; z < startZ + roomSize; z++) {
                placeConfiguredBlock(world, new Location(world, x, height, z), floorBlock);
                placeConfiguredBlock(world, new Location(world, x, height + wallHeight, z), ceilingBlock);

                for (int y = height + 1; y < height + wallHeight; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }

        for (int x = startX + 2; x < startX + roomSize; x += 4) {
            for (int z = startZ + 2; z < startZ + roomSize; z += 4) {
                placeConfiguredBlock(world, new Location(world, x, height + 1, z), wallTrimBlock);

                for (int y = height + 2; y < height + wallHeight; y++) {
                    placeConfiguredBlock(world, new Location(world, x, y, z), wallBlock);
                }
            }
        }

        for (int x = startX; x < startX + roomSize; x += 4) {
            for (int z = startZ; z < startZ + roomSize; z += 4) {
                Location loc = new Location(world, x, height + wallHeight, z);
                placeConfiguredBlock(world, loc, lightBlock);
            }
        }
    }

    private void generatePoolrooms(World world, int startX, int startZ, int backroomsYLevel) {

        int poolroomsYLevel = backroomsYLevel - poolroomsOffset;
        if (poolroomsYLevel < 0) {
            poolroomsYLevel = backroomsYLevel + poolroomsOffset;
        }

        int poolSize = this.poolroomsSize;
        int wallHeight = this.poolroomsWallHeight;

        for (int x = startX; x < startX + poolSize; x++) {
            for (int z = startZ; z < startZ + poolSize; z++) {
                placeConfiguredBlock(world, new Location(world, x, poolroomsYLevel, z), tileBlock);
                placeConfiguredBlock(world, new Location(world, x, poolroomsYLevel + wallHeight, z), tileBlock);

                for (int y = poolroomsYLevel + 1; y < poolroomsYLevel + wallHeight; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }

                if (random.nextDouble() * 100 < poolroomsWaterFillChance) {
                    world.getBlockAt(x, poolroomsYLevel + 1, z).setType(Material.WATER);
                }
            }
        }

        for (int x = startX; x < startX + poolSize; x += poolroomsPillarSpacing) {
            for (int z = startZ; z < startZ + poolSize; z += poolroomsPillarSpacing) {
                if (random.nextBoolean()) {
                    for (int i = 0; i < 4; i++) {
                        for (int y = poolroomsYLevel + 1; y < poolroomsYLevel + wallHeight; y++) {
                            placeConfiguredBlock(world, new Location(world, x + i, y, z), tileBlock);
                        }
                    }
                } else {
                    for (int i = 0; i < 4; i++) {
                        for (int y = poolroomsYLevel + 1; y < poolroomsYLevel + wallHeight; y++) {
                            placeConfiguredBlock(world, new Location(world, x, y, z + i), tileBlock);
                        }
                    }
                }
            }
        }

        for (int x = startX; x < startX + poolSize; x += 4) {
            for (int z = startZ; z < startZ + poolSize; z += 4) {
                Location loc = new Location(world, x, poolroomsYLevel + wallHeight, z);
                placeConfiguredBlock(world, loc, lightBlock);
            }
        }
    }

    private void generateOfficeSpace(World world, int startX, int startZ, int height, int wallHeight) {

        int officeSize = this.officeSize;

        for (int x = startX; x < startX + officeSize; x++) {
            for (int z = startZ; z < startZ + officeSize; z++) {
                placeConfiguredBlock(world, new Location(world, x, height, z), floorBlock);
                placeConfiguredBlock(world, new Location(world, x, height + wallHeight, z), ceilingBlock);

                for (int y = height + 1; y < height + wallHeight; y++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }

        for (int x = startX; x < startX + officeSize; x += officeWallSpacing) {
            for (int z = startZ; z < startZ + officeSize; z += officeWallSpacing) {
                for (int i = 0; i < 4; i++) {
                    for (int y = height + 1; y < height + wallHeight; y++) {
                        placeConfiguredBlock(world, new Location(world, x + i, y, z), wallBlock);
                    }
                }

                for (int i = 0; i < 4; i++) {
                    for (int y = height + 1; y < height + wallHeight; y++) {
                        placeConfiguredBlock(world, new Location(world, x, y, z + i), wallBlock);
                    }
                }
            }
        }

        for (int x = startX + 2; x < startX + officeSize; x += officeWallSpacing) {
            for (int z = startZ + 2; z < startZ + officeSize; z += officeWallSpacing) {
                BlockData upperSlabData = Bukkit.createBlockData(Material.OAK_SLAB);
                ((Slab) upperSlabData).setType(Slab.Type.TOP);
                BlockData beeHiveDrawerData = Bukkit.createBlockData(Material.BEEHIVE);
                ((Directional) beeHiveDrawerData).setFacing(BlockFace.NORTH);

                world.getBlockAt(x, height + 1, z + 1).setBlockData(upperSlabData);
                world.getBlockAt(x + 1, height + 1, z + 1).setBlockData(beeHiveDrawerData);
                world.getBlockAt(x - 1, height + 1, z + 1).setBlockData(upperSlabData);

                world.getBlockAt(x, height + 1, z - 1).setType(Material.CHERRY_STAIRS);
            }
        }

        for (int x = startX; x < startX + officeSize; x += 4) {
            for (int z = startZ; z < startZ + officeSize; z += 4) {
                Location loc = new Location(world, x, height + wallHeight, z);
                placeConfiguredBlock(world, loc, lightBlock);
            }
        }
    }

    private void addDecoration(World world, int roomX, int roomZ, int height) {

        if (decorationBlocks.isEmpty() || random.nextDouble() * 100 > decorationChance) return;

        int decorationCount = random.nextInt(decorationMaxCount - decorationMinCount + 1) + decorationMinCount;

        for (int i = 0; i < decorationCount; i++) {

            int offsetX = random.nextInt(decorationSpawnRadius);
            int offsetZ = random.nextInt(decorationSpawnRadius);
            Location decorationLoc = new Location(world, roomX + offsetX, height + 1, roomZ + offsetZ);

            if (world.getBlockAt(decorationLoc).getType() == Material.AIR) {
                String chosenDecoration = decorationBlocks.get(random.nextInt(decorationBlocks.size()));
                placeConfiguredBlock(world, decorationLoc, chosenDecoration);
            }
        }
    }
}