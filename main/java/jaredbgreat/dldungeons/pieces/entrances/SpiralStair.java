package jaredbgreat.dldungeons.pieces.entrances;


/* 
 * Doomlike Dungeons by is licensed the MIT License
 * Copyright (c) 2014-2018 Jared Blackburn
 */	

import jaredbgreat.dldungeons.ConfigHandler;
import jaredbgreat.dldungeons.builder.RegisteredBlock;
import jaredbgreat.dldungeons.planner.Dungeon;
import net.minecraft.block.Block;
import net.minecraft.world.World;


public class SpiralStair extends AbstractEntrance {

	
	public SpiralStair(int x, int z) {
		super(x, z);
	}

	
	@Override
	public void build(Dungeon dungeon, World world) {
		int wx = x + dungeon.map.shiftX;
		int wz = z + dungeon.map.shiftZ;
		int bottom = dungeon.map.floorY[x][z];
		int top = world.getActualHeight();
		//int top = world.getChunkFromChunkCoords(wx / 16, wz / 16).getHeight(wx, wz);
		while(!RegisteredBlock.isGroundBlock(world, wx, top, wz)) top--;
		top++;
		int side = dungeon.random.nextInt(4);
		for(int i = bottom; i < top; i++) {
			int sx, sz;
			if(ConfigHandler.stairPillar) RegisteredBlock.place(world, wx, i, wz, dungeon.wallBlock1);
			else RegisteredBlock.deleteBlock(world, wx, i, wz);
			switch (side) {
			case 0:
				RegisteredBlock.placeBlock(world, wx+1, i, wz,   STAIR_SLAB, 0, 3);
				RegisteredBlock.placeBlock(world, wx+1, i, wz+1, STAIR_SLAB, 8, 3);
				// Empty space
				RegisteredBlock.deleteBlock(world, wx,    i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1,  i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1,  i,   wz);
				RegisteredBlock.deleteBlock(world, wx-1,  i, wz-1);
				RegisteredBlock.deleteBlock(world, wx,    i, wz-1);
				RegisteredBlock.deleteBlock(world, wx+1,  i, wz-1);
				break;
			case 1:
				RegisteredBlock.placeBlock(world, wx,   i, wz+1, STAIR_SLAB, 0, 3);
				RegisteredBlock.placeBlock(world, wx-1, i, wz+1, STAIR_SLAB, 8, 3);
				// Empty space
				RegisteredBlock.deleteBlock(world, wx+1, i,   wz);
				RegisteredBlock.deleteBlock(world, wx+1, i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1, i,   wz);
				RegisteredBlock.deleteBlock(world, wx-1, i, wz-1);
				RegisteredBlock.deleteBlock(world, wx,   i, wz-1);
				RegisteredBlock.deleteBlock(world, wx+1, i, wz-1);
				break;
			case 2:
				RegisteredBlock.placeBlock(world, wx-1, i, wz,   STAIR_SLAB, 0, 3);
				RegisteredBlock.placeBlock(world, wx-1, i, wz-1, STAIR_SLAB, 8, 3);
				// Empty space
				RegisteredBlock.deleteBlock(world, wx+1, i,   wz);
				RegisteredBlock.deleteBlock(world, wx+1, i, wz+1);
				RegisteredBlock.deleteBlock(world, wx,   i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1, i, wz+1);
				RegisteredBlock.deleteBlock(world, wx,   i, wz-1);
				RegisteredBlock.deleteBlock(world, wx+1, i, wz-1);
				break;
			case 3:
				RegisteredBlock.placeBlock(world, wx,   i, wz-1, STAIR_SLAB, 0, 3);
				RegisteredBlock.placeBlock(world, wx+1, i, wz-1, STAIR_SLAB, 8, 3);
				// Empty space
				RegisteredBlock.deleteBlock(world, wx+1, i,   wz);
				RegisteredBlock.deleteBlock(world, wx+1, i, wz+1);
				RegisteredBlock.deleteBlock(world, wx,   i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1, i, wz+1);
				RegisteredBlock.deleteBlock(world, wx-1, i,   wz);
				RegisteredBlock.deleteBlock(world, wx-1, i, wz-1);
				break;
			}
			side = (side + 1) % 4; 
		}		
	}

}
