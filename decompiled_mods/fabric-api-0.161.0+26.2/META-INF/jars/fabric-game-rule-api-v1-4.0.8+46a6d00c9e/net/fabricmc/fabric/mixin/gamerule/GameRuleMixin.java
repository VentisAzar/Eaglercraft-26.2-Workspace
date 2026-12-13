package net.fabricmc.fabric.mixin.gamerule;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.impl.gamerule.RuleTypeExtensions;
import net.fabricmc.fabric.impl.gamerule.rpc.FabricGameRuleType;
import net.minecraft.world.level.gamerules.GameRule;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GameRule.class)
public abstract class GameRuleMixin<T> implements RuleTypeExtensions {
   @Unique
   private @Nullable FabricGameRuleType fabricGameRuleType;
   @Unique
   private final List<T> enumSupportedValues = new ArrayList<>();

   @Shadow
   public abstract Class<T> valueClass();

   @Override
   public @Nullable FabricGameRuleType fabric_getType() {
      return this.fabricGameRuleType;
   }

   @Override
   public void fabric_setType(FabricGameRuleType type) {
      this.fabricGameRuleType = type;
   }

   @Override
   public <E extends Enum<E>> E fabric_enumCycle(E currentValue) {
      if (this.fabric_getType() != FabricGameRuleType.ENUM) {
         return RuleTypeExtensions.super.fabric_enumCycle(currentValue);
      } else {
         int index = this.enumSupportedValues.indexOf(currentValue);
         if (index < 0) {
            throw new IllegalArgumentException(String.format("Invalid value: %s", currentValue));
         } else {
            return (E)((Enum)this.enumSupportedValues.get((index + 1) % this.enumSupportedValues.size()));
         }
      }
   }

   @Override
   public <E extends Enum<E>> Iterable<E> fabric_getSupportedEnumValues() {
      return this.fabric_getType() != FabricGameRuleType.ENUM ? RuleTypeExtensions.super.fabric_getSupportedEnumValues() : this.enumSupportedValues;
   }

   @Override
   public <E extends Enum<E>> void fabric_setSupportedEnumValues(E[] supportedValues) {
      if (this.fabric_getType() != FabricGameRuleType.ENUM) {
         RuleTypeExtensions.super.fabric_setSupportedEnumValues(supportedValues);
      } else {
         this.enumSupportedValues.clear();
         Collections.addAll(this.enumSupportedValues, (T[])supportedValues);
      }
   }

   @WrapMethod(method = "deserialize")
   private <E extends Enum<E>> DataResult<T> deserializeEnum(String value, Operation<DataResult<T>> original) {
      if (this.fabric_getType() != FabricGameRuleType.ENUM) {
         return (DataResult<T>)original.call(new Object[]{value});
      }

      try {
         Class<E> classType = this.valueClass();
         E deserialized = Enum.valueOf(classType, value);
         return !this.enumSupportedValues.contains(deserialized)
            ? DataResult.error(() -> "Failed to parse rule of value " + value + " for rule of type " + classType + " because the value is unsupported.")
            : DataResult.success(deserialized);
      } catch (IllegalArgumentException e) {
         return DataResult.error(() -> "Failed to parse rule of value " + value + " for rule of type " + this.valueClass());
      }
   }
}
