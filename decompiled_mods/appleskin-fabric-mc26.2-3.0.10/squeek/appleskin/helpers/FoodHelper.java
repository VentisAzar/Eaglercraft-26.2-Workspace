package squeek.appleskin.helpers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import org.jetbrains.annotations.Nullable;
import squeek.appleskin.api.event.FoodValuesEvent;
import squeek.appleskin.api.handler.EventHandler;
import squeek.appleskin.network.ClientSyncHandler;

public class FoodHelper {
   public static FoodProperties EMPTY_FOOD_COMPONENT = new Builder().build();
   public static Consumable DEFAULT_CONSUMABLE_COMPONENT = Consumables.DEFAULT_FOOD;
   public static float REGEN_EXHAUSTION_INCREMENT = 6.0F;
   public static float MAX_EXHAUSTION = 4.0F;

   public static boolean isFood(ItemStack itemStack) {
      return itemStack.has(DataComponents.FOOD) && itemStack.has(DataComponents.CONSUMABLE);
   }

   public static boolean canConsume(Player player, FoodProperties foodComponent) {
      return player.canEat(foodComponent.canAlwaysEat());
   }

   public static ConsumableFood getDefaultFoodValues(ItemStack itemStack) {
      return new ConsumableFood(
         (FoodProperties)itemStack.getOrDefault(DataComponents.FOOD, EMPTY_FOOD_COMPONENT),
         (Consumable)itemStack.getOrDefault(DataComponents.CONSUMABLE, DEFAULT_CONSUMABLE_COMPONENT)
      );
   }

   @Nullable
   public static FoodHelper.QueriedFoodResult query(ItemStack itemStack, Player player) {
      if (!isFood(itemStack)) {
         return null;
      }

      ConsumableFood defaultFood = getDefaultFoodValues(itemStack);
      FoodValuesEvent foodValuesEvent = new FoodValuesEvent(player, itemStack, defaultFood.food(), defaultFood.food());
      ((EventHandler)FoodValuesEvent.EVENT.invoker()).interact(foodValuesEvent);
      return new FoodHelper.QueriedFoodResult(foodValuesEvent.defaultFoodComponent, foodValuesEvent.modifiedFoodComponent, defaultFood.consumable(), itemStack);
   }

   public static boolean isRotten(Consumable consumableComponent) {
      for (ConsumeEffect effect : consumableComponent.onConsumeEffects()) {
         if (effect instanceof ApplyStatusEffectsConsumeEffect) {
            for (MobEffectInstance statusEffect : ((ApplyStatusEffectsConsumeEffect)effect).effects()) {
               if (((MobEffect)statusEffect.getEffect().value()).getCategory() == MobEffectCategory.HARMFUL) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static float getEstimatedHealthIncrement(Player player, ConsumableFood consumableFood) {
      if (!player.isHurt()) {
         return 0.0F;
      }

      FoodData stats = player.getFoodData();
      int foodLevel = Math.min(stats.getFoodLevel() + consumableFood.food().nutrition(), 20);
      float healthIncrement = 0.0F;
      if (foodLevel >= 18.0F && ClientSyncHandler.naturalRegeneration) {
         float saturationLevel = Math.min(stats.getSaturationLevel() + consumableFood.food().saturation(), foodLevel);
         float exhaustionLevel = ExhaustionHelper.getExhaustion(player);
         healthIncrement = getEstimatedHealthIncrement(foodLevel, saturationLevel, exhaustionLevel);
      }

      for (ConsumeEffect effect : consumableFood.consumable().onConsumeEffects()) {
         if (effect instanceof ApplyStatusEffectsConsumeEffect) {
            for (MobEffectInstance statusEffect : ((ApplyStatusEffectsConsumeEffect)effect).effects()) {
               if (statusEffect.getEffect() == MobEffects.REGENERATION) {
                  int amplifier = statusEffect.getAmplifier();
                  int duration = statusEffect.getDuration();
                  healthIncrement += (float)Math.floor(duration / Math.max(50 >> amplifier, 1));
                  break;
               }
            }
         }
      }

      return healthIncrement;
   }

   public static float getEstimatedHealthIncrement(int foodLevel, float saturationLevel, float exhaustionLevel) {
      float health = 0.0F;
      if (Float.isFinite(exhaustionLevel) && Float.isFinite(saturationLevel)) {
         while (foodLevel >= 18) {
            while (exhaustionLevel > MAX_EXHAUSTION) {
               exhaustionLevel -= MAX_EXHAUSTION;
               if (saturationLevel > 0.0F) {
                  saturationLevel = Math.max(saturationLevel - 1.0F, 0.0F);
               } else {
                  foodLevel--;
               }
            }

            if (foodLevel >= 20 && Float.compare(saturationLevel, Float.MIN_NORMAL) > 0) {
               float limitedSaturationLevel = Math.min(saturationLevel, REGEN_EXHAUSTION_INCREMENT);
               float exhaustionUntilAboveMax = Math.nextUp(MAX_EXHAUSTION) - exhaustionLevel;
               int numIterationsUntilAboveMax = Math.max(1, (int)Math.ceil(exhaustionUntilAboveMax / limitedSaturationLevel));
               health += limitedSaturationLevel / REGEN_EXHAUSTION_INCREMENT * numIterationsUntilAboveMax;
               exhaustionLevel += limitedSaturationLevel * numIterationsUntilAboveMax;
            } else if (foodLevel >= 18) {
               health++;
               exhaustionLevel += REGEN_EXHAUSTION_INCREMENT;
            }
         }

         return health;
      } else {
         return 0.0F;
      }
   }

   public static class QueriedFoodResult {
      public FoodProperties defaultFoodComponent;
      public FoodProperties modifiedFoodComponent;
      public Consumable consumableComponent;
      public final ItemStack itemStack;

      public QueriedFoodResult(FoodProperties defaultFoodComponent, FoodProperties modifiedFoodComponent, Consumable consumableComponent, ItemStack itemStack) {
         this.defaultFoodComponent = defaultFoodComponent;
         this.modifiedFoodComponent = modifiedFoodComponent;
         this.consumableComponent = consumableComponent;
         this.itemStack = itemStack;
      }
   }
}
