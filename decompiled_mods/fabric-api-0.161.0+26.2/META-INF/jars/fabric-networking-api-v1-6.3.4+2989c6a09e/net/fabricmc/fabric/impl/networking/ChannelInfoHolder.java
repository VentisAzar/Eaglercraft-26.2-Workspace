package net.fabricmc.fabric.impl.networking;

import java.util.Collection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.resources.Identifier;

public interface ChannelInfoHolder {
   Collection<Identifier> fabric_getPendingChannelsNames(ConnectionProtocol var1);
}
