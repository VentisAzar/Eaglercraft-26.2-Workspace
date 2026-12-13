package net.fabricmc.fabric.impl.recipe.sync;

import java.util.Set;
import net.minecraft.world.item.crafting.RecipeSerializer;

public interface SyncedSerializerAwareConnection {
   void fabric_setSyncedRecipeSerializers(Set<RecipeSerializer<?>> var1);

   Set<RecipeSerializer<?>> fabric_getSyncedRecipeSerializers();
}
