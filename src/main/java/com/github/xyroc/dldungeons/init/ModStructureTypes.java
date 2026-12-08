package com.github.xyroc.dldungeons.init;

import com.github.xyroc.dldungeons.DLDungeons;
import com.github.xyroc.dldungeons.structure.DLDungeonPlacement;
import com.github.xyroc.dldungeons.structure.DLDungeonStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public class ModStructureTypes {

    public static StructureType<?> DLDUNGEON;
    public static final StructurePlacementType<DLDungeonPlacement> DLDUNGEON_PLACEMENT = () -> DLDungeonPlacement.CODEC;

    public static void init() {
        DLDUNGEON = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, DLDungeons.resource("dldungeon"), () -> DLDungeonStructure.CODEC);
        Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, DLDungeons.resource("dldungeon"), DLDUNGEON_PLACEMENT);
    }

}
