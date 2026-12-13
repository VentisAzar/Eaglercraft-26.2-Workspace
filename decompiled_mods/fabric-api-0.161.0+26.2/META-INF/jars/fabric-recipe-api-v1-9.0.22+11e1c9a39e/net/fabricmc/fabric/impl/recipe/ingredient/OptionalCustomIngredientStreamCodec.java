package net.fabricmc.fabric.impl.recipe.ingredient;

import java.util.Optional;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;

public class OptionalCustomIngredientStreamCodec implements StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> {
   private final StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> fallback;

   public OptionalCustomIngredientStreamCodec(StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> fallback) {
      this.fallback = fallback;
   }

   public Optional<Ingredient> decode(RegistryFriendlyByteBuf buf) {
      int index = buf.readerIndex();
      if (buf.readVarInt() != -1) {
         buf.readerIndex(index);
         return (Optional<Ingredient>)this.fallback.decode(buf);
      } else {
         Identifier type = buf.readIdentifier();
         CustomIngredientSerializer<?> serializer = CustomIngredientSerializer.get(type);
         if (serializer == null) {
            throw new IllegalArgumentException("Cannot deserialize custom ingredient of unknown type " + type);
         } else {
            return Optional.of(((CustomIngredient)serializer.getStreamCodec().decode(buf)).toVanilla());
         }
      }
   }

   public void encode(RegistryFriendlyByteBuf buf, Optional<Ingredient> value) {
      if (value.isEmpty()) {
         this.fallback.encode(buf, value);
      } else {
         CustomIngredient customIngredient = value.get().getCustomIngredient();
         if (CustomIngredientStreamCodec.shouldEncodeFallback(customIngredient)) {
            this.fallback.encode(buf, value);
         } else {
            buf.writeVarInt(-1);
            buf.writeIdentifier(customIngredient.getSerializer().getIdentifier());
            StreamCodec<RegistryFriendlyByteBuf, CustomIngredient> streamCodec = (StreamCodec<RegistryFriendlyByteBuf, CustomIngredient>)customIngredient.getSerializer()
               .getStreamCodec();
            streamCodec.encode(buf, customIngredient);
         }
      }
   }
}
