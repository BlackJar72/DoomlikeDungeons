package jaredbgreat.dldungeons.themes;

/* 
 * Doomlike Dungeons by is licensed the MIT License
 * Copyright (c) 2014-2018 Jared Blackburn
 */


import jaredbgreat.dldungeons.builder.RegisteredBlock;
import jaredbgreat.dldungeons.config.Config;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.worldgen.biome.BiomeData;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;


/**
 * Themes represent dungeon styles, including blocks and mobs 
 * to use; and variables influencing architectural style elements 
 * such as the amount of symmetry, complexity, and height variability; 
 * and the frequency of various features such as platforms, sub-rooms, 
 * and pools of liquid. 
 * 
 * Each theme is tagged to appear in certain biome types and at certain 
 * altitudes.
 * 
 * As with Room, this class is not truly encapsulated.  While this could 
 * be fixed, so much of the code has since been written based on the 
 * unencapsulated version that at this time there is no plan to improve 
 * this.
 * 
 * @author Jared Blackburn
 *
 */
public class Theme {

	public enum BlockCats {
		AIR (0),
		WALLS (1),
		CAVEWALLS (2),
		FLOORS (3),
		CEILINGS (4),
		FENCING (5),
		LIQUIDS (6),
		PILLARBLOCK (7);

		int index;

		BlockCats(int i) { index = 1; }
	}

	/**
	 * Default theme used for every dungeon, because it's simpler.
	 * After all, this is just a Proof of Concept!
	 */
	public static final Theme PLACEHOLDER_THEME = new Theme();

	public static final ConcurrentHashMap<String, Theme> themeMap = new ConcurrentHashMap<>();
	public static final CopyOnWriteArrayList<Theme> themes = new CopyOnWriteArrayList<>();
	public static final CopyOnWriteArrayList<Theme> overworldThemes = new CopyOnWriteArrayList<>();
	public static final CopyOnWriteArrayList<Theme> oceanicThemes = new CopyOnWriteArrayList<>();
	public static final CopyOnWriteArrayList<Theme> netherThemes = new CopyOnWriteArrayList<>();

