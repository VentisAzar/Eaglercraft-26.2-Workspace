package net.mezzdev.config.server;

import java.util.List;
import net.mezzdev.config.util.ErrorUtil;

public record ServerConfigSyncPayload(ServerConfigKey key, List<ServerConfigValueData> values) {
   public ServerConfigSyncPayload {
      key = ErrorUtil.checkNotNull(key, "key");
      values = List.copyOf(values);
   }
}
