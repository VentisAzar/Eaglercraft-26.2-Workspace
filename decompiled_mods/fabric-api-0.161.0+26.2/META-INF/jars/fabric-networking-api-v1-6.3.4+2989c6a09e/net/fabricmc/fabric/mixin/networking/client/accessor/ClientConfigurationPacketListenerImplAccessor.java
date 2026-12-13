package net.fabricmc.fabric.mixin.networking.client.accessor;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientConfigurationPacketListenerImpl.class)
public interface ClientConfigurationPacketListenerImplAccessor {
   @Accessor
   GameProfile getLocalGameProfile();
}
