package com.futureblockbackport;

import net.minecraft.block.Block;

import team.chisel.item.ItemCarvable;

public class ItemBlockPillar extends ItemCarvable {

    public ItemBlockPillar(Block block) {
        super(block);
    }

    @Override
    public int getMetadata(int damage) {
        return BlockPillarVariants.AXIS_Y;
    }
}
