package net.fabricmc.fabric.mixin.command.client;

import com.mojang.brigadier.ParseResults;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientPacketListener.class)
public interface ClientPacketListenerAccessor {
   @Invoker
   static boolean invokeIsValidCommand(ParseResults<?> parseResults) {
      throw new AssertionError();
   }
}
