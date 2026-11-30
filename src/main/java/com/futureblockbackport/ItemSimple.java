package com.futureblockbackport;

import net.minecraft.item.Item;

import com.cricketcraft.chisel.api.ChiselTabs;

public class ItemSimple extends Item {

    public ItemSimple(String name, String texture) {
        setUnlocalizedName(name);
        setTextureName(FutureBlockBackport.MODID + ":" + texture);
        setCreativeTab(ChiselTabs.tabModdedChiselBlocks);
    }
}
