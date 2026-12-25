package jaredbgreat.dldungeons.builder;

import com.github.xyroc.dldungeons.DLDungeons;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.common.MinecraftForge;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipOutputStream;

public final class BlockSaveHandler {
    private static final String FILE_NAME = "dld_block_data.dat";


    private List<String> blocks;
    private List<BlockFamily> blockFamilies;

    public static final Codec<BlockSaveHandler> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(
                    BlockFamily.CODEC.listOf().fieldOf("families").forGetter( handler -> handler.blockFamilies),
                    Codec.STRING.listOf().fieldOf("blocks").forGetter((handler -> handler.blocks))
            )
            .apply(instance, (families, blocks) -> {
                final BlockSaveHandler handler = new BlockSaveHandler();
                handler.blockFamilies = families;
                handler.blocks = blocks;
                return handler;
            }));


    public static void handleLoad() {
        // Using this instance allows a single codec to handle all everythings, encoding the class instance
        // and saving it into a file.
        BlockSaveHandler handler = new BlockSaveHandler();
        handler.handleLoadInstance();
    }


    private void handleLoadInstance() {
        for(String block : blocks) {
            RegisteredBlock.addOnLoad(block);
        }
        for(BlockFamily family : blockFamilies) {
            if(family != null) {
                BlockFamily.addFromLoad(family);
            }
        }
    }


    public static void handleSave() {
        // Using this instance allows a single codec to handle all everythings, encoding the class instance
        // and saving it into a file.
        BlockSaveHandler handler = new BlockSaveHandler();
        handler.handleSaveInstance();
    }


    private void handleSaveInstance() {
        blockFamilies = BlockFamily.getFamiliesAsList();
        blocks = RegisteredBlock.getRegisteredNames();
        DataResult<Tag> saveResults = CODEC.encodeStart(NbtOps.INSTANCE, this);
        saveResults
                .resultOrPartial(DLDungeons.LOGGER::error)
                .ifPresent(this::saveData);
    }


    private void saveData(Tag tag) {
        System.out.println();
        System.out.println(tag.getAsString());
        System.out.println();
    }



//********************************************************************************************************************//
//                                              GENERAL HELPER METHODS                                                //
//********************************************************************************************************************//



    public static List<String> stringsToList(IBlockPlacer[] array) {
        List<IBlockPlacer> bl = Arrays.asList(array);
        List<String> output = new ArrayList<>(bl.size());
        for(IBlockPlacer bp : bl) {
            output.add(bp.getName());
        }
        return output;
    }
}
