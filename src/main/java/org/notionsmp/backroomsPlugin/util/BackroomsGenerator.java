package org.notionsmp.backroomsPlugin.util;

import com.nexomc.nexo.api.NexoFurniture;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Slab;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.notionsmp.backroomsPlugin.BackroomsPlugin;
import com.nexomc.nexo.api.NexoBlocks;

import java.util.*;

public class BackroomsGenerator {

    @Getter
    private boolean generating = false;
    private final Set<Location> generatedChunks = new HashSet<>();
    private final Random random = new Random();
    private World backroomsWorld;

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

    private final Map<UUID, PlayerData> playerDataMap = new HashMap<>();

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

    public void startGenerating() {
        if (generating) return;

        generating = true;
        createBackroomsWorld();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!generating) {
                    this.cancel();
                    return;
                }

                Set<Location> playersInBackroomsChunks = new HashSet<>();
                if (backroomsWorld != null) {
                    for (Player player : backroomsWorld.getPlayers()) {
                        int chunkX = player.getLocation().getBlockX() >> 4;
                        int chunkZ = player.getLocation().getBlockZ() >> 4;
                        playersInBackroomsChunks.add(new Location(backroomsWorld, chunkX, 0, chunkZ));
                    }
                }


                if (playersInBackroomsChunks.isEmpty() && generatedChunks.isEmpty()) {
                    int chunkX = 0;
                    int chunkZ = 0;
                    Location initialChunkLoc = new Location(backroomsWorld, chunkX, 0, chunkZ);
                    if (!generatedChunks.contains(initialChunkLoc)) {
                        generatedChunks.add(initialChunkLoc);
                        generateBackrooms(backroomsWorld, chunkX * 16, chunkZ * 16, currentBackroomsYLevel);
                    }
                } else {
                    for (Location playerChunk : playersInBackroomsChunks) {
                        for (int dx = -generationRadius; dx <= generationRadius; dx++) {
                            for (int dz = -generationRadius; dz <= generationRadius; dz++) {
                                int chunkX = playerChunk.getBlockX() + dx;
                                int chunkZ = playerChunk.getBlockZ() + dz;
                                Location chunkLoc = new Location(backroomsWorld, chunkX, 0, chunkZ);

                                if (!generatedChunks.contains(chunkLoc)) {
                                    generatedChunks.add(chunkLoc);
                                    generateBackrooms(backroomsWorld, chunkX * 16, chunkZ * 16, currentBackroomsYLevel);
                                }
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(BackroomsPlugin.getInstance(), 0L, 20L);
    }

    public void stopGenerating() {
        generating = false;
        generatedChunks.clear();
        // Create a copy of the key set to avoid ConcurrentModificationException
        Set<UUID> playersToTeleport = new HashSet<>(playerDataMap.keySet());
        for (UUID playerId : playersToTeleport) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                escapeBackrooms(player);
            }
        }
        playerDataMap.clear();
        if (backroomsWorld != null) {
            Bukkit.unloadWorld(backroomsWorld, false);
            WorldDelete.deleteWorld(backroomsWorld.getWorldFolder());
            backroomsWorld = null;
        }
    }

    public void teleportPlayerToBackrooms(Player player) {
        if (!generating) return;

        if (!playerDataMap.containsKey(player.getUniqueId())) {
            playerDataMap.put(player.getUniqueId(), new PlayerData(player));
        }

        Location safeLocation = findSafeBackroomsLocation(player.getLocation());
        if (safeLocation != null) {
            player.teleport(safeLocation);
            player.setGameMode(GameMode.ADVENTURE);
            player.setHealth(player.getMaxHealth());
            player.setFoodLevel(20);
            player.getInventory().clear();
            player.setExp(0);
            player.setLevel(0);
            for (PotionEffect effect : player.getActivePotionEffects()) {
                player.removePotionEffect(effect.getType());
            }
            player.playSound(player.getLocation(), "notion:music.level_0.enter", SoundCategory.MASTER, 1000000, 1);
            BackroomsPlugin.getInstance().getLogger().info("Player teleported to a safe location in Backrooms.");
        } else {
            BackroomsPlugin.getInstance().getLogger().warning("No safe location found for teleportation in Backrooms!");
        }
    }

    public void escapeBackrooms(Player player) {
        if (!playerDataMap.containsKey(player.getUniqueId())) return;

        PlayerData data = playerDataMap.remove(player.getUniqueId());

        Location safeOriginalLocation = findSafeOverworldLocation(data.getOriginalLocation());
        if (safeOriginalLocation != null) {
            player.teleport(safeOriginalLocation);
            player.setGameMode(data.getOriginalGameMode());
            player.setHealth(data.getOriginalHealth());
            player.setFoodLevel(data.getOriginalFoodLevel());
            player.getInventory().setContents(data.getOriginalInventory());
            player.setExp(data.getOriginalExp());
            player.setLevel(data.getOriginalLevel());
            for (PotionEffect effect : data.getOriginalPotionEffects()) {
                player.addPotionEffect(effect);
            }
            player.sendMessage("You have escaped the Backrooms!");
        } else {
            player.sendMessage("Could not find a safe location to return you to. Spawning at world spawn.");
            player.teleport(player.getWorld().getSpawnLocation());
        }
    }

    private Location findSafeOverworldLocation(Location location) {
        Location checkLocation = location.clone();
        for (int i = 0; i < 256; i++) {
            if (isLocationSafe(checkLocation)) {
                return checkLocation;
            }
            checkLocation.add(0, 1, 0);
        }
        return null;
    }

    private Location findSafeBackroomsLocation(Location playerLocation) {
        if (backroomsWorld == null) return null;

        if (!generatedChunks.isEmpty()) {
            List<Location> chunkList = new ArrayList<>(generatedChunks);
            Location randomChunk = chunkList.get(random.nextInt(chunkList.size()));
            Location backroomsLocation = new Location(backroomsWorld,
                    randomChunk.getBlockX() * 16 + random.nextInt(16),
                    currentBackroomsYLevel + 1,
                    randomChunk.getBlockZ() * 16 + random.nextInt(16));

            if (isLocationSafe(backroomsLocation)) {
                return backroomsLocation;
            }
        }

        Location fallbackLocation = new Location(backroomsWorld, 0, currentBackroomsYLevel + 1, 0);
        if (isLocationSafe(fallbackLocation)) {
            return fallbackLocation;
        }

        int radius = 1;
        while (radius <= 16) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius || Math.abs(dz) == radius) {
                        Location checkLocation = new Location(backroomsWorld,
                                fallbackLocation.getBlockX() + dx,
                                currentBackroomsYLevel + 1,
                                fallbackLocation.getBlockZ() + dz);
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

    private void createBackroomsWorld() {
        if (backroomsWorld != null) return;

        WorldCreator wc = new WorldCreator("backrooms_world");
        wc.environment(World.Environment.NORMAL);
        wc.type(WorldType.FLAT);
        wc.generator(new VoidWorldGenerator());
        wc.generateStructures(false);
        backroomsWorld = wc.createWorld();

        if (backroomsWorld != null) {
            backroomsWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            backroomsWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            backroomsWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            backroomsWorld.setTime(18000);
            backroomsWorld.setDifficulty(Difficulty.PEACEFUL);
        } else {
            BackroomsPlugin.getInstance().getLogger().severe("Failed to create Backrooms world!");
        }
    }

    private static class PlayerData {
        private final Location originalLocation;
        private final ItemStack[] originalInventory;
        private final double originalHealth;
        private final int originalFoodLevel;
        private final GameMode originalGameMode;
        private final float originalExp;
        private final int originalLevel;
        private final Collection<PotionEffect> originalPotionEffects;

        public PlayerData(Player player) {
            this.originalLocation = player.getLocation();
            this.originalInventory = player.getInventory().getContents();
            this.originalHealth = player.getHealth();
            this.originalFoodLevel = player.getFoodLevel();
            this.originalGameMode = player.getGameMode();
            this.originalExp = player.getExp();
            this.originalLevel = player.getLevel();
            this.originalPotionEffects = new ArrayList<>(player.getActivePotionEffects());
        }

        public Location getOriginalLocation() {
            return originalLocation;
        }

        public ItemStack[] getOriginalInventory() {
            return originalInventory;
        }

        public double getOriginalHealth() {
            return originalHealth;
        }

        public int getOriginalFoodLevel() {
            return originalFoodLevel;
        }

        public GameMode getOriginalGameMode() {
            return originalGameMode;
        }

        public float getOriginalExp() {
            return originalExp;
        }

        public int getOriginalLevel() {
            return originalLevel;
        }

        public Collection<PotionEffect> getOriginalPotionEffects() {
            return originalPotionEffects;
        }
    }
}