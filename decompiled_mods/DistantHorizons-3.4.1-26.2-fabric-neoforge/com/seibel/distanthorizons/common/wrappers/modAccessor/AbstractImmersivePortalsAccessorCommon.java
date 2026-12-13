package com.seibel.distanthorizons.common.wrappers.modAccessor;

import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.AbstractImmersivePortalsAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractImmersivePortalsAccessorCommon extends AbstractImmersivePortalsAccessor {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final long MS_BEFORE_WARNING_LOG = 5000L;
   private static volatile boolean mixinWarningLogged = false;
   public static volatile long lastUpdatedMsTime = -1L;
   @Nullable
   public static volatile DhBlockPos actualBlockPos;
   @Nullable
   public static volatile DhChunkPos actualChunkPos;
   @Nullable
   public static volatile ClientLevel actualLevel;
   @Nullable
   public static volatile DhVec3d actualCameraPos;

   @Nullable
   @Override
   public DhBlockPos getActualPlayerBlockPos() {
      return actualBlockPos;
   }

   @Nullable
   @Override
   public DhChunkPos getActualPlayerChunkPos() {
      return actualChunkPos;
   }

   @Nullable
   @Override
   public IClientLevelWrapper getActualClientLevelWrapper() {
      return ClientLevelWrapper.getWrapper(actualLevel, false);
   }

   @Nullable
   @Override
   public DhVec3d getActualCameraPos() {
      return actualCameraPos;
   }

   @Override
   public void logWarningIfMixinNotRunRecently() {
      long timeSinceLastUpdatedMs = System.currentTimeMillis() - lastUpdatedMsTime;
      if (timeSinceLastUpdatedMs >= 5000L) {
         if (!mixinWarningLogged) {
            mixinWarningLogged = true;
            String message = "§6Distant Horizons: Immersive Portals Mixin Fail.§r\nDistant Horizons' mixin into Immersive Portals\nhasn't run, Disant Horizons rendering may\nfail or look corrupted.\n";
            ClientApi.INSTANCE.queueSlowChatMessage(message);
            LOGGER.warn("Immersive Portals mixin run within the expected time period, rendering may fail or look corrupted.");
         }
      }
   }
}
