package net.fabricmc.fabric.impl.permission;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.permission.v1.MutablePermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.server.permissions.PermissionLevel;
import org.jspecify.annotations.Nullable;

public record CustomPermissionContext(UUID uuid, PermissionContext.Type type, PermissionLevel permissionLevel, Map<PermissionContext.Key<?>, Object> overrides)
   implements MutablePermissionContext {
   public CustomPermissionContext(UUID uuid, PermissionContext.Type type, PermissionLevel permissionLevel) {
      this(uuid, type, permissionLevel, new HashMap<>());
   }

   @Override
   public <T> MutablePermissionContext set(PermissionContext.Key<T> key, @Nullable T value) {
      if (value != null) {
         this.overrides.put(key, value);
      } else {
         this.overrides.remove(key);
      }

      return this;
   }

   @Override
   public <T> @Nullable T get(PermissionContext.Key<T> key) {
      return (T)this.overrides.get(key);
   }

   @Override
   public Set<PermissionContext.Key<?>> keys() {
      return Collections.unmodifiableSet(this.overrides.keySet());
   }
}
