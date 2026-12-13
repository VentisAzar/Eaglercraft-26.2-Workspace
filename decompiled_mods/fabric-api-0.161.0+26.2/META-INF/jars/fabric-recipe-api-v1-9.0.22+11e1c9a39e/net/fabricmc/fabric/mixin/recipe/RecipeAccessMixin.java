package net.fabricmc.fabric.mixin.recipe;

import net.fabricmc.fabric.api.recipe.v1.FabricRecipeAccess;
import net.minecraft.world.item.crafting.RecipeAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RecipeAccess.class)
public interface RecipeAccessMixin extends FabricRecipeAccess {
}
