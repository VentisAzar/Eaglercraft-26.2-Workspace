package net.fabricmc.fabric.impl.permission;

import com.google.common.collect.Sets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.permission.v1.MutablePermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.server.permissions.PermissionLevel;
import org.jspecify.annotations.Nullable;

public record OverriddenPermissionContext(PermissionContext context, Map<PermissionContext.Key<?>, Object> overrides) implements MutablePermissionContext {
   public OverriddenPermissionContext(PermissionContext context) {
      this(context, new HashMap<>());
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
   public UUID uuid() {
      return this.context.uuid();
   }

   @Override
   public PermissionContext.Type type() {
      return this.context.type();
   }

   @Override
   public <T> @Nullable T get(PermissionContext.Key<T> key) {
      return (T)(this.overrides.containsKey(key) ? this.overrides.get(key) : this.context.get(key));
   }

   @Override
   public PermissionLevel permissionLevel() {
      return this.context.permissionLevel();
   }

   @Override
   public Set<PermissionContext.Key<?>> keys() {
      return Sets.union(this.overrides.keySet(), this.context.keys());
   }
}
