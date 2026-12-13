package net.fabricmc.fabric.impl.recipe.sync;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.SkipPacketDecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;

public record ClientboundRecipeSyncPayload(List<ClientboundRecipeSyncPayload.Entry> entries) implements CustomPacketPayload {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeSyncPayload> CODEC = ClientboundRecipeSyncPayload.Entry.CODEC
      .apply(ByteBufCodecs.list())
      .map(ClientboundRecipeSyncPayload::new, ClientboundRecipeSyncPayload::entries);
   public static final Type<ClientboundRecipeSyncPayload> TYPE = new Type(Identifier.fromNamespaceAndPath("fabric", "recipe_sync"));

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public record Entry(RecipeSerializer<?> serializer, List<RecipeHolder<?>> recipes) {
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipeSyncPayload.Entry> CODEC = StreamCodec.ofMember(
         ClientboundRecipeSyncPayload.Entry::write, ClientboundRecipeSyncPayload.Entry::read
      );

      private static ClientboundRecipeSyncPayload.Entry read(RegistryFriendlyByteBuf buf) {
         Identifier recipeSerializerId = buf.readIdentifier();
         RecipeSerializer<?> recipeSerializer = (RecipeSerializer<?>)BuiltInRegistries.RECIPE_SERIALIZER.getValue(recipeSerializerId);
         if (recipeSerializer != null && RecipeSyncImpl.isSynced(recipeSerializer)) {
            int count = buf.readVarInt();
            ArrayList<RecipeHolder<?>> list = new ArrayList<>();

            for (int i = 0; i < count; i++) {
               ResourceKey<Recipe<?>> id = buf.readResourceKey(Registries.RECIPE);
               Recipe<?> recipe = (Recipe<?>)recipeSerializer.streamCodec().decode(buf);
               list.add(new RecipeHolder(id, recipe));
            }

            return new ClientboundRecipeSyncPayload.Entry(recipeSerializer, list);
         } else {
            throw new SkipPacketDecoderException("Tried syncing unsupported packet serializer '" + recipeSerializerId + "'!");
         }
      }

      private void write(RegistryFriendlyByteBuf buf) {
         buf.writeIdentifier(BuiltInRegistries.RECIPE_SERIALIZER.getKey(this.serializer));
         buf.writeVarInt(this.recipes.size());
         StreamCodec<RegistryFriendlyByteBuf, Recipe<?>> serializer = this.serializer.streamCodec();

         for (RecipeHolder<?> recipe : this.recipes) {
            buf.writeResourceKey(recipe.id());
            serializer.encode(buf, recipe.value());
         }
      }
   }
}
