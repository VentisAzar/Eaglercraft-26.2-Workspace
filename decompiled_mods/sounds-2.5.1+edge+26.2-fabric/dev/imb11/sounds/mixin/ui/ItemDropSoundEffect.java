package dev.imb11.sounds.mixin.ui;

import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundHelper;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import dev.imb11.sounds.util.MixinStatics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(LocalPlayer.class)
public abstract class ItemDropSoundEffect extends PlayerEntityMixin {
   @Shadow
   @Final
   protected Minecraft minecraft;
   @Unique
   private static long sounds$dropSoundCooldownTime = 0L;

   @Shadow
   public abstract void playSound(@NotNull SoundEvent var1, float var2, float var3);

   protected ItemDropSoundEffect(EntityType<? extends LivingEntity> entityType, Level world) {
      super(entityType, world);
   }

   @Unique
   private void sounds$playSound(ItemStack stack) {
      if (MixinStatics.hasOpenedInventorioScreen) {
         sounds$dropSoundCooldownTime = System.currentTimeMillis() + (long)SoundsConfig.get(UISoundsConfig.class).itemSoundCooldown;
         MixinStatics.hasOpenedInventorioScreen = false;
      } else if (sounds$dropSoundCooldownTime <= System.currentTimeMillis()) {
         sounds$dropSoundCooldownTime = System.currentTimeMillis() + (long)SoundsConfig.get(UISoundsConfig.class).itemSoundCooldown;
         if (MixinStatics.previousAction == ContainerInput.QUICK_MOVE) {
            MixinStatics.previousAction = null;
         } else {
            SoundsConfig.get(UISoundsConfig.class)
               .itemDropSoundEffect
               .playDynamicSound(stack, ItemStackSoundContext.of(DynamicSoundHelper.BlockSoundType.FALL));
         }
      }
   }

   @Inject(method = "drop", at = @At("HEAD"))
   private void $drop_selected_item_sound_effect(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
      ItemStack stack = this.getMainHandItem();
      this.sounds$playSound(stack);
   }

   @Override
   protected void $drop_item_sound_effect(ItemStack stack, boolean throwRandomly, CallbackInfoReturnable<ItemEntity> cir) {
      if (this.level().isClientSide()) {
         this.sounds$playSound(stack);
      }
   }
}
