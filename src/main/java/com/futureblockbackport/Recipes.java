package com.futureblockbackport;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

public final class Recipes {

    static final String FORESTRY = "Forestry";
    static final String GREGTECH = "gregtech";
    static final String ASH = "dustAsh";
    static final String SAWDUST = "dustWood";

    private Recipes() {}

    public static void register() {
        ItemStack wax = forestryItem("beeswax");
        ItemStack refractoryWax = forestryItem("refractoryWax");
        ItemStack honeyDrop = forestryItem("honeyDrop");
        ItemStack honeydew = forestryItem("honeydew");

        stoneRing(ModBlocks.waxstone, wax);
        stoneRing(ModBlocks.refractoryWaxstone, refractoryWax);
        stoneRing(ModBlocks.honeystone, honeyDrop);
        stoneRing(ModBlocks.honeystone, honeydew);

        if (Loader.isModLoaded(GREGTECH)) {
            return;
        }

        shaped(new ItemStack(ModBlocks.ashBlock), "AA", "AA", 'A', ASH);
        shaped(new ItemStack(ModBlocks.ashBricks), "BB", "BB", 'B', ModBlocks.ashBrick);
        shaped(new ItemStack(ModBlocks.waxBricks), "BB", "BB", 'B', ModBlocks.waxBrick);
        shaped(new ItemStack(ModBlocks.refractoryWaxBricks), "BB", "BB", 'B', ModBlocks.refractoryWaxBrick);

        waxBrick(wax, ASH);
        waxBrick(wax, SAWDUST);
        waxBrick(refractoryWax, ASH);
        waxBrick(refractoryWax, SAWDUST);
    }

    private static void stoneRing(Block block, ItemStack center) {
        if (center == null) {
            return;
        }
        shaped(new ItemStack(block, 8), "SSS", "SWS", "SSS", 'S', Blocks.stone, 'W', center);
    }

    private static void waxBrick(ItemStack wax, String filler) {
        if (wax == null) {
            return;
        }
        shaped(new ItemStack(ModBlocks.waxBrick), "AW", "WA", 'A', filler, 'W', wax);
    }

    private static void shaped(ItemStack output, Object... recipe) {
        GameRegistry.addRecipe(new ShapedOreRecipe(output, recipe));
    }

    static ItemStack ore(String name, int count) {
        List<ItemStack> ores = OreDictionary.getOres(name);
        if (ores.isEmpty()) {
            return null;
        }
        ItemStack stack = ores.get(0)
            .copy();
        stack.stackSize = count;
        return stack;
    }

    static ItemStack forestryItem(String name) {
        if (!Loader.isModLoaded(FORESTRY)) {
            return null;
        }
        Item item = GameRegistry.findItem(FORESTRY, name);
        return item == null ? null : new ItemStack(item);
    }

    static ItemStack waxPair(ItemStack wax) {
        if (wax == null) {
            return null;
        }
        ItemStack stack = wax.copy();
        stack.stackSize = 2;
        return stack;
    }
}
