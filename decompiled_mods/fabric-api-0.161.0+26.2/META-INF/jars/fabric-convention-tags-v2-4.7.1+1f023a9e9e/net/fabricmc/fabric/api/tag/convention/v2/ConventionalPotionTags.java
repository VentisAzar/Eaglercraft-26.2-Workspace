package net.fabricmc.fabric.api.tag.convention.v2;

import net.fabricmc.fabric.impl.tag.convention.v2.TagRegistration;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.alchemy.Potion;

public final class ConventionalPotionTags {
   public static final TagKey<Potion> HIDDEN_FROM_RECIPE_VIEWERS = register("hidden_from_recipe_viewers");

   private ConventionalPotionTags() {
   }

   private static TagKey<Potion> register(String tagId) {
      return TagRegistration.POTION_TAG.registerC(tagId);
   }
}
