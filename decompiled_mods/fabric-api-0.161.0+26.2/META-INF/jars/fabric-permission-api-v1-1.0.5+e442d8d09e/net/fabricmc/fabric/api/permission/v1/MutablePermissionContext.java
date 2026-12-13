package net.fabricmc.fabric.api.permission.v1;

import org.jspecify.annotations.Nullable;

public interface MutablePermissionContext extends PermissionContext {
   <T> MutablePermissionContext set(PermissionContext.Key<T> var1, @Nullable T var2);
}
