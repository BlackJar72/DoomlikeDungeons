package jaredbgreat.dldungeons.pieces.chests;

import com.github.xyroc.dldungeons.DLDungeons;
import net.minecraft.core.Registry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;

public class ModLoot {
    public static final LootPoolEntryType DUNGEON_CHEST = new LootPoolEntryType(new DungeonChestEntry.Serializer());

    public static void init() {
        Registry.register(Registry.LOOT_POOL_ENTRY_TYPE, DLDungeons.resource("dungeon_chest"), DUNGEON_CHEST);
    }
}
