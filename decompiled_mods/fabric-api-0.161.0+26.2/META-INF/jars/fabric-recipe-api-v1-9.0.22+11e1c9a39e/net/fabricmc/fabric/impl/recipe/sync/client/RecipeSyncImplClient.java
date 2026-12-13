package net.fabricmc.fabric.impl.recipe.sync.client;

import java.util.ArrayList;
import java.util.Comparator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.fabricmc.fabric.impl.recipe.sync.ClientboundRecipeSyncPayload;
import net.fabricmc.fabric.impl.recipe.sync.SynchronizedRecipesImpl;
import net.minecraft.world.item.crafting.RecipeHolder;

public class RecipeSyncImplClient implements ClientModInitializer {
   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(ClientboundRecipeSyncPayload.TYPE, RecipeSyncImplClient::onRecipeSyncPacket);
   }

   private static void onRecipeSyncPacket(ClientboundRecipeSyncPayload payload, Context context) {
      SynchronizedRecipes recipes;
      if (!payload.entries().isEmpty()) {
         ArrayList<RecipeHolder<?>> collectedRecipes = new ArrayList<>();

         for (ClientboundRecipeSyncPayload.Entry entry : payload.entries()) {
            collectedRecipes.addAll(entry.recipes());
         }

         collectedRecipes.sort(Comparator.comparing(entryx -> entryx.id().identifier()));
         recipes = SynchronizedRecipesImpl.of(collectedRecipes);
      } else {
         recipes = SynchronizedRecipesImpl.EMPTY;
      }

      ((SynchronizedClientRecipesSetter)context.player().connection.recipes()).fabric_setSynchronizedClientRecipes(recipes);
      ((ClientRecipeSynchronizedEvent)ClientRecipeSynchronizedEvent.EVENT.invoker()).onRecipesSynchronized(context.client(), recipes);
   }
}
