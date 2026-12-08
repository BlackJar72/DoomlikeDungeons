package jaredbgreat.dldungeons.planner;


import jaredbgreat.dldungeons.builder.RegisteredBlock;
import jaredbgreat.dldungeons.config.Config;
import jaredbgreat.dldungeons.config.EntranceStyle;
import jaredbgreat.dldungeons.pieces.Spawner;
import jaredbgreat.dldungeons.pieces.chests.Chest;
import net.minecraft.resources.ResourceLocation;
import jaredbgreat.dldungeons.pieces.entrances.SimpleEntrance;
import jaredbgreat.dldungeons.pieces.entrances.SpiralStair;
import jaredbgreat.dldungeons.pieces.entrances.TopRoom;
import jaredbgreat.dldungeons.planner.astar.DoorChecker;
import jaredbgreat.dldungeons.planner.mapping.MapMatrix;
import jaredbgreat.dldungeons.rooms.Cave;
import jaredbgreat.dldungeons.rooms.Room;
import jaredbgreat.dldungeons.rooms.RoomList;
import jaredbgreat.dldungeons.themes.Degree;
import jaredbgreat.dldungeons.themes.Sizes;
import jaredbgreat.dldungeons.themes.Theme;
import jaredbgreat.dldungeons.themes.ThemeType;
import jaredbgreat.dldungeons.util.cache.Coords;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.fml.Logging;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;


/**
 * A representation of a dungeon level; as multi-level dungeons are not generated this is,
 * by extension, a dungeon.  This class holds all the dungeon wide information as well
 * as the 2D map (MapMatrix) of the dungeon and its list of rooms.
 * <p>
 * Methods of this class are responsible for determining the dungeon wide info it holds and
 * and for layout the rooms and other features.
 *
 * @author Jared Blackburn
 */
public class Dungeon {

    public static final ResourceLocation DEFAULT_LOOT_CAT = new ResourceLocation("dldungeonsjbg", "chests");

