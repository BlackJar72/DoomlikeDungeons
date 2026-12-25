package com.github.xyroc.dldungeons.structure.piece;

import com.github.xyroc.dldungeons.DLDungeons;
import com.github.xyroc.dldungeons.init.ModStructures;
import jaredbgreat.dldungeons.planner.Dungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

import java.util.Random;

public class DLDungeonPiece extends StructurePiece {
    private static final String NBT_KEY_DUNGEON = "Dungeon";

    private final Dungeon dungeon;

    private volatile Tag cachedTag;

    public DLDungeonPiece(BoundingBox boundingBox, Dungeon dungeon) {
        super(ModStructures.DLDUNGEON_PIECE, 0);
        this.boundingBox = boundingBox;
        this.dungeon = dungeon;
    }

    public DLDungeonPiece(StructureManager templates, CompoundTag nbt) {
        super(ModStructures.DLDUNGEON_PIECE, nbt);
        Tag dungeonTag = nbt.get(NBT_KEY_DUNGEON);
        this.dungeon = Dungeon.CODEC.parse(NbtOps.INSTANCE, dungeonTag).getOrThrow(false, error -> {
            throw new RuntimeException("Error decoding dungeon: " + error);
        });
        this.cachedTag = dungeonTag;
    }

    @Override
    public boolean postProcess(WorldGenLevel level, StructureFeatureManager structureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox boundingBox, ChunkPos chunkPos, BlockPos blockPos) {
        dungeon.random = random;
        dungeon.map.buildInChunk(dungeon, chunkPos.x, chunkPos.z, level);
        return true;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        Tag encoded = cachedTag;
        if (encoded == null) {
            DLDungeons.LOGGER.debug("Encoding dungeon at chunk {},{}", dungeon.map.chunkX, dungeon.map.chunkZ);
            encoded = Dungeon.CODEC.encodeStart(NbtOps.INSTANCE, dungeon).getOrThrow(false, (error) -> {
                throw new RuntimeException("Error saving dungeon: " + error);
            });
            cachedTag = encoded;
        }
        tag.put(NBT_KEY_DUNGEON, encoded);
    }

}
