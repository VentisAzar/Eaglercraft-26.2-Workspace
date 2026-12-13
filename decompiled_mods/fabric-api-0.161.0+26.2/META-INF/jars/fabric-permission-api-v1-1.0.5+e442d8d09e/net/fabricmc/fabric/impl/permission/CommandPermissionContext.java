package net.fabricmc.fabric.impl.permission;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import org.jspecify.annotations.Nullable;

public class CommandPermissionContext implements PermissionContext {
   private static final List<Pair<PermissionLevel, Permission>> PERMISSION_LEVEL_CHECKS = List.of(
      Pair.of(PermissionLevel.MODERATORS, Permissions.COMMANDS_MODERATOR),
      Pair.of(PermissionLevel.GAMEMASTERS, Permissions.COMMANDS_GAMEMASTER),
      Pair.of(PermissionLevel.ADMINS, Permissions.COMMANDS_ADMIN),
      Pair.of(PermissionLevel.OWNERS, Permissions.COMMANDS_OWNER)
   );
   private final CommandSourceStack source;
   private @Nullable PermissionLevel permissionLevel;

   public CommandPermissionContext(CommandSourceStack source) {
      this.source = source;
   }

   @Override
   public <T> @Nullable T get(PermissionContext.Key<T> key) {
      if (key == PermissionContext.NAME) {
         return (T)this.source.getTextName();
      } else if (key == PermissionContext.POSITION) {
         return (T)this.source.getPosition();
      } else if (key == PermissionContext.BLOCK_POSITION) {
         return (T)BlockPos.containing(this.source.getPosition());
      } else if (key == PermissionContext.LEVEL) {
         return (T)this.source.getLevel();
      } else if (key == PermissionContext.ENTITY) {
         return (T)this.source.getEntity();
      } else if (key == PermissionContext.COMMAND_SOURCE_STACK) {
         return (T)this.source;
      } else {
         return (T)(key == PermissionContext.SERVER ? this.source.getServer() : null);
      }
   }

   @Override
   public PermissionLevel permissionLevel() {
      if (this.permissionLevel == null) {
         this.permissionLevel = extractPermissionLevel(this.source.permissions());
      }

      return this.permissionLevel;
   }

   public static PermissionLevel extractPermissionLevel(PermissionSet permissions) {
      if (permissions instanceof LevelBasedPermissionSet levelBasedPermissionSet) {
         return levelBasedPermissionSet.level();
      } else {
         if (permissions == PermissionSet.ALL_PERMISSIONS) {
            return PermissionLevel.OWNERS;
         }

         if (permissions == PermissionSet.NO_PERMISSIONS) {
            return PermissionLevel.ALL;
         }

         PermissionLevel level = PermissionLevel.ALL;

         for (Pair<PermissionLevel, Permission> pair : PERMISSION_LEVEL_CHECKS) {
            if (!permissions.hasPermission((Permission)pair.getSecond())) {
               break;
            }

            level = (PermissionLevel)pair.getFirst();
         }

         return level;
      }
   }

   @Override
   public Set<PermissionContext.Key<?>> keys() {
      return this.source.getEntity() != null ? PermissionContextKey.DEFAULT_COMMAND_ENTITY_KEYS : PermissionContextKey.DEFAULT_COMMAND_KEYS;
   }

   @Override
   public PermissionContext.Type type() {
      return ((CommandPermissionContext.Extension)this.source).fabric_getType();
   }

   @Override
   public UUID uuid() {
      return ((CommandPermissionContext.Extension)this.source).fabric_getUuid();
   }

   public interface Extension {
      PermissionContext.Type fabric_getType();

      UUID fabric_getUuid();
   }
}
