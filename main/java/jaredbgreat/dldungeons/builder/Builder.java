package jaredbgreat.dldungeons.builder;


/* 
 * Doomlike Dungeons by is licensed the MIT License
 * Copyright (c) 2014-2018 Jared Blackburn
 */	


import static jaredbgreat.dldungeons.builder.RegisteredBlock.lapis;
import static jaredbgreat.dldungeons.builder.RegisteredBlock.placeBlock;
import static jaredbgreat.dldungeons.builder.RegisteredBlock.quartz;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import jaredbgreat.dldungeons.DoomlikeDungeons;
import jaredbgreat.dldungeons.api.DLDEvent;
import jaredbgreat.dldungeons.planner.Dungeon;
import jaredbgreat.dldungeons.util.cache.Coords;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;


public class Builder {
	private static final Map<Coords, Dungeon> DUNGEON_CACHE = new LinkedHashMap<Coords, Dungeon>(16, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Coords, Dungeon> eldest) {
			return size() > 32;
		}
	};
	
	private static boolean debugPole = false;
	
	
	/**
	 * This will place a dungeon into the world, and is called to create the dungeon object 
	 * (which plans the dungeon) when a dungeon is cheated in by command or generated through
	 * the API and have the dungeon built.  Basically, this is used any time and dungeons is 
	 * generated without the use of IChunkGenerator and IChunkProvider objects, that is, not
	 * through an IWorldGenerator.
	 * 
	 * @param random
	 * @param chunkX
	 * @param chunkZ
	 * @param world
	 * @throws Throwable
	 */
	public static void placeDungeon(Random random, int chunkX, int chunkZ, World world) throws Throwable {	
		if(world.isRemote) return; // Do not perform world-gen on the client!
		if (MinecraftForge.TERRAIN_GEN_BUS.post(new DLDEvent.PlaceDungeonBegin(chunkX, chunkZ, world))) return;
		DoomlikeDungeons.profiler.startTask("Create Dungeons");
		Dungeon dungeon = new Dungeon(world.getBiome(new BlockPos((chunkX * 16), 64, (chunkZ * 16))), 
								world, chunkX, chunkZ);
		buildDungeon(dungeon);
		dungeon.preFinalize();
		MinecraftForge.TERRAIN_GEN_BUS.post(new DLDEvent.PlaceDungeonFinish(chunkX, chunkZ, world, dungeon));
        DoomlikeDungeons.profiler.endTask("Create Dungeons");
	}
	
	
	/**
	 * This will place a dungeon into the world, and is called by the Generation handler to 
	 * create the dungeon object (which plans the dungeon) and have the dungeon built.
	 *
	 * @param chunkX
	 * @param chunkZ
	 * @param world
	 * @throws Throwable
	 */
	public static void placeDungeon(int chunkX, int chunkZ, World world) throws Throwable {	
		if(world.isRemote) return; // Do not perform world-gen on the client!
		if (MinecraftForge.TERRAIN_GEN_BUS.post(new DLDEvent.PlaceDungeonBegin(chunkX, chunkZ, world))) return;
		DoomlikeDungeons.profiler.startTask("Create Dungeons");
		Dungeon dungeon = new Dungeon( 
							world.getBiome(new BlockPos((chunkX * 16), 64, (chunkZ * 16))), 
						    world, chunkX, chunkZ);
		if(dungeon.theme != null &&
				(dungeon.theme.dimensionWhitelist.length == 0 ||
						Arrays.stream(dungeon.theme.dimensionWhitelist)
								.anyMatch(id -> id == world.provider.getDimension()))) {
			if(debugPole) debuggingPole(world, chunkX, chunkZ, dungeon);
			buildDungeon(dungeon);
		}
		dungeon.preFinalize();
		MinecraftForge.TERRAIN_GEN_BUS.post(new DLDEvent.PlaceDungeonFinish(chunkX, chunkZ, world, dungeon));
		DoomlikeDungeons.profiler.endTask("Create Dungeons");
	}
	
	
	public static void buildDungeonChunk(final int cx, final int cz, final Coords dc, final World world) throws Throwable {
		Dungeon dungeon = DUNGEON_CACHE.get(dc);
		if(dungeon == null) {
			dungeon = new Dungeon(world, dc);
			DUNGEON_CACHE.put(dc, dungeon);
		}
		if(dungeon.theme != null) {
			dungeon.map.buildInChunk(dungeon, cx, cz);
		}
	}
	
	
	public static void clearCache() {
		DUNGEON_CACHE.clear();
	}
	
	
	public static void buildDungeonsChunk(final int cx, final int cz, final List<Coords> dcs, final World world) throws Throwable {
		for(Coords dc : dcs) {
			buildDungeonChunk(cx, cz, dc, world);
		}
	}
	
	
	/**
	 * This will build the dungeon into the world, technically by having the dungeons map
	 * build itself.
	 * 
	 * @param dungeon
	 */
	public static void buildDungeon(Dungeon dungeon /*TODO: Parameters*/) {
		//System.out.println("[DLDUNGONS] Inside Builder.placeDungeon; building dungeon");
		//if(dungeon.theme != null) dungeon.map.build(dungeon);
		if(dungeon.theme != null) dungeon.map.buildByChunks(dungeon);
	}
	
	
	/**
	 * This will build a quartz pillar to appear in the center of the dungeon from y=16 to y=240, 
	 * and a lapis lazuli boarder to appear around the area allotted for the dungeon at y=80.
	 * 
	 * This is only called if debugPole == true.
	 * 
	 * @param world
	 * @param chunkX
	 * @param chunkZ
	 * @param dungeon
	 */
	public static void debuggingPole(World world, int chunkX, int chunkZ, Dungeon dungeon) {
		int x = (chunkX * 16) + 8;
		int z = (chunkZ * 16) + 8;
		for(int y = 16; y <= 241; y++) placeBlock(world, x, y, z, quartz);
		for(int i = -dungeon.size.radius; i <= dungeon.size.radius; i++) {
			placeBlock(world, x - dungeon.size.radius, 80, z + i, lapis);
			placeBlock(world, x + dungeon.size.radius, 80, z + i, lapis);
			placeBlock(world, x + i, 80, z - dungeon.size.radius, lapis);
			placeBlock(world, x + i, 80, z + dungeon.size.radius, lapis);
		}		
	}
	
	
	/**
	 * Set the debugPole variable.  Setting this to true will cause a quartz pillar to appear in the
	 * center of the dungeon from y=16 to y=240, and a lapis lazuli boarder to appear around the area
	 * allotted for the dungeon at y=80. 
	 * 
	 * @param val 
	 */
	public static void setDebugPole(boolean val) {
		debugPole = val;
	}
}
