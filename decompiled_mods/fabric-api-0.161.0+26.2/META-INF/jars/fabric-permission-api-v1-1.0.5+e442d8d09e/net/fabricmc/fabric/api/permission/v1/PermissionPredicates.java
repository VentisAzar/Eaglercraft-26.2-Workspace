package net.fabricmc.fabric.api.permission.v1;

import java.util.function.Predicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

public final class PermissionPredicates {
   private PermissionPredicates() {
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(Identifier permission) {
      return x -> x.checkPermission(permission, false);
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(Identifier permission, boolean defaultValue) {
      return x -> x.checkPermission(permission, defaultValue);
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(Identifier permission, PermissionLevel permissionLevel) {
      return x -> x.checkPermission(permission, permissionLevel);
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(PermissionNode<Boolean> permission) {
      return x -> x.checkPermission(permission, Boolean.valueOf(false));
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(PermissionNode<Boolean> permission, boolean defaultValue) {
      return x -> x.checkPermission(permission, Boolean.valueOf(defaultValue));
   }

   public static <T extends PermissionContextOwner> Predicate<T> require(PermissionNode<Boolean> permission, PermissionLevel permissionLevel) {
      return x -> x.checkPermission(permission, Boolean.valueOf(x.getPermissionContext().permissionLevel().isEqualOrHigherThan(permissionLevel)));
   }
}
