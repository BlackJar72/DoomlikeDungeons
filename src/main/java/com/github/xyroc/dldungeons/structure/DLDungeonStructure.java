package com.github.xyroc.dldungeons.structure;

import com.github.xyroc.dldungeons.DLDungeons;
import com.github.xyroc.dldungeons.structure.piece.DLDungeonPiece;
import jaredbgreat.dldungeons.config.Config;
import jaredbgreat.dldungeons.planner.Dungeon;
import jaredbgreat.dldungeons.util.cache.Coords;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

public class DLDungeonStructure extends StructureFeature<NoneFeatureConfiguration> {

    public DLDungeonStructure() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.UNDERGROUND_STRUCTURES;
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator generator, BiomeSource biomes, long seed, WorldgenRandom random, int chunkX, int chunkZ,
                                     Biome biome, ChunkPos chunkPos, NoneFeatureConfiguration config) {
        return Math.max(Math.abs(chunkX), Math.abs(chunkZ)) >= Config.spawnDistance;
    }

    @Override
    public StructureStartFactory<NoneFeatureConfiguration> getStartFactory() {
        return Start::new;
    }

    private static class Start extends StructureStart<NoneFeatureConfiguration> {

        private Start(StructureFeature<NoneFeatureConfiguration> feature, int chunkX, int chunkZ, BoundingBox box, int references, long seed) {
            super(feature, chunkX, chunkZ, box, references, seed);
        }

        @Override
        public void generatePieces(RegistryAccess registries, ChunkGenerator generator, StructureManager templates, int chunkX, int chunkZ,
                                   Biome biome, NoneFeatureConfiguration config) {
            DLDungeons.LOGGER.debug("Generating dungeon at chunk [{},{}]", chunkX, chunkZ);
            final Dungeon dungeon;
            try {
                dungeon = new Dungeon(random, new Coords(chunkX, chunkZ, 0), biome);
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
            if (dungeon.theme == null) return;
            pieces.add(new DLDungeonPiece(new BoundingBox(
                    dungeon.map.origenX,
                    0,
                    dungeon.map.origenZ,
                    dungeon.map.origenX + dungeon.size.width,
                    generator.getGenDepth(),
                    dungeon.map.origenZ + dungeon.size.width), dungeon));
            calculateBoundingBox();
        }
    }
}
