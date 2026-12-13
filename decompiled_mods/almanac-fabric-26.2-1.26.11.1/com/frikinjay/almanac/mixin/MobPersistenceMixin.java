package com.frikinjay.almanac.mixin;

import com.frikinjay.almanac.util.PickedSlotsHolder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobPersistenceMixin implements PickedSlotsHolder {
   @Unique
   private static final String almanac$NBT_KEY = "almanac_picked_slots";
   @Unique
   private int almanac$pickedSlots;

   @Override
   public int almanac$getPickedSlots() {
      return this.almanac$pickedSlots;
   }

   @Override
   public void almanac$setPickedSlots(int slots) {
      this.almanac$pickedSlots = slots;
   }

   @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
   private void almanac$savePickedSlots(ValueOutput output, CallbackInfo ci) {
      if (this.almanac$pickedSlots != 0) {
         output.putInt("almanac_picked_slots", this.almanac$pickedSlots);
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
   private void almanac$loadPickedSlots(ValueInput input, CallbackInfo ci) {
      int slots = input.getIntOr("almanac_picked_slots", 0);
      this.almanac$pickedSlots = slots < 0 ? slots & 0xFF : slots;
   }
}