    /**
     * A minimal codec to save (most of the) information relevant for the actual world generation.
     */
    public static final Codec<Dungeon> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    MapMatrix.CODEC.fieldOf("map").forGetter(dungeon -> dungeon.map),
                    Sizes.CODEC.fieldOf("size").forGetter(dungeon -> dungeon.size),
                    Degree.CODEC.listOf().fieldOf("degrees").forGetter(dungeon -> List.of(
                            dungeon.outside,
                            dungeon.liquids,
                            dungeon.subrooms,
                            dungeon.islands,
                            dungeon.pillars,
                            dungeon.fences,
                            dungeon.symmetry,
                            dungeon.variability,
                            dungeon.degeneracy,
                            dungeon.complexity,
                            dungeon.verticle,
                            dungeon.entrances,
                            dungeon.naturals
                    )),
                    RoomList.CODEC.fieldOf("rooms").forGetter(dungeon -> dungeon.rooms),
                    Codec.INT.listOf().fieldOf("blocks").forGetter(dungeon -> List.of(
                            dungeon.airBlock,
                            dungeon.wallBlock1,
                            dungeon.floorBlock,
                            dungeon.cielingBlock,
                            dungeon.stairBlock,
                            dungeon.stairSlab,
                            dungeon.fenceBlock,
                            dungeon.cornerBlock,
                            dungeon.liquidBlock,
                            dungeon.caveBlock
                    )),
                    Codec.STRING.fieldOf("loot_cat").forGetter(dungeon -> dungeon.lootCat.toString()),
                    Codec.INT.fieldOf("height").forGetter(dungeon -> dungeon.baseHeight)
            )
            .apply(instance, (map, size, degrees, rooms, blocks, loot_cat, height) -> {
                final Dungeon dungeon = new Dungeon(new Coords(map.chunkX, map.chunkZ, 0));

                dungeon.theme = Theme.PLACEHOLDER_THEME;
                dungeon.map = map;
                dungeon.size = size;
                dungeon.rooms = rooms;
                dungeon.lootCat = DEFAULT_LOOT_CAT;

                dungeon.shiftX = (map.chunkX * 16) - (map.room.length / 2) + 8;
                dungeon.shiftZ = (map.chunkZ * 16) - (map.room.length / 2) + 8;

                dungeon.outside = degrees.get(0);
                dungeon.liquids = degrees.get(1);
                dungeon.subrooms = degrees.get(2);
                dungeon.islands = degrees.get(3);
                dungeon.pillars = degrees.get(4);
                dungeon.fences = degrees.get(5);
                dungeon.symmetry = degrees.get(6);
                dungeon.variability = degrees.get(7);
                dungeon.degeneracy = degrees.get(8);
                dungeon.complexity = degrees.get(9);
                dungeon.verticle = degrees.get(10);
                dungeon.entrances = degrees.get(11);
                dungeon.naturals = degrees.get(12);

                dungeon.airBlock = blocks.get(0);
                dungeon.wallBlock1 = blocks.get(1);
                dungeon.floorBlock = blocks.get(2);
                dungeon.cielingBlock = blocks.get(3);
                dungeon.stairBlock = blocks.get(4);
                dungeon.stairSlab = blocks.get(5);
                dungeon.fenceBlock = blocks.get(6);
                dungeon.cornerBlock = blocks.get(7);
                dungeon.liquidBlock = blocks.get(8);
                dungeon.caveBlock = blocks.get(9);

                dungeon.lootCat = parseLootCat(loot_cat);

                dungeon.baseHeight = height;

                return dungeon;
            }));

    private final Coords coords;

    public Theme theme;
    public RandomSource random;
    public Biome biome;

    public MapMatrix map;   // 2D layout of the dungeon
    public Node[] nodes;    // Main rooms (entrances and destination) which other rooms connect
    public int numNodes;
    public int roomCount;
    public int entrancePref;

    public int baseHeight;  // Default floor height for the dungeon
    public int numEntrances = 0;

    public RoomList rooms;
    public SpawnerCounter spawners;
    public ArrayList<Room> planter;
    public ArrayList<Room> grower;

    // Planning parameters
    public Sizes size;

    // Not sure if I'll use all of them...
    public Degree outside;        // Roofless rooms (also wall-less, but may have fences)
    public Degree liquids;        // Quantity of water / lava pools
    public Degree subrooms;    // Rooms budding of from the main one
    public Degree islands;        // Rooms inside rooms
    public Degree pillars;        // Uh, pillars / columns, duh!
    public Degree fences;        // Uh, fences, duh!
    public Degree symmetry;    // How symmetrical rooms are (technically, chance of axis mirroring)
    public Degree variability;    // Inconsistency, that chance of using a different style in some place
    public Degree degeneracy;    // Chance of walls / ceilings not spawning over airblocks (idea taken from Greymerk)
    public Degree complexity;    // Basically how many shape primitives to add; depth of added place seeds
    public Degree verticle;    // How many height change and how much height change
    public Degree entrances;    // Ways in and outS
    public Degree bigRooms;    // Not currently used, but for oversided rooms between 1 and 2 time the normal max
    public Degree naturals;    // Cave like areas created with celluar automata

    // Default blocks
    public int airBlock;
    public int wallBlock1;
    public int floorBlock;
    public int cielingBlock;
    public int stairBlock;
    public int stairSlab;
    public int fenceBlock;
    public int cornerBlock;
    public int liquidBlock;
    public int caveBlock;

    public ResourceLocation lootCat;

    private static final int MIN_HEIGHT = 15;
    private static final int MAX_HEIGHT = 80;

    private static ResourceLocation parseLootCat(String s) {
        ResourceLocation rl = (s == null) ? null : ResourceLocation.tryParse(s);
        return (rl == null) ? DEFAULT_LOOT_CAT : rl;
    }

    int shiftX;
    int shiftZ;


    private Dungeon(Coords coords) {
        this.coords = coords;
    }



    public Dungeon(RandomSource random, Coords coords, Holder<Biome> biome) throws Throwable {
        final int dim = 0;

        /*
                biomeHolder.getTagKeys().forEach(biomeTag -> {
                    // Do stuff with tags.
                });

        // Check specific tag with known tag key.
        boolean isForest = biomeHolder.is(BiomeTags.IS_FOREST);
        */

        this.coords = coords;
        int chunkX = coords.getX(), chunkZ = coords.getZ();
        this.random = random;
        theme = Theme.getOverworldTheme(random, biome);
        if (theme == null) return;

        applyTheme();
        entrancePref = random.nextInt(3);

        airBlock = theme.air[random.nextInt(theme.air.length)];
        wallBlock1 = theme.walls[random.nextInt(theme.walls.length)];
        floorBlock = theme.floors[random.nextInt(theme.floors.length)];
        cielingBlock = theme.ceilings[random.nextInt(theme.ceilings.length)];
        fenceBlock = theme.fencing[random.nextInt(theme.fencing.length)];
        cornerBlock = theme.pillarBlock[random.nextInt(theme.pillarBlock.length)];
        liquidBlock = theme.liquid[random.nextInt(theme.liquid.length)];
        caveBlock = theme.caveWalls[random.nextInt(theme.caveWalls.length)];

        rooms = new RoomList(size.maxRooms + 1);
        planter = new ArrayList<Room>();
        map = new MapMatrix(size, coords);
        numNodes = random.nextInt(size.maxNodes - size.minNodes + 1) + size.minNodes + 1;
        nodes = new Node[numNodes];
        spawners = new SpawnerCounter();

        shiftX = (map.chunkX * 16) - (map.room.length / 2) + 8;
        shiftZ = (map.chunkZ * 16) - (map.room.length / 2) + 8;

        makeNodes();
        if ((numEntrances < 1)
                && (Config.easyFind || Config.singleEntrance)) addAnEntrance();
        connectNodes();
        growthCycle();
        if(Config.cullSpawners) spawners.fixSpawners(this, random);
        for (Room room : rooms) {
            room.addChests(this);
        }
        scaleSpawners();
        fixRoomContents();
    }


    private void scaleSpawners() {
        int total = 0;
        for (Room room : rooms) {
            total += room.spawners.size();
            if (Config.spawnerAmount < 1.0) room.thinSpawners(this);
        }
        for (double extra = total * (Config.spawnerAmount - 1.0); extra > 0.0 && random.nextDouble() < extra; extra--) {
            rooms.get(random.nextInt(rooms.realSize()) + 1).addSpawner(this);
        }
    }


    /**
     * Set all the dungeon wide theme derived variables that are
     * of type Degree.
     */
    private void applyTheme() {
        size = Config.dungeonSize.select(theme.sizes, random);
        outside = Config.OPEN_ROOMS.get().select(theme.outside, random);
        liquids = Config.POOLS.get().select(theme.liquids, random);
        subrooms = Config.SIDE_DOORS.get().select(theme.subrooms, random);
        islands = Config.MINI_ROOMS.get().select(theme.islands, random);
        pillars = Config.PILLARS.get().select(theme.pillars, random);
        symmetry = Config.SYMMETRY.get().select(theme.symmetry, random);
        variability = Config.BLOCK_VARIETY.get().select(theme.variability, random);
        degeneracy = theme.degeneracy.select(random);
        complexity = Config.COMPLEXITY.get().select(theme.complexity, random);
        verticle = Config.HEIGHT_CHANGES.get().select(theme.verticle, random);
        entrances = theme.entrances.select(random);
        fences = Config.FENCES.get().select(theme.fences, random);
        naturals = Config.CAVES.get().select(theme.naturals, random);
        baseHeight = applyDepth(random.nextInt(theme.maxY - theme.minY) + theme.minY);

        lootCat = parseLootCat(theme.lootCat);
    }


    private int applyDepth(int height) {
        boolean underwater = theme.type.contains(ThemeType.WATER) && !Config.oceanAboveWater;
        int depth = underwater ? Math.max(Config.dungeonDepth, 0) : Config.dungeonDepth;
        return Math.max(Math.min(height, MIN_HEIGHT), Math.min(height - depth, Math.max(height, MAX_HEIGHT)));
    }


    /**
     * Creates all the nodes and store along with a list of node rooms.
     */
    private void makeNodes() {
        //DoomlikeDungeons.profiler.startTask("Creating Node Rooms");
        int i = 0;
        for (int tries = 0; i < numNodes && (i == 0 || tries < 1000); tries++) {
            nodes[i] = new Node(random.nextInt(size.width), baseHeight,
                    random.nextInt(size.width), random, this);
            if (nodes[i].hubRoom != null) ++i;
        }
        numNodes = i;
        nodes = Arrays.copyOf(nodes, numNodes);
        //DoomlikeDungeons.profiler.endTask("Creating Node Rooms");
    }


    /**
     * This will connect all the nodes with series of intermediate rooms by
     * callaing either connectNodesDensely or connectNodesSparcely, with a
     * 50% chance of each.
     *
     * @throws Throwable
     */
    private void connectNodes() {
        if (random.nextBoolean()) {
            connectNodesDensely();
        } else {
            connectNodesSparcely();
        }
    }


    /**
     * This will attempt to connect all nodes based on the logic that
     * if B can be reached from A, and C can be reached from B, then
     * C can be reached from A (by going through B if no other route
     * exists).
     * <p>
     * Specifically, it will connect the first node to one random other
     * node, and then connect a random node already connected to the
     * first with one that has not been connected, until all nodes have
     * attempted a connects.  Note that this does not guarantee connections
     * as the attempt to place a route between any two nodes may fail.
     *
     * @throws Throwable
     */
    private void connectNodesSparcely() {
        //DoomlikeDungeons.profiler.startTask("Connecting Nodes");
        Node first, other;
        ArrayList<Node> connected = new ArrayList<Node>(nodes.length),
                disconnected = new ArrayList<Node>(nodes.length);
        connected.add(nodes[0]);
        for (int i = 1; i < nodes.length; i++) {
            disconnected.add(nodes[i]);
        }
        while (!disconnected.isEmpty()) {
            if (rooms.realSize() >= size.maxRooms) {
                //DoomlikeDungeons.profiler.endTask("Connecting Nodes");
                return;
            }
            first = connected.get(random.nextInt(connected.size()));
            other = disconnected.get(random.nextInt(disconnected.size()));
            new Route(first, other).drawConnections(this);
            connected.add(other);
            disconnected.remove(other);
        }
        //DoomlikeDungeons.profiler.endTask("Connecting Nodes");
    }


    /**
     * This will attempt to make one connects between every two pairs of
     * nodes by first connecting the first node to all others directly,
     * then each successive node to every node with a higher index.  As
     * nodes with a lower index will already have attempted a connects
     * this is not repeated.  Note that this does not guarantee connections
     * as the attempt to place a route between any two nodes may fail.
     *
     * @throws Throwable
     */
    private void connectNodesDensely() {
        Node first, other;
        for (int i = 0; i < nodes.length; i++) {
            first = nodes[i];
            for (int j = i + 1; j < nodes.length; j++) {
                other = nodes[j];
                if (rooms.realSize() >= size.maxRooms) {
                    return;
                }
                if (other != first) {
                    new Route(first, other).drawConnections(this);
                }
            }
        }
    }


    /**
     * This will add side rooms not directly connecting nodes (though new
     * connection are often added by luck); these are the extra rooms whose
     * only real purpose it to give the player more areas to explore, mobs
     * to fights, and chests to loot.
     * <p>
     * The basic system try to sprout side room from all rooms that are eligible
     * to produce side rooms in random order, but trying to grow rooms their
     * doors.  If a room fails to grow a new room it is no longer considered
     * eligible for future attempt, while all new rooms start as eligible by
     * default.  The cycle will repeat until either the maximum number of rooms
     * for the dungeons size have been generated or there are no more eligible
     * rooms to spread from.
     */
    private void growthCycle() {
        boolean doMore = true;
        do {
            doMore = false;
            grower = planter;
            Collections.shuffle(grower, new Random(random.nextLong()));
            planter = new ArrayList<Room>();
            for (Room room : grower) {
                if (rooms.realSize() >= size.maxRooms) {
                    return;
                }
                if (room.plantChildren(this)) {
                    doMore = true;
                }
            }
        } while (doMore);
    }


    /**
     * This is the master method for error corrections and improvements
     * in the dungeon.  While it does none of these things directly, it
     * calls methods for removing doors-to-nowhere, determining which
     * doors to treat as the main connection between rooms, check room
     * passibility, and check dungeon connectivity, ensure all these methods
     * are called (and in the correct order).
     */
    private void fixRoomContents() {
        for (Room room : rooms) {
            //addChestBlocks(room);
            addTEsToChunks(room);
            DoorChecker.processDoors1(this, room);
        }
        for (Room room : rooms) {
            DoorChecker.processDoors2(this, room);
        }
        for (Room room : rooms) {
            DoorChecker.processDoors3(this, room);
            if (room instanceof Cave) DoorChecker.caveConnector(this, room);
        }
        DoorChecker.checkConnectivity(this);
    }


    /**
     * Places the chest blocks; this is done in advance to decrease the chance of
     * absent chests resulting from concurrent optimization in the main game.
     *
     * @param room
     */
    public void addChestBlocks(Room room, WorldGenLevel world) {
        for (Chest chest : room.chests) {
            RegisteredBlock.placeChest(world, shiftX + chest.getMX(), chest.getMY(), shiftZ + chest.getMZ());
        }
    }


    public void addTEsToChunks(Room room) {
        for (Chest chest : room.chests) {
            map.addChest(chest);
        }
        for (Spawner spawner : room.spawners) {
            map.addSpawner(spawner);
        }
        if (room.entrance != null) {
            map.addEntrance(room.entrance);
        }
    }


    /**
     * This cycles through all the rooms and add chests and spawners
     * by calling addTileEntitiesToRoom on each.
     */
    public void addTileEntities(WorldGenLevel world) {
        for (Room room : rooms) {
            addTileEntitesToRoom(room, world);
        }
    }


    /**
     * This add all the chest and spawners to the room.
     *
     * @param room
     */
    private void addTileEntitesToRoom(Room room, WorldGenLevel world) {
        for (Spawner spawner : room.spawners) {
            RegisteredBlock.placeSpawner(world,
                    shiftX + spawner.getX(),
                    spawner.getY(),
                    shiftZ + spawner.getZ(),
                    spawner.getMob());
        }
        for (Chest chest : room.chests) {
            chest.place(world, shiftX + chest.getMX(), chest.getMY(), shiftZ + chest.getMZ(), random, lootCat);
        }
    }


    /**
     * This cycles through all nodes and calls addEntrance on each;
     * entrances will only be added to entrance nodes, but that is
     * checked by addEntrance, not here.
     */
    public void addEntrances(WorldGenLevel world) {
        for (int i = 0; i < nodes.length; i++) {
            if (nodes[i].hubRoom != null) addEntrance(nodes[i].hubRoom, world);
        }
    }


    /**
     * This will added a physical entrance to all entrance nodes.
     *
     * @param room
     */
    private void addEntrance(Room room, WorldGenLevel world) {
        if (!room.hasEntrance) return;
        //DoomlikeDungeons.profiler.startTask("Adding Entrances");
        int entrance;
        if (variability.use(random)) entrance = random.nextInt(3);
        else entrance = entrancePref;
        if(Config.easyFind) entrance = 1;

        switch (entrance) {
            case 0:
                //DoomlikeDungeons.profiler.startTask("Adding Sriral Stair");
                new SpiralStair((int) room.realX, (int) room.realZ).build(this, world, shiftX, shiftZ);
                //DoomlikeDungeons.profiler.endTask("Adding Sriral Stair");
                break;
            case 1:
                //DoomlikeDungeons.profiler.startTask("Adding Top Room");
                new TopRoom((int) room.realX, (int) room.realZ).build(this, world, shiftX, shiftZ);
                //DoomlikeDungeons.profiler.endTask("Adding Top Room");
                break;
            case 2:
            default:
                //DoomlikeDungeons.profiler.startTask("Adding Simple Entrance");
                new SimpleEntrance((int) room.realX, (int) room.realZ).build(this, world, shiftX, shiftZ);
                //DoomlikeDungeons.profiler.endTask("Adding Simple Entrance");
                break;
        }
        //DoomlikeDungeons.profiler.endTask("Adding Entrances");
    }


    /**
     * This will convert one non-entrance node into an entrance node
     * if and only if the number of entrances has not been set to
     * a degree of NONE by the dungeons theme.
     */
    private void addAnEntrance() {
        if (theme.entrances.never() || Config.entranceStyle == EntranceStyle.NONE) return;
        int which = random.nextInt(nodes.length);
        Room it = nodes[which].hubRoom;
        it.chests.clear();
        it.spawners.clear();
        it.hasEntrance = true;
        it.hasSpawners = false;
        numEntrances = 1;
        for (int i = (int) it.realX - 2; i < ((int) it.realX + 2); i++)
            for (int j = (int) it.realZ - 2; j < ((int) it.realZ + 2); j++) {
                map.floorY[i][j] = (byte) it.floorY;
                map.unsetLiquid(i,j);
                map.unsetWall(i, j);
            }
        it.addEntrance(this);
    }
}


