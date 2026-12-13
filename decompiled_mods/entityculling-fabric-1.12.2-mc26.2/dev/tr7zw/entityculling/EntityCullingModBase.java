package dev.tr7zw.entityculling;

import dev.tr7zw.entityculling.access.Cullable;
import dev.tr7zw.entityculling.provider.DirectProvider;
import dev.tr7zw.entityculling.util.NMSCullingHelper;
import dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase;
import dev.tr7zw.entityculling.versionless.occlusionculling.OcclusionCullingInstance;
import dev.tr7zw.entityculling.versionless.occlusionculling.cache.OptimisticArrayCache;
import dev.tr7zw.transition.manager.CodeManager;
import dev.tr7zw.transition.mc.ClientUtil;
import dev.tr7zw.transition.mc.ComponentProvider;
import dev.tr7zw.transition.mc.GeneralUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Function;
import lombok.Generated;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

public abstract class EntityCullingModBase extends EntityCullingVersionlessBase {
   public static EntityCullingModBase instance;
   public final DebugCollector debugCollector = new DebugCollector();
   public Set<BlockEntityType<?>> blockEntityWhitelist = new HashSet<>();
   public Set<EntityType<?>> entityWhitelist = new HashSet<>();
   public Set<EntityType<?>> tickCullWhitelists = new HashSet<>();
   public CullTask cullTask;
   private Set<Function<BlockEntity, Boolean>> dynamicBlockEntityWhitelist = new HashSet<>();
   private Set<Function<Entity, Boolean>> dynamicEntityWhitelist = new HashSet<>();
   private int tickCounter = 0;
   public double lastTickTime = 0.0;
   private boolean freezeCamera = false;
   private AABB disableTickCullingBox = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
   public static volatile long tickTimeMs = System.currentTimeMillis();
   private static final int PREALLOC_BUFFER = 10;
   private int lastEntityCount = 0;
   private int lastBlockEntityCount = 0;
   public Frustum frustum = null;

   @Override
   public void onInitialize() {
      instance = this;
      super.onInitialize();
      this.cache = new OptimisticArrayCache(this.config.tracingDistance);
      this.dataProvider = new DirectProvider();
      this.culling = new OcclusionCullingInstance(this.config.tracingDistance, this.dataProvider, this.cache);
      this.cullTask = new CullTask(this.culling, this.cache, this.dataProvider);
      this.cullThread = new Thread(this.cullTask, "CullThread");
      this.cullThread.setDaemon(true);
      this.cullThread.setUncaughtExceptionHandler((thread, ex) -> LOGGER.error("The CullingThread has crashed! Please report the following stacktrace!", ex));
      CodeManager.getInstance().registerCode("entityculling_debug", () -> this.debugCollector.requestStart());
      CodeManager.getInstance().registerCode("entityculling_freezecam", () -> {
         this.freezeCamera = !this.freezeCamera;
         ClientUtil.sendChatMessage(ComponentProvider.literal("Toggle freeze camera: " + this.freezeCamera));
      });
      this.initModloader();
   }

   public void worldTick() {
      this.requestCull();
   }

   private void requestCull() {
      this.cullTask.requestCull = true;
      LockSupport.unpark(this.cullThread);
   }

   public void clientTick() {
      tickTimeMs = System.currentTimeMillis();
      if (!this.lateInit) {
         this.lateInit = true;
         this.cullThread.start();

         for (String blockId : this.config.blockEntityWhitelist) {
            Optional<BlockEntityType<?>> block = BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(GeneralUtil.getResourceLocation(blockId));
            block.ifPresent(b -> this.blockEntityWhitelist.add((BlockEntityType<?>)b));
         }

         for (String entityType : this.config.tickCullingWhitelist) {
            Optional<EntityType<?>> entity = BuiltInRegistries.ENTITY_TYPE.getOptional(GeneralUtil.getResourceLocation(entityType));
            entity.ifPresent(e -> this.tickCullWhitelists.add((EntityType<?>)e));
         }

         for (String entityType : this.config.entityWhitelist) {
            Optional<EntityType<?>> entity = BuiltInRegistries.ENTITY_TYPE.getOptional(GeneralUtil.getResourceLocation(entityType));
            entity.ifPresent(e -> this.entityWhitelist.add((EntityType<?>)e));
         }
      }

      if (KeybindHolder.INSTANCE.keybind.isDown()) {
         if (this.pressed) {
            return;
         }

         this.pressed = true;
         enabled = !enabled;
         if (enabled) {
            ClientUtil.sendChatMessage(ComponentProvider.literal("Culling on").withStyle(ChatFormatting.GREEN));
         } else {
            ClientUtil.sendChatMessage(ComponentProvider.literal("Culling off").withStyle(ChatFormatting.RED));
         }
      } else {
         this.pressed = false;
      }

      if (KeybindHolder.INSTANCE.keybindBoxes.isDown()) {
         if (this.pressedBox) {
            return;
         }

         this.pressedBox = true;
         this.debugHitboxes = !this.debugHitboxes;
         if (this.debugHitboxes) {
            ClientUtil.sendChatMessage(ComponentProvider.literal("Debug Cullboxes on").withStyle(ChatFormatting.GREEN));
         } else {
            ClientUtil.sendChatMessage(ComponentProvider.literal("Debug Cullboxes off").withStyle(ChatFormatting.RED));
         }
      } else {
         this.pressedBox = false;
      }

      long start = System.nanoTime();
      this.debugCollector.tick();
      Minecraft client = Minecraft.getInstance();
      boolean ingame = client.level != null && client.player != null && client.player.tickCount > 10;
      if (ingame && enabled) {
         boolean changed = false;
         if (this.tickCounter++ % this.config.captureRate == 0) {
            if (this.config.safeMode) {
               this.extractEntityData(client);
            }

            changed = true;
         }

         this.cullTask.setIngame(true);
         this.disableTickCullingBox = client.player.getBoundingBox().inflate(1.5);
         if (!this.freezeCamera) {
            this.cullTask.setCameraMC(instance.config.debugMode ? client.player.getEyePosition(0.0F) : client.gameRenderer.mainCamera().position());
         }

         this.requestCull();
         if (changed) {
            this.lastTickTime = (System.nanoTime() - start) / 1000000.0;
         }
      } else {
         this.cullTask.setIngame(false);
         this.cullTask.setEntitiesForRendering(Collections.emptyList());
         this.cullTask.setBlockEntities(Collections.emptyList());
         this.lastTickTime = (System.nanoTime() - start) / 1000000.0;
      }
   }