	static {
		PLACEHOLDER_THEME.air = makeBlockList(new String[] {"minecraft:air"});
		PLACEHOLDER_THEME.walls = makeBlockList(new String[] {"minecraft:stone_bricks"});
		PLACEHOLDER_THEME.caveWalls = makeBlockList(new String[] {"minecraft:cobblestone"});
		PLACEHOLDER_THEME.floors = makeBlockList(new String[] {"minecraft:cracked_stone_bricks"});
		PLACEHOLDER_THEME.ceilings = makeBlockList(new String[] {"minecraft:bricks"});
		PLACEHOLDER_THEME.fencing = makeBlockList(new String[] {"minecraft:air"});
		PLACEHOLDER_THEME.liquid = makeBlockList(new String[] {"minecraft:water"});
		PLACEHOLDER_THEME.pillarBlock = makeBlockList(new String[] {"minecraft:oak_planks"});

		// No, these will not all be default themes -- though probably all will appear in at least one
		PLACEHOLDER_THEME.commonMobs.add("minecraft:zombie");
		PLACEHOLDER_THEME.commonMobs.add("minecraft:skeleton");
		PLACEHOLDER_THEME.commonMobs.add("minecraft:spider");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:creeper");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:enderman");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:cave_spider");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:husk");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:stray");
		PLACEHOLDER_THEME.hardMobs.add("minecraft:pillager");
		PLACEHOLDER_THEME.bruteMobs.add("minecraft:witch");
		PLACEHOLDER_THEME.bruteMobs.add("minecraft:ravager");
		PLACEHOLDER_THEME.eliteMobs.add("minecraft:ravager");
		PLACEHOLDER_THEME.bossMobs.add("minecraft:warden");
	}
	
	public String name;
	public int version = 0;

	public EnumSet<ThemeType> type  = EnumSet.noneOf(ThemeType.class);
	public EnumSet<ThemeFlags> flags = EnumSet.noneOf(ThemeFlags.class);
	
	public int minY;
	public int maxY;
	public boolean buildFoundation;
	
	public SizeElement sizes;
	
	public Element outside;		// Roofless, wall-less rooms (intend for outdoors in surface dungeons)
	public Element liquids;		// Quantity of water / lava pools
	public Element subrooms;	// Rooms budding of from the main one
	public Element islands;		// Rooms inside rooms	
	public Element pillars;		// Uh, pillars / columns, duh!
	public Element fences;		// Uh, fences, duh!
	public Element symmetry;	// How symmetrical rooms are (technically, chance of axis mirroring)
	public Element variability;	// Inconsistency, that chance of using a different style in some place
	public Element degeneracy;	// Chance of walls / ceilings not spawning over air blocks (idea taken from Greymerk)
	public Element complexity;	// Basically how many shape primitives to add
	public Element verticle;	// How many height change and how much height change
	public Element entrances;	// Ways in and out / number of entrance/exit nodes (others are destination / treasure nodes)
	public Element naturals;    // An alternative cave done in 2 1/2 D
	
	public int[] air;
	public int[] walls;
	public int[] caveWalls;
	public int[] floors;
	public int[] ceilings;
	public int[] fencing;
	public int[] liquid;
	public int[] pillarBlock;

	public ArrayList<String> commonMobs = new ArrayList<String>();
	public ArrayList<String> hardMobs = new ArrayList<String>();
	public ArrayList<String> bruteMobs = new ArrayList<String>();
	public ArrayList<String> eliteMobs = new ArrayList<String>();
	public ArrayList<String> bossMobs = new ArrayList<String>();
	public ArrayList<String>[] allMobs;
	
	public String lootCat;
	
	
	public Theme() {
		minY = 10;
		maxY = 50;
		buildFoundation = true;
		sizes = new SizeElement(2, 5, 10, 5, 1);	
		outside = new Element(25,  0,  0,  0,  0,  0);
		liquids = new Element(1,  30, 50, 20, 10,  0);
		subrooms = new Element(0, 5, 25, 60, 25,  5);
		islands = new Element(5,  50, 10, 50, 20,  0);	
		pillars = new Element(5,  30, 60, 40, 20,  0);
		symmetry = new Element(5,  15, 30, 75, 25,  0);
		variability = new Element(5,  10, 25, 75, 50, 25);
		degeneracy = new Element(50,  5, 15, 50, 10,  0);
		complexity = new Element(5,  10, 25, 75, 15,  0);
		verticle = new Element(5,  10, 25, 20, 10,  0);
		entrances = new Element(2,   5, 25, 50, 15,  3);
		fences = new Element(15, 25, 55, 15,  0, 0);
		naturals = new Element(25, 5, 20, 10,  0, 0);
		air = makeBlockList(new String[]{});
		walls = makeBlockList(new String[]{});
		caveWalls = makeBlockList(new String[]{});
		floors = makeBlockList(new String[]{});
		ceilings = makeBlockList(new String[]{});
		fencing = makeBlockList(new String[]{});
		liquid = makeBlockList(new String[]{});
		pillarBlock = makeBlockList(new String[]{});
		lootCat = "dldungeonsjbg:chests";
		
		fixMobs();
	}


	public int[] getBlockType(BlockCats category) {
        switch (category) {
			case AIR:
				return air;
			case WALLS:
				return walls;
			case CAVEWALLS:
				return  caveWalls;
			case FLOORS:
				return  floors;
			case CEILINGS:
				return ceilings;
			case FENCING:
				return fencing;
			case LIQUIDS:
				return liquid;
			case PILLARBLOCK:
				return pillarBlock;
			default: return null;
        }
	}


	public int[] setBlockType(BlockCats category, int[] data) {
		switch (category) {
			case AIR:
				air = data;
				return air;
			case WALLS:
				walls = data;
				return walls;
			case CAVEWALLS:
				caveWalls = data;
				return  caveWalls;
			case FLOORS:
				floors = data;
				return  floors;
			case CEILINGS:
				ceilings = data;
				return ceilings;
			case FENCING:
				fencing = data;
				return fencing;
			case LIQUIDS:
				liquid = data;
				return liquid;
			case PILLARBLOCK:
				pillarBlock = data;
				return pillarBlock;
			default: return null;
		}
	}



	public static CompletableFuture<Void> SortThemes() {
		themes.clear();
		for(String key : themeMap.keySet()) {
			themes.add(themeMap.get(key));
		}
		return CompletableFuture.runAsync(() -> {
			for (Theme theme : themes) {
				System.out.println("DLD: Sorting theme " + theme.name);
				if (theme.flags.contains(ThemeFlags.OCEANIC)) {
					oceanicThemes.add(theme);
				} else if (theme.flags.contains(ThemeFlags.NETHER)) {
					netherThemes.add(theme);
				} else {
					overworldThemes.add(theme);
				}
			}
		});
	}


	public static Theme getOverworldTheme(RandomSource random, Holder<Biome> biome) {
		List<Theme> options;
		if(biome.is(BiomeTags.IS_NETHER)) {
			options = netherThemes;
		} else if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)) {
			options = oceanicThemes;
		} else {
			if(overworldThemes.isEmpty()) return PLACEHOLDER_THEME;
			options = overworldThemes;
		}
		options = options.stream().filter(theme -> !Config.disabledThemes.contains(theme.name)).toList();
		return options.isEmpty() ? null : options.get(random.nextInt(options.size()));
	}


	public List<String> getMobs(int level) {
		return allMobs[level].stream()
				.filter(mob -> !Config.disabledMobs.contains(Config.fullName(mob, "minecraft"))).toList();
	}


	public static void purgeThemes() {
		themeMap.clear();
		themes.clear();
		overworldThemes.clear();
		netherThemes.clear();
		oceanicThemes.clear();
	}

	
	/**
	 * Add a mob to the list of mobs at the given difficulty level.
	 * 
	 * @param mob
	 * @param level
	 */
	public void addMob(String mob, int level) {
		switch(level) {
		case 0:
			if(!commonMobs.contains(mob)) commonMobs.add(mob);
			return;
		case 1:
			if(!hardMobs.contains(mob)) hardMobs.add(mob);
			return;
		case 2:
			if(!bruteMobs.contains(mob)) bruteMobs.add(mob);
			return;
		case 3:
			if(!eliteMobs.contains(mob)) eliteMobs.add(mob);
			return;
		default:
			System.err.println("[DLDUNGEONS] Failed to add mob " + mob + " to theme " 
					+ name + ", illegal difficulty level " + level + " (use 0 to 3).");
		}
	}
	
	
	/**
	 * Remove a mob from the list of mobs with the given difficulty 
	 * level.  This primarily for use with API to allow other mods 
	 * to remove mobs, presumably when replacing then with an alternative.
	 * 
	 * @param mob
	 * @param level
	 */
	public void removeMob(String mob, int level) {
		switch(level) {
		case 0:
			while(commonMobs.contains(mob)) commonMobs.remove(mob);
			return;
		case 1:
			while(hardMobs.contains(mob)) hardMobs.remove(mob);
			return;
		case 2:
			while(bruteMobs.contains(mob)) bruteMobs.remove(mob);
			return;
		case 3:
			while(eliteMobs.contains(mob)) eliteMobs.remove(mob);
			return;
		default:
			System.err.println("[DLDUNGEONS] Failed to remove mob " + mob + " to theme " 
					+ name + ", illegal difficulty level " + level + " (use 0 to 3).");
			return;
		}
	}
	
	
	/**
	 * This makes sure that the complete set of lists has all 
	 * of its elements (levels) set to the appropriate lists.
	 */
	public void fixMobs() {
		allMobs = new ArrayList[5];
		allMobs[0] = printListDebug(commonMobs);
		allMobs[1] = printListDebug(hardMobs);
		allMobs[2] = printListDebug(bruteMobs);
		allMobs[3] = printListDebug(eliteMobs);
		allMobs[4] = printListDebug(bossMobs);
	}


	private ArrayList printListDebug(ArrayList list) {/*
		System.out.println(list);
		for(Object o : list) {
			System.out.println(" \t " + o);
		}*/
		return list;
	}
	
	
	@Override
	public String toString() {
		if(name == null) return "null:" + super.toString();
		return name;
	}
	
	
	/**
	 * Register a block from the theme with the dungeon 
	 * block registry.
	 * 
	 * @param block
	 * @return
	 */
	private static int makeDBlock(String block) {
		return RegisteredBlock.add(block);
	}
	
	
	/**
	 * Convert String block names read from the theme file to integer 
	 * id's representing the blocks in terms of the dungeon block 
	 * registry.
	 * 
	 * @param in
	 * @return
	 */
	private static int[] makeBlockList(String[] in) {
		int[] out = new int[in.length];
		for(int i = 0; i < in.length; i++) 
			out[i] = makeDBlock(in[i]);
		return out;
	}
	
}
