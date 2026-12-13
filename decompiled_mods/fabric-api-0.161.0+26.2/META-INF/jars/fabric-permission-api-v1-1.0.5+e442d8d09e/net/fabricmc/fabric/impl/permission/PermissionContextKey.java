package net.fabricmc.fabric.impl.permission;

import com.google.common.collect.Sets;
import java.util.Set;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record PermissionContextKey<T>(Identifier id) implements PermissionContext.Key<T> {
   public static final PermissionContext.Key<String> NAME = fabricKey("name");
   public static final PermissionContext.Key<Vec3> POSITION = fabricKey("position");
   public static final PermissionContext.Key<BlockPos> BLOCK_POSITION = fabricKey("block_position");
   public static final PermissionContext.Key<Entity> ENTITY = fabricKey("entity");
   public static final PermissionContext.Key<CommandSourceStack> COMMAND_SOURCE_STACK = fabricKey("command_source_stack");
   public static final PermissionContext.Key<Level> LEVEL = fabricKey("level");
   public static final PermissionContext.Key<MinecraftServer> SERVER = fabricKey("server");
   public static final Set<PermissionContext.Key<?>> DEFAULT_COMMON_KEYS = Set.of(POSITION, BLOCK_POSITION, LEVEL, NAME);
   public static final Set<PermissionContext.Key<?>> DEFAULT_ENTITY_KEYS = Sets.union(DEFAULT_COMMON_KEYS, Set.of(ENTITY));
   public static final Set<PermissionContext.Key<?>> DEFAULT_SERVER_ENTITY_KEYS = Sets.union(DEFAULT_COMMON_KEYS, Set.of(ENTITY, SERVER));
   public static final Set<PermissionContext.Key<?>> DEFAULT_COMMAND_KEYS = Sets.union(DEFAULT_COMMON_KEYS, Set.of(COMMAND_SOURCE_STACK, SERVER));
   public static final Set<PermissionContext.Key<?>> DEFAULT_COMMAND_ENTITY_KEYS = Sets.union(DEFAULT_COMMON_KEYS, Set.of(ENTITY, COMMAND_SOURCE_STACK, SERVER));

   private static <T> PermissionContext.Key<T> fabricKey(String path) {
      return new PermissionContextKey<>(Identifier.fromNamespaceAndPath("fabric", path));
   }

   @Override
   public String toString() {
      return "PermissionContext.Key[" + this.id + "]";
   }
}
