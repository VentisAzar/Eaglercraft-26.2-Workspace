package net.fabricmc.fabric.impl.recipe.ingredient.builtin;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Composite;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay;

public class CustomDataIngredient implements CustomIngredient {
   public static final CustomIngredientSerializer<CustomDataIngredient> SERIALIZER = new CustomDataIngredient.Serializer();
   private final Ingredient base;
   private final CompoundTag nbt;

   public CustomDataIngredient(Ingredient base, CompoundTag nbt) {
      if (nbt != null && !nbt.isEmpty()) {
         this.base = base;
         this.nbt = nbt;
      } else {
         throw new IllegalArgumentException("NBT cannot be null; use components ingredient for strict matching");
      }
   }

   @Override
   public boolean test(ItemStack stack) {
      if (!this.base.test(stack)) {
         return false;
      }

      CustomData nbt = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return nbt != null && nbt.matchedBy(this.nbt);
   }

   @Override
   public Stream<Holder<Item>> items() {
      return this.base.items();
   }

   @Override
   public SlotDisplay display() {
      return new Composite(this.base.items().map(this::createEntryDisplay).toList());
   }

   private SlotDisplay createEntryDisplay(Holder<Item> holder) {
      DataComponentPatch data = DataComponentPatch.builder().set(DataComponents.CUSTOM_DATA, CustomData.of(this.nbt)).build();
      return new ItemStackSlotDisplay(new ItemStackTemplate(holder, 1, data));
   }

   @Override
   public boolean requiresTesting() {
      return true;
   }

   @Override
   public CustomIngredientSerializer<?> getSerializer() {
      return SERIALIZER;
   }

   private Ingredient getBase() {
      return this.base;
   }

   private CompoundTag getNbt() {
      return this.nbt;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         CustomDataIngredient that = (CustomDataIngredient)o;
         return this.base.equals(that.base) && this.nbt.equals(that.nbt);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.base, this.nbt);
   }

   private static class Serializer implements CustomIngredientSerializer<CustomDataIngredient> {
      private static final Identifier ID = Identifier.fromNamespaceAndPath("fabric", "custom_data");
      private static final MapCodec<CustomDataIngredient> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Ingredient.CODEC.fieldOf("base").forGetter(CustomDataIngredient::getBase),
               TagParser.LENIENT_CODEC.fieldOf("nbt").forGetter(CustomDataIngredient::getNbt)
            )
            .apply(instance, CustomDataIngredient::new)
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, CustomDataIngredient> PACKET_CODEC = StreamCodec.composite(
         Ingredient.CONTENTS_STREAM_CODEC, CustomDataIngredient::getBase, ByteBufCodecs.COMPOUND_TAG, CustomDataIngredient::getNbt, CustomDataIngredient::new
      );

      @Override
      public Identifier getIdentifier() {
         return ID;
      }

      @Override
      public MapCodec<CustomDataIngredient> getCodec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, CustomDataIngredient> getStreamCodec() {
         return PACKET_CODEC;
      }
   }
}
