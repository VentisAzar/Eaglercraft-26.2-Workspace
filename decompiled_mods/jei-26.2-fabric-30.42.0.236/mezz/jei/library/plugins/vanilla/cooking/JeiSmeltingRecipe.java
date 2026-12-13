package mezz.jei.library.plugins.vanilla.cooking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import mezz.jei.library.recipes.RecipeSerializers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.AbstractCookingRecipe.CookingBookInfo;
import net.minecraft.world.item.crafting.Recipe.CommonInfo;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.AnyFuel;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay;

public class JeiSmeltingRecipe extends SmeltingRecipe {
   public static final MapCodec<JeiSmeltingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
            SlotDisplay.CODEC.optionalFieldOf("fuel", AnyFuel.INSTANCE).forGetter(JeiSmeltingRecipe::fuel),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(rec$ -> rec$.result()),
            Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(AbstractCookingRecipe::experience),
            Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(AbstractCookingRecipe::cookingTime)
         )
         .apply(instance, JeiSmeltingRecipe::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, JeiSmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC,
      SingleItemRecipe::input,
      SlotDisplay.STREAM_CODEC,
      JeiSmeltingRecipe::fuel,
      ItemStackTemplate.STREAM_CODEC,
      rec$ -> rec$.result(),
      ByteBufCodecs.FLOAT,
      AbstractCookingRecipe::experience,
      ByteBufCodecs.VAR_INT,
      AbstractCookingRecipe::cookingTime,
      JeiSmeltingRecipe::new
   );
   public static final RecipeSerializer<JeiSmeltingRecipe> SERIALIZER = new RecipeSerializer(MAP_CODEC, STREAM_CODEC);
   private final SlotDisplay fuel;

   public JeiSmeltingRecipe(Ingredient input, SlotDisplay fuel, ItemStackTemplate result, float experience, int cookingTime) {
      super(new CommonInfo(false), new CookingBookInfo(CookingBookCategory.MISC, ""), input, result, experience, cookingTime);
      this.fuel = fuel;
   }

   public SlotDisplay fuel() {
      return this.fuel;
   }

   public List<RecipeDisplay> display() {
      return List.of(
         new FurnaceRecipeDisplay(
            this.input().display(),
            this.fuel,
            new ItemStackSlotDisplay(this.result()),
            new ItemSlotDisplay(Items.FURNACE),
            this.cookingTime(),
            this.experience()
         )
      );
   }

   public RecipeSerializer<SmeltingRecipe> getSerializer() {
      return RecipeSerializers.getJeiSmeltingRecipeSerializer();
   }
}
