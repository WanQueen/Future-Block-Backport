package com.futureblockbackport;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import forestry.api.recipes.RecipeManagers;

public final class ForestryRecipes {

    private ForestryRecipes() {}

    public static void register() {
        try {
            RecipeManagers.carpenterManager.addRecipe(
                100,
                new FluidStack(FluidRegistry.WATER, 50),
                null,
                new ItemStack(ModBlocks.ashBrick),
                "AA",
                'A',
                Recipes.ASH);
        } catch (Throwable t) {
            FutureBlockBackport.LOG.error("Failed to register the carpenter recipe of the ash brick.", t);
        }
    }
}
