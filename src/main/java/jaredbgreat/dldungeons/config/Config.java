package jaredbgreat.dldungeons.config;

import com.github.xyroc.dldungeons.DLDungeons;
import jaredbgreat.dldungeons.pieces.chests.Chest;
import jaredbgreat.dldungeons.pieces.chests.ChestLootStyle;
import jaredbgreat.dldungeons.pieces.chests.DungeonLoot;
import jaredbgreat.dldungeons.rooms.Room;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = DLDungeons.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();


    //*****************************************************************************************************************/
    //                                          BEGIN DEFINING CONFIG OPTIONS                                         //
    //*****************************************************************************************************************/

    private static final ForgeConfigSpec.EnumValue<Difficulty> DIFFICULTY = BUILDER
            .comment(" DIFFICULTY: How hard do you want your dungeons? This is about spawner placement, not related to game difficulty: ")
            .comment(" " + Difficulty.NONE + " = " + Difficulty.NONE.label)
            .comment(" " + Difficulty.BABY + " = " + Difficulty.BABY.label)
            .comment(" " + Difficulty.NOOB + " = " + Difficulty.NOOB.label)
            .comment(" " + Difficulty.NORM + " = " + Difficulty.NORM.label)
            .comment(" " + Difficulty.HARD + " = " + Difficulty.HARD.label)
            .comment(" " + Difficulty.NUTS + " = " + Difficulty.NUTS.label)
            .comment(" The default (NORM for normal) is probably good for most players.")
            .comment(" Nightmare (NUTS) if for those who want wither boss and warden spanwers!")
            .defineEnum("Difficulty", Difficulty.NORM);

    private static final ForgeConfigSpec.BooleanValue CULL_SPAWNRS = BUILDER
            .comment(" If true dungeons will remove some spanwers from smaller dungeons.")
            .comment("This will try to give all dungeons a spawner density no greater than that typical ")
            .comment("of a size Large dungeon.  This mostly effects Small and Tiny dungeons.)")
            .define("Cull Spawners", true);

    private static final ForgeConfigSpec.EnumValue<DungeonSize> DUNGEON_SIZE = BUILDER
            .comment("MIXED lets each dungeon's theme pick a size. Smaller dungeons can have more empty spawners.")
            .defineEnum("Dungeon Size", hadAllHugeOff() ? DungeonSize.MIXED : DungeonSize.HUGE);

    private static final ForgeConfigSpec.DoubleValue ROOM_SIZE = BUILDER
            .comment("Multiplies how wide rooms are. Bigger rooms means fewer of them.")
            .defineInRange("Room Size", 1.0, 0.5, 3.0);

    private static final ForgeConfigSpec.DoubleValue ROOM_HEIGHT = BUILDER
            .comment("Multiplies how tall rooms are. Very tall rooms can poke out of the ground.")
            .defineInRange("Room Height", 1.0, 0.5, 3.0);

    private static final ForgeConfigSpec.BooleanValue OCEAN_ABOVE_WATER = BUILDER
            .comment("If true, Room Height and Dungeon Depth can push ocean dungeons above the water.")
            .define("Ocean Dungeons Above Water", false);

    private static final ForgeConfigSpec.IntValue DUNGEON_DEPTH = BUILDER
            .comment("Moves dungeons down by this many blocks. Negative numbers move them up.")
            .defineInRange("Dungeon Depth", 0, -50, 50);

    private static final ForgeConfigSpec.DoubleValue SPAWNER_AMOUNT = BUILDER
            .comment("Multiplies how many spawners dungeons have. Boss rooms keep their boss unless this is 0.")
            .defineInRange("Spawner Amount", 1.0, 0.0, 5.0);

    private static final ForgeConfigSpec.DoubleValue CHEST_AMOUNT = BUILDER
            .comment("Multiplies how many chests dungeons have. Boss rooms keep their treasure unless this is 0.")
            .defineInRange("Chest Amount", 1.0, 0.0, 5.0);

    private static final ForgeConfigSpec.BooleanValue CEILING_SPAWNERS = BUILDER
            .comment("If false, spawners are never placed on ceilings.")
            .define("Ceiling Spawners", true);

    private static final ForgeConfigSpec.DoubleValue DUNGEON_SPACING = BUILDER
            .comment("Multiplies the distance between dungeons.")
            .defineInRange("Dungeon Spacing", 1.0, 0.5, 10.0);

    private static final ForgeConfigSpec.IntValue SPAWN_DISTANCE = BUILDER
            .comment("Dungeons won't generate within this many chunks of 0, 0.")
            .defineInRange("Spawn Distance", 0, 0, 1000);

    private static final ForgeConfigSpec.BooleanValue BIG_HUBS = BUILDER
            .comment(" If true entrance and \"boss\" rooms will have extra high ceilings, good with tall mobs.")
            .define("Big Hubs", false);

    private static final ForgeConfigSpec.BooleanValue EASY_FIND = BUILDER
            .comment(" If true all dungeons will have at least one entrance from the surface ")
            .comment(" and entrances will have a small building or ruin on top.")
            .define("Easy Find", true);

    private static final ForgeConfigSpec.BooleanValue SINGLE_ENTRANCE = BUILDER
            .comment(" If true all have exactly one entrance.")
            .define("Only Single Entrance", false);

    private static final ForgeConfigSpec.EnumValue<EntranceStyle> ENTRANCE_STYLE = BUILDER
            .comment("The way into dungeons. RANDOM only picks BUILDING or RUIN if Easy Find is on.")
            .defineEnum("Entrance Style", EntranceStyle.RANDOM);

    private static final ForgeConfigSpec.BooleanValue STAIR_PILLAR = BUILDER
            .comment("If false, entrance stairs don't have a pillar down the middle.")
            .define("Stair Pillar", true);

    private static final ForgeConfigSpec.BooleanValue ALLOW_DEGENERATION = BUILDER
            .comment(" If true some rooms in some dungeons will merge with caves and other open areas; ")
            .comment(" technically this is done by having walls, ceiling, and less often floors not replace air blocks.")
            .define("Allow Degeneration", true);

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_THEMES = BUILDER
            .comment("Themes to turn off: common, dank, desert, frozen, jungle, mesa, nether, oceanic, urban, villagelike, volcanic")
            .defineListAllowEmpty("Disabled Themes", List.of(), name -> name instanceof String);

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_MOBS = BUILDER
            .comment("Mobs that won't get spawners, like \"minecraft:creeper\".")
            .defineListAllowEmpty("Disabled Mobs", List.of(), name -> name instanceof String);

    private static final ForgeConfigSpec.BooleanValue NERF_LOOT = BUILDER
            .comment("If true this will limit the amount of level 8 loot found with anything less than a true boss")
            .comment("(This includes epic, sometimes somewhat cheaty items,)")
            .define("Nerf Epic Loot", false);

    private static final ForgeConfigSpec.IntValue LOOT_BONUS = BUILDER
            .comment("Modifies the value of loot, incase you think its too stingy.")
            .defineInRange("Loot Bonus", 0, -9, 9);

    private static final ForgeConfigSpec.EnumValue<ChestLootStyle> LOOT_STYLE = BUILDER
            .comment("Mixed: Chests have mixed loot tables.")
            .comment("Original: Uses original 1/3 random-mixed third loot.")
            .defineEnum("Chest Loot Style", ChestLootStyle.ORIGINAL);

    private static final ForgeConfigSpec.IntValue A1 = BUILDER
            .comment("Part of the formula for determine how many items go in basic chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A1 + (Room Difficulty / B1)) + C1")
            .defineInRange("Common Chest A1", 3, 0, 9);

    private static final ForgeConfigSpec.IntValue B1 = BUILDER
            .comment("Part of the formula for determine how many items go in basic chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A1 + (Room Difficulty / B1)) + C1")
            .defineInRange("Common Chest B1", 1, 0, 9);

    private static final ForgeConfigSpec.IntValue C1 = BUILDER
            .comment("Part of the formula for determine how many items go in basic chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A1 + (Room Difficulty / B1)) + C1")
            .defineInRange("Common Chest C1", 3, 0, 9);

    private static final ForgeConfigSpec.IntValue A2 = BUILDER
            .comment("Part of the formula for determine how many items of each category go in \"boss room\" treasure chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A2 + (Room Difficulty / B2)) + C2")
            .comment("The categories for these items are healing, gear, and loot.")
            .defineInRange("Common Chest A2", 1, 0, 9);

    private static final ForgeConfigSpec.IntValue B2 = BUILDER
            .comment("Part of the formula for determine how many items of each category go in \"boss room\" treasure chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A2 + (Room Difficulty / B2)) + C2")
            .comment("The categories for these items are healing, gear, and loot.")
            .defineInRange("Common Chest B2", 1, 0, 9);

    private static final ForgeConfigSpec.IntValue C2 = BUILDER
            .comment("Part of the formula for determine how many items of each category go in \"boss room\" treasure chests.")
            .comment("Formula for number of loot items: number of items = random.NextIt(A2 + (Room Difficulty / B2)) + C2")
            .comment("The categories for these items are healing, gear, and loot.")
            .defineInRange("Common Chest C2", 1, 0, 9);

    static {
        BUILDER.comment("How much of each feature dungeons have. THEME leaves it up to the dungeon's theme.").push("Style");
    }

    public static final ForgeConfigSpec.EnumValue<StyleAmount> CAVES = style("Caves", "Cave-like rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> POOLS = style("Pools", "Pools of water, lava or other blocks.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> PILLARS = style("Pillars", "Pillars inside rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> MINI_ROOMS = style("Mini Rooms", "Small rooms inside bigger rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> SIDE_DOORS = style("Side Doors", "Extra doors that can lead to side rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> OPEN_ROOMS = style("Open Rooms", "Rooms without walls or a ceiling.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> FENCES = style("Fences", "Fences around open rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> HEIGHT_CHANGES = style("Height Changes", "Raised and sunken floors. Also makes rooms taller.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> SYMMETRY = style("Symmetry", "Rooms that mirror themselves.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> COMPLEXITY = style("Complexity", "How much is built inside rooms.");
    public static final ForgeConfigSpec.EnumValue<StyleAmount> BLOCK_VARIETY = style("Block Variety", "Rooms that use different blocks from the rest of the dungeon.");

    static {
        BUILDER.pop();
    }

    //*****************************************************************************************************************/
    //                                          ENDING CONFIG OPTIONS                                                 //
    //*****************************************************************************************************************/

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean cullSpawners;
    public static DungeonSize dungeonSize = DungeonSize.HUGE;
    public static double roomSize = 1.0;
    public static double roomHeight = 1.0;
    public static boolean oceanAboveWater;
    public static int dungeonDepth;
    public static double spawnerAmount = 1.0;
    public static double chestAmount = 1.0;
    public static boolean ceilingSpawners = true;
    public static double dungeonSpacing = 1.0;
    public static int spawnDistance;
    public static boolean bigHubs;
    public static boolean easyFind;
    public static boolean singleEntrance;
    public static EntranceStyle entranceStyle = EntranceStyle.RANDOM;
    public static boolean stairPillar = true;
    public static boolean allowDegeneration;
    public static Set<String> disabledThemes = new HashSet<>();
    public static Set<String> disabledMobs = new HashSet<>();


    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        DLDungeons.LOGGER.info("Loading config!");
        Difficulty.setDifficulty(DIFFICULTY.get());
        cullSpawners = CULL_SPAWNRS.get();
        dungeonSize = DUNGEON_SIZE.get();
        roomSize = ROOM_SIZE.get();
        roomHeight = ROOM_HEIGHT.get();
        oceanAboveWater = OCEAN_ABOVE_WATER.get();
        dungeonDepth = DUNGEON_DEPTH.get();
        spawnerAmount = SPAWNER_AMOUNT.get();
        chestAmount = CHEST_AMOUNT.get();
        ceilingSpawners = CEILING_SPAWNERS.get();
        dungeonSpacing = DUNGEON_SPACING.get();
        spawnDistance = SPAWN_DISTANCE.get();
        bigHubs = BIG_HUBS.get();
        easyFind = EASY_FIND.get();
        singleEntrance = SINGLE_ENTRANCE.get();
        entranceStyle = ENTRANCE_STYLE.get();
        stairPillar = STAIR_PILLAR.get();
        allowDegeneration = ALLOW_DEGENERATION.get();
        disabledThemes = fullNames(DISABLED_THEMES.get(), DLDungeons.MODID);
        disabledMobs = fullNames(DISABLED_MOBS.get(), "minecraft");
        Room.setLootBonus(LOOT_BONUS.get());
        Chest.setNerf(NERF_LOOT.get());
        DungeonLoot.setNumbers(A1.get(), B1.get(), C1.get(), A2.get(), B2.get(), C2.get());
        DungeonLoot.setStyle(LOOT_STYLE.get());
    }




    private static boolean returnTrue(final Object obj) {
        return true;
    }


    private static ForgeConfigSpec.EnumValue<StyleAmount> style(String name, String comment) {
        return BUILDER.comment(comment).defineEnum(name, StyleAmount.THEME);
    }


    private static Set<String> fullNames(List<? extends String> names, String namespace) {
        return names.stream().map(name -> fullName(name, namespace)).collect(Collectors.toSet());
    }


    public static String fullName(String name, String namespace) {
        name = name.trim().toLowerCase(Locale.ROOT);
        return name.contains(":") ? name : namespace + ":" + name;
    }


    private static boolean hadAllHugeOff() {
        try {
            return Files.readString(FMLPaths.CONFIGDIR.get().resolve(DLDungeons.MODID + "-common.toml"))
                    .contains("\"All Huge\" = false");
        } catch (IOException e) {
            return false;
        }
    }

}
