package com.noxcrew.noxesium.core.fabric.mixin.feature.item;

import com.noxcrew.noxesium.core.feature.item.HoverSound;
import com.noxcrew.noxesium.core.feature.item.HoverSound.Sound;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class HoverSoundMixin {
   @Shadow
   @Nullable
   protected Slot hoveredSlot;
   @Unique
   private static final Random noxesium$random = new Random();

   @Inject(method = "onStopHovering", at = @At("HEAD"))
   private void noxesium$onStopHovering(Slot oldSlot, CallbackInfo ci) {
      if (Minecraft.getInstance().gui.screen() != null) {
         ItemStack previousStack = oldSlot.getItem();
         ItemStack currentStack = this.hoveredSlot != null ? this.hoveredSlot.getItem() : ItemStack.EMPTY;
         if (!ItemStack.matches(previousStack, currentStack)) {
            this.noxesium$tryPlaySound(previousStack, HoverSound::hoverOff);
            this.noxesium$tryPlaySound(currentStack, HoverSound::hoverOn);
         }
      }
   }

   @Unique
   private void noxesium$tryPlaySound(ItemStack stack, Function<HoverSound, Optional<Sound>> sound) {
      if (!stack.isEmpty()) {
         HoverSound data = (HoverSound)stack.noxesium$getComponent(CommonItemComponentTypes.HOVER_SOUND);
         if (data != null) {
            if (this.noxesium$shouldPlaySound(data)) {
               Optional<Sound> optional = sound.apply(data);
               if (!optional.isEmpty()) {
                  this.noxesium$playSound(optional.get());
               }
            }
         }
      }
   }

   @Unique
   private void noxesium$playSound(Sound sound) {
      Optional<Reference<SoundEvent>> soundEvent = BuiltInRegistries.SOUND_EVENT.get(Identifier.parse(sound.sound().asString()));
      if (!soundEvent.isEmpty()) {
         float pitch = sound.pitchMax() <= sound.pitchMin()
            ? Math.max(sound.pitchMin(), sound.pitchMax())
            : noxesium$random.nextFloat(sound.pitchMin(), sound.pitchMax());
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)soundEvent.orElseThrow().value(), pitch, sound.volume()));
      }
   }

   @Unique
   private boolean noxesium$shouldPlaySound(HoverSound tag) {
      if (!tag.onlyPlayInNonPlayerInventories()) {
         return true;
      }

      AbstractContainerScreen currentScreen = (AbstractContainerScreen)this;
      return !(currentScreen instanceof InventoryScreen) && !(currentScreen instanceof CreativeModeInventoryScreen);
   }
}
