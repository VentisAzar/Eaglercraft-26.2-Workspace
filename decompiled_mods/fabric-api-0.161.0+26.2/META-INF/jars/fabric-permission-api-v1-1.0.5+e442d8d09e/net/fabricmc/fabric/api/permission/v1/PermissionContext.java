package net.fabricmc.fabric.api.permission.v1;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.impl.permission.CustomPermissionContext;
import net.fabricmc.fabric.impl.permission.OverriddenPermissionContext;
import net.fabricmc.fabric.impl.permission.PermissionContextKey;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public interface PermissionContext extends PermissionContextOwner {
   PermissionContext.Key<String> NAME = PermissionContextKey.NAME;
   PermissionContext.Key<Vec3> POSITION = PermissionContextKey.POSITION;
   PermissionContext.Key<BlockPos> BLOCK_POSITION = PermissionContextKey.BLOCK_POSITION;
   PermissionContext.Key<Entity> ENTITY = PermissionContextKey.ENTITY;
   PermissionContext.Key<CommandSourceStack> COMMAND_SOURCE_STACK = PermissionContextKey.COMMAND_SOURCE_STACK;
   PermissionContext.Key<Level> LEVEL = PermissionContextKey.LEVEL;
   PermissionContext.Key<MinecraftServer> SERVER = PermissionContextKey.SERVER;

   static MutablePermissionContext create(UUID uuid, PermissionContext.Type type, PermissionLevel permissionLevel) {
      Objects.requireNonNull(uuid, "uuid cannot be null");
      Objects.requireNonNull(type, "type cannot be null");
      Objects.requireNonNull(permissionLevel, "permissionLevel cannot be null");
      return new CustomPermissionContext(uuid, type, permissionLevel);
   }

   static CompletableFuture<MutablePermissionContext> offlinePlayer(UUID uuid, MinecraftServer server) {
      Objects.requireNonNull(uuid, "uuid cannot be null");
      Objects.requireNonNull(server, "server cannot be null");
      PermissionLevel permissionLevel = server.getProfilePermissions(new NameAndId(uuid, "")).level();
      CustomPermissionContext ctx = new CustomPermissionContext(uuid, PermissionContext.Type.PLAYER, permissionLevel);
      ctx.set(SERVER, server);
      return ((PermissionEvents.PrepareOfflinePlayer)PermissionEvents.PREPARE_OFFLINE_PLAYER.invoker())
         .prepareOfflinePlayer(ctx, server)
         .thenApply(consumer -> {
            if (consumer != null) {
               consumer.accept(ctx);
            }

            return ctx;
         });
   }

   static CompletableFuture<MutablePermissionContext> offlinePlayer(NameAndId nameAndId, MinecraftServer server) {
      Objects.requireNonNull(nameAndId, "nameAndId cannot be null");
      Objects.requireNonNull(server, "server cannot be null");
      PermissionLevel permissionLevel = server.getProfilePermissions(nameAndId).level();
      CustomPermissionContext ctx = new CustomPermissionContext(nameAndId.id(), PermissionContext.Type.PLAYER, permissionLevel);
      ctx.set(NAME, nameAndId.name());
      ctx.set(SERVER, server);
      return ((PermissionEvents.PrepareOfflinePlayer)PermissionEvents.PREPARE_OFFLINE_PLAYER.invoker())
         .prepareOfflinePlayer(ctx, server)
         .thenApply(consumer -> {
            if (consumer != null) {
               consumer.accept(ctx);
            }

            return ctx;
         });
   }

   static <T> PermissionContext.Key<T> key(Identifier identifier) {
      Objects.requireNonNull(identifier, "identifier cannot be null");
      return new PermissionContextKey<>(identifier);
   }

   UUID uuid();

   PermissionContext.Type type();

   <T> @Nullable T get(PermissionContext.Key<T> var1);

   default <T> T orElse(PermissionContext.Key<T> key, T defaultValue) {
      T value = this.get(key);
      return value != null ? value : defaultValue;
   }

   default MutablePermissionContext mutable() {
      return new OverriddenPermissionContext(this);
   }

   PermissionLevel permissionLevel();

   Set<PermissionContext.Key<?>> keys();

   @Override
   default PermissionContext getPermissionContext() {
      return this;
   }

   @NonExtendable
   interface Key<T> {
      Identifier id();
   }

   enum Type {
      PLAYER,
      ENTITY,
      SYSTEM,
      OTHER;
   }
}
