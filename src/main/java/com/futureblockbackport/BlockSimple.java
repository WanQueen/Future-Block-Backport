package com.futureblockbackport;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.cricketcraft.chisel.api.ChiselTabs;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSimple extends Block {

    private final String dir;
    private final String texture;
    private IIcon icon;

    public BlockSimple(String dir, String texture, Material material, float hardness, float resistance, int harvestLevel,
        Block.SoundType sound) {
        super(material);
        this.dir = dir;
        this.texture = texture;

        setHardness(hardness);
        setResistance(resistance);
        setStepSound(sound);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(ChiselTabs.tabModdedChiselBlocks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon(FutureBlockBackport.MODID + ":" + dir + "/" + texture);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
