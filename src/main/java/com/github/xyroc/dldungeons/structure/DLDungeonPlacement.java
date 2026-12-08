package com.github.xyroc.dldungeons.structure;

import com.github.xyroc.dldungeons.init.ModStructureTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import jaredbgreat.dldungeons.config.Config;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;

public class DLDungeonPlacement extends RandomSpreadStructurePlacement {

    public static final MapCodec<DLDungeonPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> placementCodec(instance)
            .and(instance.group(
                    Codec.intRange(1, 4096).fieldOf("spacing").forGetter(DLDungeonPlacement::spacing),
                    Codec.intRange(0, 4096).fieldOf("separation").forGetter(DLDungeonPlacement::separation),
                    RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(DLDungeonPlacement::spreadType)))
            .apply(instance, DLDungeonPlacement::new));

    private DLDungeonPlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod, float frequency, int salt,
                               Optional<ExclusionZone> exclusionZone, int spacing, int separation, RandomSpreadType spreadType) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone,
                scale(spacing), Math.min(scale(separation), scale(spacing) - 1), spreadType);
    }

    private static int scale(int chunks) {
        return Math.max(1, (int) Math.round(chunks * Config.dungeonSpacing));
    }

    @Override
    public StructurePlacementType<?> type() {
        return ModStructureTypes.DLDUNGEON_PLACEMENT.get();
    }

}
