package com.futureblockbackport;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import team.chisel.item.ItemCarvable;

public class ItemBlockPillar extends ItemCarvable {

    private final Block block;

    public ItemBlockPillar(Block block) {
        super(block);
        this.block = block;
    }

    @Override
    public int getMetadata(int damage) {
        return BlockPillarVariants.AXIS_Y;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata)) {
            return false;
        }
        if (world.getBlock(x, y, z) == block) {
            world.setBlockMetadataWithNotify(x, y, z, axisForSide(side), 3);
        }
        return true;
    }

    private static int axisForSide(int side) {
        switch (side) {
            case 2:
            case 3:
                return BlockPillarVariants.AXIS_Z;
            case 4:
            case 5:
                return BlockPillarVariants.AXIS_X;
            default:
                return BlockPillarVariants.AXIS_Y;
        }
    }
}
