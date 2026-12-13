package net.fabricmc.fabric.impl.networking;

import java.util.Set;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface FabricRegistryFriendlyByteBuf {
   void fabric_setSendableConfigurationChannels(Set<Identifier> var1);

   @Nullable Set<Identifier> fabric_getSendableConfigurationChannels();
}
