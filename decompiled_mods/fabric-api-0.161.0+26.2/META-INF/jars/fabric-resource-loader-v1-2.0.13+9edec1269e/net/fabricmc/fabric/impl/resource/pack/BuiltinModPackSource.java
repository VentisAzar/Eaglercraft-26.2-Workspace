package net.fabricmc.fabric.impl.resource.pack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackSource;

public record BuiltinModPackSource(String modId) implements PackSource {
   public boolean shouldAddAutomatically() {
      return true;
   }

   public Component decorate(Component packName) {
      return Component.translatable("pack.nameAndSource", new Object[]{packName, Component.translatable("pack.source.builtinMod", new Object[]{this.modId})})
         .withStyle(ChatFormatting.GRAY);
   }
}
