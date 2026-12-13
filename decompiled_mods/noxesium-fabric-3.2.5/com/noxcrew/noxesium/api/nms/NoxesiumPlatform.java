package com.noxcrew.noxesium.api.nms;

import com.google.common.base.Preconditions;
import net.kyori.adventure.text.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public abstract class NoxesiumPlatform {
   protected static NoxesiumPlatform instance;

   public static NoxesiumPlatform getInstance() {
      Preconditions.checkNotNull(instance, "Cannot get platform instance before it is defined");
      return instance;
   }

   public static void setInstance(NoxesiumPlatform instance) {
      Preconditions.checkState(NoxesiumPlatform.instance == null, "Cannot set the platform instance twice!");
      NoxesiumPlatform.instance = instance;
   }

   public abstract StreamCodec<RegistryFriendlyByteBuf, Component> getComponentStreamCodec();

   public abstract StreamCodec<RegistryFriendlyByteBuf, ItemStack> getItemStackStreamCodec();
}
