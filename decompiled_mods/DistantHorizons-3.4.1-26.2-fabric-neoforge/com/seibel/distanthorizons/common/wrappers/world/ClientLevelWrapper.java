package com.seibel.distanthorizons.common.wrappers.world;

import com.seibel.distanthorizons.api.enums.config.EDhApiLodShading;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiLevelType;
import com.seibel.distanthorizons.api.interfaces.block.IDhApiBiomeWrapper;
import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiCustomRenderRegister;
import com.seibel.distanthorizons.api.objects.DhApiResult;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.common.wrappers.block.BiomeWrapper;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.common.wrappers.block.ClientBlockStateColorCache;
import com.seibel.distanthorizons.common.wrappers.level.KeyedClientLevelManager;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.level.IKeyedClientLevelManager;
import com.seibel.distanthorizons.core.level.IServerKeyedClientLevel;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPosMutable;
import com.seibel.distanthorizons.core.util.TimerUtil;
import com.seibel.distanthorizons.core.world.AbstractDhWorld;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IDimensionTypeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import java.awt.Color;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClientLevelWrapper implements IClientLevelWrapper {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final Map<ClientLevel, WeakReference<ClientLevelWrapper>> LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL = Collections.synchronizedMap(new WeakHashMap<>());
   private static final KeyedClientLevelManager KEYED_CLIENT_LEVEL_MANAGER = (KeyedClientLevelManager)SingletonInjector.INSTANCE
      .get(IKeyedClientLevelManager.class);
   private static final Minecraft MINECRAFT = Minecraft.getInstance();
   private static final ThreadLocal<DhBlockPosMutable> MUTABLE_BLOCK_POS_THREAD_LOCAL = ThreadLocal.withInitial(DhBlockPosMutable::new);
   private static final Timer CLIENT_CLEANUP_TIMER = TimerUtil.CreateTimer("ClientLevelTickCleanup");
   private static final TimerTask CLIENT_CLEANUP_TASK = TimerUtil.createTimerTask(ClientLevelWrapper::tickCleanup);
   private static final long INACTIVE_TIME_BEFORE_UNLOADED_IN_MS = 30000L;
   private final ClientLevel level;
   private final ConcurrentHashMap<BlockState, ClientBlockStateColorCache> blockColorCacheByBlockState = new ConcurrentHashMap<>();
   private final Function<BlockState, ClientBlockStateColorCache> createCachedBlockColorCacheFunc = blockState -> new ClientBlockStateColorCache(
      blockState, this
   );
   private boolean cloudColorFailLogged = false;
   private volatile IDhLevel dhLevel;
   private volatile long lastAccessTime = System.currentTimeMillis();
   private IDimensionTypeWrapper dimensionTypeWrapper = null;
   private String dimensionName = null;
   private Boolean dimHasCeiling = null;
   private Boolean dimHasSkyLight = null;
   private Integer dimMaxHeight = null;
   private Integer dimMinHeight = null;

   protected ClientLevelWrapper(ClientLevel level) {
      this.level = level;
   }

   @Override
   public synchronized void markAccessed() {
      this.lastAccessTime = System.currentTimeMillis();
   }

   public synchronized long getLastAccessTime() {
      return this.lastAccessTime;
   }

   public static void tickCleanup() {
      ClientLevel clientLevel = MINECRAFT.level;
      if (clientLevel != null) {
         long currentTime = System.currentTimeMillis();
         ArrayList<ClientLevelWrapper> levelsToUnload = new ArrayList<>();
         synchronized (LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL) {
            for (WeakReference<ClientLevelWrapper> ref : LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.values()) {
               ClientLevelWrapper levelWrapper = ref.get();
               if (levelWrapper != null && levelWrapper.level != clientLevel) {
                  long inactiveTimeMs = currentTime - levelWrapper.getLastAccessTime();
                  if (inactiveTimeMs > 30000L) {
                     levelsToUnload.add(levelWrapper);
                  }
               }
            }
         }

         for (ClientLevelWrapper wrapper : levelsToUnload) {
            synchronized (wrapper) {
               long inactiveTimeMs = currentTime - wrapper.getLastAccessTime();
               if (wrapper.level != clientLevel && inactiveTimeMs > 30000L) {
                  LOGGER.debug("Unloading level [" + wrapper.getDhIdentifier() + "] due to inactivity");
                  wrapper.tryUnloadFromWorld();
               }
            }
         }
      }
   }

   @Override
   public void setDhLevel(IDhLevel dhLevel) {
      this.dhLevel = dhLevel;
   }

   @Override
   public IDhLevel getDhLevel() {
      return this.dhLevel;
   }

   @Nullable
   public static IClientLevelWrapper getWrapperIfDifferent(@Nullable IClientLevelWrapper levelWrapper, @NotNull ClientLevel level) {
      if (KEYED_CLIENT_LEVEL_MANAGER.isEnabled()) {
         IServerKeyedClientLevel keyedLevel = KEYED_CLIENT_LEVEL_MANAGER.getServerKeyedLevel(getWrapper(level, true));
         if (keyedLevel != levelWrapper) {
            return getWrapper(level);
         }
      }

      ClientLevelWrapper clientLevelWrapper = (ClientLevelWrapper)levelWrapper;
      return clientLevelWrapper != null && clientLevelWrapper.level == level ? clientLevelWrapper : getWrapper(level);
   }

   @Nullable
   public static IClientLevelWrapper getWrapper(@NotNull ClientLevel level) {
      return getWrapper(level, false);
   }

   @Nullable
   public static IClientLevelWrapper getWrapper(@Nullable ClientLevel level, boolean bypassLevelKeyManager) {
      if (!bypassLevelKeyManager) {
         if (level == null) {
            return null;
         }

         IServerKeyedClientLevel overrideLevel = KEYED_CLIENT_LEVEL_MANAGER.getServerKeyedLevel(getWrapper(level, true));
         if (overrideLevel != null) {
            WeakReference<ClientLevelWrapper> levelRef = LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.get(level);
            if (levelRef != null && levelRef.get() != overrideLevel) {
               ClientLevelWrapper levelWrapper = levelRef.get();
               if (levelWrapper != null) {
                  levelWrapper.tryUnloadFromWorld();
               }

               levelRef = null;
            }

            if (levelRef == null && overrideLevel instanceof ClientLevelWrapper) {
               LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.put(level, new WeakReference<>((ClientLevelWrapper)overrideLevel));
            }

            return overrideLevel;
         }
      }

      WeakReference<ClientLevelWrapper> levelRef = LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.get(level);
      if (levelRef != null) {
         ClientLevelWrapper levelWrapper = levelRef.get();
         if (levelWrapper != null) {
            return levelWrapper;
         }
      }

      return LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.compute(level, (newLevel, newLevelRef) -> {
         if (newLevelRef != null) {
            ClientLevelWrapper oldLevelWrapper = newLevelRef.get();
            if (oldLevelWrapper != null) {
               return newLevelRef;
            }
         }

         return new WeakReference<>(new ClientLevelWrapper(newLevel));
      }).get();
   }

   @Nullable
   @Override
   public IServerLevelWrapper tryGetServerSideWrapper() {
      try {
         if (MINECRAFT.getSingleplayerServer() == null) {
            return null;
         }

         Iterable<ServerLevel> serverLevels = MINECRAFT.getSingleplayerServer().getAllLevels();
         ServerLevelWrapper foundLevelWrapper = null;

         for (ServerLevel serverLevel : serverLevels) {
            if (serverLevel.dimension() == this.level.dimension()) {
               foundLevelWrapper = ServerLevelWrapper.getWrapper(serverLevel);
               break;
            }
         }

         return foundLevelWrapper;
      } catch (Exception e) {
         LOGGER.error("Failed to get server side wrapper for client level: " + this.level);
         return null;
      }
   }

   @Override
   public int getBlockColor(
      DhBlockPos blockWorldPos, IBiomeWrapper biome, FullDataSourceV2 fullDataSource, IBlockStateWrapper blockWrapper, boolean allowApiOverride
   ) {
      return this.getBlockColorCache(blockWrapper).getColor((BiomeWrapper)biome, fullDataSource, blockWorldPos, allowApiOverride);
   }

   @Override
   public boolean getBlockNeedsPostTinting(IBlockStateWrapper blockWrapper) {
      return this.getBlockColorCache(blockWrapper).getNeedPostTinting();
   }

   private ClientBlockStateColorCache getBlockColorCache(IBlockStateWrapper blockWrapper) {
      ClientBlockStateColorCache blockColorCache = this.blockColorCacheByBlockState.get(((BlockStateWrapper)blockWrapper).blockState);
      if (blockColorCache == null) {
         blockColorCache = this.blockColorCacheByBlockState.computeIfAbsent(((BlockStateWrapper)blockWrapper).blockState, this.createCachedBlockColorCacheFunc);
      }

      return blockColorCache;
   }

   @Override
   public int getDirtBlockColor() {
      BlockStateWrapper dirtBlockWrapper = BlockStateWrapper.getDirtBlockStateWrapper(this);
      return this.getBlockColor(DhBlockPos.ZERO, BiomeWrapper.EMPTY_WRAPPER, null, dirtBlockWrapper);
   }

   @Override
   public void clearBlockColorCache() {
      this.blockColorCacheByBlockState.clear();
   }

   @Override
   public IDimensionTypeWrapper getDimensionType() {
      if (this.dimensionTypeWrapper != null) {
         return this.dimensionTypeWrapper;
      }

      this.dimensionTypeWrapper = DimensionTypeWrapper.getDimensionTypeWrapper(this.level.dimensionType(), this.getDimensionName());
      return this.dimensionTypeWrapper;
   }

   @Override
   public String getDimensionName() {
      if (this.dimensionName != null) {
         return this.dimensionName;
      }

      this.dimensionName = this.level.dimension().identifier().toString();
      return this.dimensionName;
   }

   @Override
   public long getHashedSeed() {
      return this.level.getBiomeManager().biomeZoomSeed;
   }

   @Override
   public String getDhIdentifier() {
      return this.getHashedSeedEncoded() + "@" + this.getDimensionName();
   }

   @Override
   public EDhApiLevelType getLevelType() {
      return EDhApiLevelType.CLIENT_LEVEL;
   }

   public ClientLevel getLevel() {
      return this.level;
   }

   @Override
   public boolean hasCeiling() {
      if (this.dimHasCeiling != null) {
         return this.dimHasCeiling;
      }

      this.dimHasCeiling = this.level.dimensionType().hasCeiling();
      return this.dimHasCeiling;
   }

   @Override
   public boolean hasSkyLight() {
      if (this.dimHasSkyLight != null) {
         return this.dimHasSkyLight;
      }

      this.dimHasSkyLight = this.level.dimensionType().hasSkyLight();
      return this.dimHasSkyLight;
   }

   @Override
   public int getMaxHeight() {
      if (this.dimMaxHeight != null) {
         return this.dimMaxHeight;
      }

      this.dimMaxHeight = this.level.getHeight();
      return this.dimMaxHeight;
   }

   @Override
   public int getMinHeight() {
      if (this.dimMinHeight != null) {
         return this.dimMinHeight;
      }

      this.dimMinHeight = this.level.getMinY();
      return this.dimMinHeight;
   }

   public ClientLevel getWrappedMcObject() {
      return this.level;
   }

   private void tryUnloadFromWorld() {
      AbstractDhWorld world = SharedApi.getAbstractDhWorld();
      if (world == null || !world.unloadLevel(this)) {
         this.onUnload();
      }
   }

   @Override
   public void onUnload() {
      LEVEL_WRAPPER_REF_BY_CLIENT_LEVEL.remove(this.level);
      this.dhLevel = null;
   }

   @Override
   public File getDhSaveFolder() {
      return this.dhLevel == null ? null : this.dhLevel.getSaveStructure().getSaveFolder(this);
   }

   @Override
   public DhApiResult<Color> getBlockColorPreApi(
      IDhApiBlockStateWrapper blockStateWrapper,
      IDhApiBiomeWrapper biomeWrapper,
      int blockWorldPosX,
      int blockWorldPosY,
      int blockWorldPosZ,
      IDhApiFullDataSource dataSource
   ) {
      if (!(blockStateWrapper instanceof IBlockStateWrapper coreBlockStateWrapper)) {
         return DhApiResult.createFail("Unable to cast [" + blockStateWrapper.getClass() + "] to [" + IBlockStateWrapper.class + "]");
      } else if (!(biomeWrapper instanceof IBiomeWrapper coreBiomeWrapper)) {
         return DhApiResult.createFail("Unable to cast [" + biomeWrapper.getClass() + "] to [" + IBiomeWrapper.class + "]");
      } else if (!(dataSource instanceof FullDataSourceV2 coreDataSource)) {
         return DhApiResult.createFail("Unable to cast [" + dataSource.getClass() + "] to [" + FullDataSourceV2.class + "]");
      } else {
         DhBlockPosMutable blockWorldPos = MUTABLE_BLOCK_POS_THREAD_LOCAL.get();
         blockWorldPos.setX(blockWorldPosX);
         blockWorldPos.setY(blockWorldPosY);
         blockWorldPos.setZ(blockWorldPosZ);
         int color = this.getBlockColor(blockWorldPos, coreBiomeWrapper, coreDataSource, coreBlockStateWrapper, false);
         return DhApiResult.createSuccess(ColorUtil.toColorObjARGB(color));
      }
   }

   @Override
   public IDhApiCustomRenderRegister getRenderRegister() {
      return this.dhLevel == null ? null : this.dhLevel.getGenericRendererRegister();
   }

   @Override
   public Color getCloudColor(float tickDelta) {
      int argbColor = 0;

      try {
         argbColor = (Integer)this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_COLOR, BlockPos.ZERO);
         return new Color(ColorUtil.getRed(argbColor), ColorUtil.getGreen(argbColor), ColorUtil.getBlue(argbColor), 255);
      } catch (Exception e) {
         if (!this.cloudColorFailLogged) {
            this.cloudColorFailLogged = true;
            LOGGER.warn(
               "Failed to get cloud color for ["
                  + this.getDhIdentifier()
                  + "]. Int ["
                  + argbColor
                  + "], col ["
                  + ColorUtil.toString(argbColor)
                  + "], error: ["
                  + e.getMessage()
                  + "].",
               e
            );
         }

         return Color.WHITE;
      }
   }

   @Override
   public float getShade(EDhDirection lodDirection) {
      EDhApiLodShading lodShading = Config.Client.Advanced.Graphics.Quality.lodShading.get();
      switch (lodShading) {
         case AUTO:
         default:
            Direction mcDir = McObjectConverter.convert(lodDirection);
            return this.level.cardinalLighting().byFace(mcDir);
         case ENABLED:
            switch (lodDirection) {
               case DOWN:
                  return 0.5F;
               case UP:
               default:
                  return 1.0F;
               case NORTH:
               case SOUTH:
                  return 0.8F;
               case WEST:
               case EAST:
                  return 0.6F;
            }
         case DISABLED:
            return 1.0F;
      }
   }

   @Override
   public String toString() {
      return this.level == null ? "Wrapped{null}" : "Wrapped{" + this.level.toString() + "@" + this.getDhIdentifier() + "}";
   }

   static {
      CLIENT_CLEANUP_TIMER.scheduleAtFixedRate(CLIENT_CLEANUP_TASK, 0L, 50L);
   }
}