   void extractEntityData(Minecraft client) {
      if (!this.config.skipEntityCulling) {
         List<Cullable> entities = new ArrayList<>(this.lastEntityCount + 10);

         for (Entity entity : client.level.entitiesForRendering()) {
            Cullable cullable = this.prefetchEntityData(entity);
            if (cullable != null) {
               entities.add(cullable);
            }
         }

         this.lastEntityCount = entities.size();
         this.cullTask.setEntitiesForRendering(entities);
         this.debugCollector.getDataHolder().consideredEntities = entities.size();
      }

      if (!this.config.skipBlockEntityCulling) {
         List<Cullable> blockEntities = new ArrayList<>(this.lastBlockEntityCount + 10);

         for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
               LevelChunk chunk = client.level.getChunk(client.player.chunkPosition().x() + x, client.player.chunkPosition().z() + z);
               this.prefetchBlockEntityData(blockEntities, chunk.getBlockEntities());
            }
         }

         this.lastBlockEntityCount = blockEntities.size();
         this.cullTask.setBlockEntities(blockEntities);
         this.debugCollector.getDataHolder().consideredBlockEntities = blockEntities.size();
      }
   }

   private void prefetchBlockEntityData(List<Cullable> blockEntities, Map<BlockPos, BlockEntity> entities) {
      for (BlockEntity entity : entities.values()) {
         if (entity instanceof Cullable cullable
            && !this.blockEntityWhitelist.contains(entity.getType())
            && Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity) != null) {
            cullable.setEc$BoundingBox(this.setupAABB(entity, entity.getBlockPos()));
            cullable.setEc$PBlockPos(entity.getBlockPos());
            blockEntities.add(cullable);
         }
      }
   }

   private Cullable prefetchEntityData(Entity entity) {
      if (entity instanceof Cullable cullable) {
         if (this.entityWhitelist.contains(entity.getType())) {
            return null;
         }

         cullable.setShouldEntityAppearGlowing(Minecraft.getInstance().shouldEntityAppearGlowing(entity));
         cullable.setEc$BoundingBox(NMSCullingHelper.getCullingBox(entity));
         cullable.setEc$Position(entity.position());
         cullable.setEc$Velocity(entity.getDeltaMovement());
         return cullable;
      } else {
         return null;
      }
   }

   public abstract AABB setupAABB(BlockEntity var1, BlockPos var2);

   public boolean isBlockEntityDynamicWhitelisted(Cullable entity) {
      if (this.dynamicBlockEntityWhitelist.isEmpty()) {
         return false;
      }

      for (Function<BlockEntity, Boolean> fun : this.dynamicBlockEntityWhitelist) {
         if (entity instanceof BlockEntity be && fun.apply(be)) {
            return true;
         }
      }

      return false;
   }

   public boolean isEntityDynamicWhitelisted(Cullable entity) {
      if (this.dynamicEntityWhitelist.isEmpty()) {
         return false;
      }

      for (Function<Entity, Boolean> fun : this.dynamicEntityWhitelist) {
         if (entity instanceof Entity ent && fun.apply(ent)) {
            return true;
         }
      }

      return false;
   }

   public void addDynamicBlockEntityWhitelist(Function<BlockEntity, Boolean> function) {
      this.dynamicBlockEntityWhitelist.add(function);
   }

   public void addDynamicEntityWhitelist(Function<Entity, Boolean> function) {
      this.dynamicEntityWhitelist.add(function);
   }

   @Generated
   public AABB getDisableTickCullingBox() {
      return this.disableTickCullingBox;
   }
}
