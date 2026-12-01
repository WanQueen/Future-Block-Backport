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
    private final IIcon[] legacyIcons = new IIcon[16];
    private final String[] legacyPaths = new String[16];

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

    BlockVariants legacy(int meta, String texture) {
        legacyPaths[meta] = dir + "/" + texture;
        return this;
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
        for (int i = 0; i < legacyPaths.length; i++) {
            if (legacyPaths[i] != null) {
                legacyIcons[i] = register.registerIcon(FutureBlockBackport.MODID + ":" + legacyPaths[i]);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        IIcon legacy = legacyIcon(meta);
        if (legacy != null) {
            return legacy;
        }
        IIcon top = topIcon(side, meta);
        return top == null ? super.getIcon(side, meta) : top;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        int meta = world.getBlockMetadata(x, y, z);
        IIcon legacy = legacyIcon(meta);
        if (legacy != null) {
            return legacy;
        }
        IIcon top = topIcon(side, meta);
        return top == null ? super.getIcon(world, x, y, z, side) : top;
    }

    @SideOnly(Side.CLIENT)
    private IIcon legacyIcon(int meta) {
        if (meta < 0 || meta >= legacyIcons.length) {
            return null;
        }
        return legacyIcons[meta];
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
