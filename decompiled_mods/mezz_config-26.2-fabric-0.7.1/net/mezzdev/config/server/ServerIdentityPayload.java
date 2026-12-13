package net.mezzdev.config.server;

import java.util.UUID;
import net.mezzdev.config.util.ErrorUtil;

public record ServerIdentityPayload(UUID serverId) {
   public ServerIdentityPayload {
      serverId = ErrorUtil.checkNotNull(serverId, "serverId");
   }
}
