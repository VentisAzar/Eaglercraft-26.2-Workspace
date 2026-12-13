package net.fabricmc.fabric.api.permission.v1;

import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

public interface PermissionContextOwner {
   default PermissionContext getPermissionContext() {
      throw new IllegalStateException("Implemented via Mixin");
   }

   default TriState checkPermission(Identifier permission) {
      return TriState.of(this.checkPermission(PermissionNode.of(permission)));
   }

   default boolean checkPermission(Identifier permission, boolean defaultValue) {
      Boolean value = this.checkPermission(PermissionNode.of(permission));
      return value != null ? value : defaultValue;
   }

   default boolean checkPermission(Identifier permission, PermissionLevel defaultPermissionLevel) {
      PermissionLevel permissionLevel = this.getPermissionContext().permissionLevel();
      return this.checkPermission(PermissionNode.of(permission), Boolean.valueOf(permissionLevel.isEqualOrHigherThan(defaultPermissionLevel)));
   }

   default <T> @Nullable T checkPermission(PermissionNode<T> permission) {
      return this.checkPermission(permission, null);
   }

   @Contract("_, null -> _; _, !null -> !null")
   default <T> @Nullable T checkPermission(PermissionNode<T> permission, @Nullable T defaultValue) {
      T value = ((PermissionEvents.OnRequest)PermissionEvents.ON_REQUEST.invoker()).handlePermissionRequest(this.getPermissionContext(), permission);
      return value != null ? value : defaultValue;
   }
}
