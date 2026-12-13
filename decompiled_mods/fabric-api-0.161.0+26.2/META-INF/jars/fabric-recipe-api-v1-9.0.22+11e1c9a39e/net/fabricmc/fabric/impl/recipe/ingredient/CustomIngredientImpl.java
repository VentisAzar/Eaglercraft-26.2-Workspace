package net.fabricmc.fabric.impl.recipe.ingredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jspecify.annotations.Nullable;

public class CustomIngredientImpl extends Ingredient {
   public static final String TYPE_KEY = "fabric:type";
   static final Map<Identifier, CustomIngredientSerializer<?>> REGISTERED_SERIALIZERS = new ConcurrentHashMap<>();
   public static final Codec<CustomIngredientSerializer<?>> CODEC = Identifier.CODEC
      .flatXmap(
         identifier -> Optional.ofNullable(REGISTERED_SERIALIZERS.get(identifier))
            .<DataResult>map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> "Unknown custom ingredient serializer: " + identifier)),
         serializer -> DataResult.success(serializer.getIdentifier())
      );
   private final CustomIngredient customIngredient;
   private @Nullable List<Holder<Item>> customMatchingItems;

   public static void registerSerializer(CustomIngredientSerializer<?> serializer) {
      Objects.requireNonNull(serializer.getIdentifier(), "CustomIngredientSerializer identifier may not be null.");
      if (REGISTERED_SERIALIZERS.putIfAbsent(serializer.getIdentifier(), serializer) != null) {
         throw new IllegalArgumentException("CustomIngredientSerializer with identifier " + serializer.getIdentifier() + " already registered.");
      }
   }

   public static @Nullable CustomIngredientSerializer<?> getSerializer(Identifier identifier) {
      Objects.requireNonNull(identifier, "Identifier may not be null.");
      return REGISTERED_SERIALIZERS.get(identifier);
   }

   public CustomIngredientImpl(CustomIngredient customIngredient) {
      super(HolderSet.direct(new Holder[]{Items.STONE.builtInRegistryHolder()}));
      this.customIngredient = customIngredient;
   }

   public List<Holder<Item>> getCustomMatchingItems() {
      if (this.customMatchingItems == null) {
         this.customMatchingItems = this.customIngredient.items().toList();
      }

      return this.customMatchingItems;
   }

   public CustomIngredient getCustomIngredient() {
      return this.customIngredient;
   }

   public boolean requiresTesting() {
      return this.customIngredient.requiresTesting();
   }

   public Stream<Holder<Item>> items() {
      return this.getCustomMatchingItems().stream();
   }

   public boolean isEmpty() {
      return this.getCustomMatchingItems().isEmpty();
   }

   public boolean test(ItemStack stack) {
      return this.customIngredient.test(stack);
   }

   public boolean acceptsItem(Holder<Item> holder) {
      return this.getCustomMatchingItems().contains(holder);
   }

   public SlotDisplay display() {
      return this.customIngredient.display();
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof CustomIngredientImpl that ? this.customIngredient.equals(that.customIngredient) : false;
      }
   }

   public int hashCode() {
      return this.customIngredient.hashCode();
   }
}
