package com.futureblockbackport;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.cricketcraft.chisel.api.ChiselTabs;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import team.chisel.block.BlockCarvable;
import team.chisel.ctmlib.ISubmapManager;

public class BlockVariants extends BlockCarvable {

    private final String dir;
    private final Variant[] variants;
    private final IIcon[] topIcons = new IIcon[16];

    public BlockVariants(String blockName, String dir, Variant[] variants, Material material, float hardness,
        float resistance, String tool, int harvestLevel, Block.SoundType sound) {
        super(material);
        this.dir = dir;
        this.variants = variants;

        setBlockName(blockName);
        setHardness(hardness);
        setResistance(resistance);
        setStepSound(sound);
        setHarvestLevel(tool, harvestLevel);
        setCreativeTab(ChiselTabs.tabModdedChiselBlocks);

        for (Variant variant : variants) {
            carverHelper.addVariation(
                variant.desc(dir),
                variant.meta,
                variant.path(dir),
                (Block) null,
                0,
                FutureBlockBackport.MODID,
                (ISubmapManager) null,
                variant.meta + 1);
        }
    }

    int size() {
        return variants.length;
    }

    int[] metas() {
        int[] metas = new int[variants.length];
        for (int i = 0; i < variants.length; i++) {
            metas[i] = variants[i].meta;
        }
        return metas;
    }

    String dir() {
        return dir;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        carverHelper.registerBlockIcons(FutureBlockBackport.MODID, this, register);
        for (Variant variant : variants) {
            String path = variant.topPath(dir);
            if (path != null) {
                topIcons[variant.meta] = register.registerIcon(FutureBlockBackport.MODID + ":" + path);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        IIcon top = topIcon(side, meta);
        return top == null ? super.getIcon(side, meta) : top;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        IIcon top = topIcon(side, world.getBlockMetadata(x, y, z));
        return top == null ? super.getIcon(world, x, y, z, side) : top;
    }

    @SideOnly(Side.CLIENT)
    private IIcon topIcon(int side, int meta) {
        if (side != 0 && side != 1) {
            return null;
        }
        if (meta < 0 || meta >= topIcons.length) {
            return null;
        }
        return topIcons[meta];
    }
}
