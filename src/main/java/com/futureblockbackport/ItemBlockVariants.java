package com.futureblockbackport;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import team.chisel.item.ItemCarvable;

public class ItemBlockVariants extends ItemCarvable {

    private final Block block;

    public ItemBlockVariants(Block block) {
        super(block);
        this.block = block;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + "." + stack.getItemDamage();
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        if (block == ModBlocks.venusSurface && metadata == Migration.LEGACY_META) {
            if (!world.setBlock(x, y, z, ModBlocks.venusSand, 0, 3)) {
                return false;
            }
            ModBlocks.venusSand.onBlockPlacedBy(world, x, y, z, player, stack);
            return true;
        }
        return super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
    }
}
