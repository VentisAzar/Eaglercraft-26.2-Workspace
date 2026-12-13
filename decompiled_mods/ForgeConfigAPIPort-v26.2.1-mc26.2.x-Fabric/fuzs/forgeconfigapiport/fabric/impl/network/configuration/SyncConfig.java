package fuzs.forgeconfigapiport.fabric.impl.network.configuration;

import fuzs.forgeconfigapiport.fabric.impl.network.ConfigSync;
import fuzs.forgeconfigapiport.impl.ForgeConfigAPIPort;
import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ConfigurationTask.Type;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record SyncConfig(ServerConfigurationPacketListenerImpl listener) implements ConfigurationTask {
   public static final Type TYPE = new Type(ForgeConfigAPIPort.id("sync_config").toString());

   public void start(Consumer<Packet<?>> task) {
      ConfigSync.syncAllConfigs(this.listener);
      this.listener().finishCurrentTask(this.type());
   }

   public Type type() {
      return TYPE;
   }
}
