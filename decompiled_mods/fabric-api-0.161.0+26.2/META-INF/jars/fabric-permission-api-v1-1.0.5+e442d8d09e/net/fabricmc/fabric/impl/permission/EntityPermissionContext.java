package net.fabricmc.fabric.impl.permission;

import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class EntityPermissionContext implements PermissionContext {
   private final Entity entity;
   private final PermissionContext.Type type;
   private final Set<PermissionContext.Key<?>> keys;
   private final @Nullable MinecraftServer server;

   public EntityPermissionContext(Entity entity) {
      this.entity = entity;
      this.type = entity instanceof Player ? PermissionContext.Type.PLAYER : PermissionContext.Type.ENTITY;
      this.server = entity.level().getServer() != null ? entity.level().getServer() : null;
      if (this.entity instanceof ServerPlayer) {
         this.keys = PermissionContextKey.DEFAULT_COMMAND_ENTITY_KEYS;
      } else if (this.server != null) {
         this.keys = PermissionContextKey.DEFAULT_SERVER_ENTITY_KEYS;
      } else {
         this.keys = PermissionContextKey.DEFAULT_ENTITY_KEYS;
      }
   }

   @Override
   public UUID uuid() {
      return this.entity.getUUID();
   }

   @Override
   public <T> @Nullable T get(PermissionContext.Key<T> key) {
      if (key == PermissionContext.NAME) {
         return (T)this.entity.getPlainTextName();
      } else if (key == PermissionContext.POSITION) {
         return (T)this.entity.position();
      } else if (key == PermissionContext.BLOCK_POSITION) {
         return (T)this.entity.blockPosition();
      } else if (key == PermissionContext.LEVEL) {
         return (T)this.entity.level();
      } else if (key == PermissionContext.ENTITY) {
         return (T)this.entity;
      } else if (key == PermissionContext.COMMAND_SOURCE_STACK) {
         return (T)(this.entity instanceof ServerPlayer player ? player.commandSource() : null);
      } else {
         return (T)(key == PermissionContext.SERVER ? this.server : null);
      }
   }

   @Override
   public PermissionLevel permissionLevel() {
      return this.entity instanceof Player player ? CommandPermissionContext.extractPermissionLevel(player.permissions()) : PermissionLevel.ALL;
   }

   @Override
   public Set<PermissionContext.Key<?>> keys() {
      return this.keys;
   }

   @Override
   public PermissionContext.Type type() {
      return this.type;
   }
}
