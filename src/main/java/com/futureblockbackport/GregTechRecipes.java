package com.futureblockbackport;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipeBuilder;

public final class GregTechRecipes {

    private static final int WATER = 50;

    private GregTechRecipes() {}

    public static void register() {
        ItemStack wax = Recipes.forestryItem("beeswax");
        ItemStack refractoryWax = Recipes.forestryItem("refractoryWax");

        compressor(Recipes.ore(Recipes.ASH, 4), new ItemStack(ModBlocks.ashBlock));
        compressor(new ItemStack(ModBlocks.ashBrick, 4), new ItemStack(ModBlocks.ashBricks));
        compressor(new ItemStack(ModBlocks.waxBrick, 4), new ItemStack(ModBlocks.waxBricks));
        compressor(new ItemStack(ModBlocks.refractoryWaxBrick, 4), new ItemStack(ModBlocks.refractoryWaxBricks));

        mixerWithWater(new ItemStack(ModBlocks.ashBrick), Recipes.ore(Recipes.ASH, 2));

        mixer(new ItemStack(ModBlocks.waxBrick, 4), Recipes.ore(Recipes.ASH, 2), Recipes.waxPair(wax));
        mixer(new ItemStack(ModBlocks.waxBrick, 4), Recipes.ore(Recipes.SAWDUST, 2), Recipes.waxPair(wax));
        mixer(
            new ItemStack(ModBlocks.refractoryWaxBrick, 4),
            Recipes.ore(Recipes.ASH, 2),
            Recipes.waxPair(refractoryWax));
        mixer(
            new ItemStack(ModBlocks.refractoryWaxBrick, 4),
            Recipes.ore(Recipes.SAWDUST, 2),
            Recipes.waxPair(refractoryWax));
    }

    private static void compressor(ItemStack input, ItemStack output) {
        if (input == null) {
            return;
        }
        GTValues.RA.stdBuilder()
            .itemInputs(input)
            .itemOutputs(output)
            .duration(100)
            .eut(2)
            .addTo(RecipeMaps.compressorRecipes);
    }

    private static void mixer(ItemStack output, ItemStack... inputs) {
        buildMixer(output, null, inputs);
    }

    private static void mixerWithWater(ItemStack output, ItemStack... inputs) {
        buildMixer(output, water(), inputs);
    }

    private static void buildMixer(ItemStack output, FluidStack fluid, ItemStack... inputs) {
        for (ItemStack input : inputs) {
            if (input == null) {
                return;
            }
        }
        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .itemInputs((Object[]) inputs)
            .itemOutputs(output)
            .duration(100)
            .eut(7);
        if (fluid != null) {
            builder.fluidInputs(fluid);
        }
        builder.addTo(RecipeMaps.mixerRecipes);
    }

    private static FluidStack water() {
        return new FluidStack(FluidRegistry.WATER, WATER);
    }
}
