package net.fabricmc.fabric.impl.permission;

import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public record PermissionNodeImpl<T>(Identifier key, Codec<T> codec, Predicate<Object> castPredicate) implements PermissionNode<T> {
   public static final Predicate<Object> BOOLEAN = o -> o.getClass() == Boolean.class;
   public static final Predicate<Object> INTEGER = o -> o.getClass() == Integer.class;
   public static final Predicate<Object> STRING = o -> o.getClass() == String.class;

   @Override
   public @Nullable T cast(@Nullable Object value) {
      if (value == null) {
         return null;
      } else if (this.castPredicate.test(value)) {
         return (T)value;
      } else {
         throw new IllegalArgumentException("The provided value is not compatible with this node's type!");
      }
   }
}
