package com.github.xyroc.dldungeons.init;

import com.github.xyroc.dldungeons.DLDungeons;
import com.github.xyroc.dldungeons.structure.DLDungeonStructure;
import com.github.xyroc.dldungeons.structure.piece.DLDungeonPiece;
import jaredbgreat.dldungeons.config.Config;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.fml.event.server.FMLServerAboutToStartEvent;

import java.util.HashMap;
import java.util.Map;

public class ModStructures {
    private static final int SPACING = 32;
    private static final int SEPARATION = 12;
    private static final int SALT = 4027649;

    public static final StructureFeature<NoneFeatureConfiguration> DLDUNGEON = new DLDungeonStructure();
    public static final ConfiguredStructureFeature<?, ?> CONFIGURED_DLDUNGEON = DLDUNGEON.configured(FeatureConfiguration.NONE);
    public static final StructurePieceType DLDUNGEON_PIECE = DLDungeonPiece::new;

    public static void register(RegistryEvent.Register<StructureFeature<?>> event) {
        event.getRegistry().register(DLDUNGEON.setRegistryName(DLDungeons.resource("dldungeon")));
        StructureFeature.STRUCTURES_REGISTRY.put(DLDungeons.resource("dldungeon").toString(), DLDUNGEON);
    }

    public static void init() {
        Registry.register(Registry.STRUCTURE_PIECE, DLDungeons.resource("dldungeonpiece"), DLDUNGEON_PIECE);
        Registry.register(BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE, DLDungeons.resource("dldungeon"), CONFIGURED_DLDUNGEON);
    }

    public static void addToBiome(BiomeLoadingEvent event) {
        Biome.BiomeCategory category = event.getCategory();
        if (category != Biome.BiomeCategory.THEEND && category != Biome.BiomeCategory.NONE) {
            event.getGeneration().addStructureStart(CONFIGURED_DLDUNGEON);
        }
    }

    public static void addToDimensions(FMLServerAboutToStartEvent event) {
        int spacing = scale(SPACING);
        StructureFeatureConfiguration placement =
                new StructureFeatureConfiguration(spacing, Math.min(scale(SEPARATION), spacing - 1), SALT);
        event.getServer().getWorldData().worldGenSettings().dimensions().entrySet().forEach(dimension -> {
            if (dimension.getKey() == LevelStem.OVERWORLD || dimension.getKey() == LevelStem.NETHER) {
                StructureSettings settings = dimension.getValue().generator().getSettings();
                Map<StructureFeature<?>, StructureFeatureConfiguration> structures = new HashMap<>(settings.structureConfig());
                structures.put(DLDUNGEON, placement);
                settings.structureConfig = structures;
            }
        });
    }

    private static int scale(int chunks) {
        return Math.max(1, (int) Math.round(chunks * Config.dungeonSpacing));
    }
}
