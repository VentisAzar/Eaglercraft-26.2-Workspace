package net.fabricmc.fabric.api.permission.v1;

import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.function.Predicate;
import net.fabricmc.fabric.impl.permission.PermissionNodeImpl;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface PermissionNode<T> {
   static PermissionNode<Boolean> of(Identifier key) {
      Objects.requireNonNull(key, "key can't be null!");
      return new PermissionNodeImpl<>(key, Codec.BOOL, PermissionNodeImpl.BOOLEAN);
   }

   static PermissionNode<Boolean> of(String namespace, String path) {
      Objects.requireNonNull(namespace, "namespace can't be null!");
      Objects.requireNonNull(path, "path can't be null!");
      return of(Identifier.fromNamespaceAndPath(namespace, path));
   }

   static PermissionNode<Integer> ofInteger(Identifier key) {
      Objects.requireNonNull(key, "key can't be null!");
      return new PermissionNodeImpl<>(key, Codec.INT, PermissionNodeImpl.INTEGER);
   }

   static PermissionNode<Integer> ofInteger(String namespace, String path) {
      Objects.requireNonNull(namespace, "namespace can't be null!");
      Objects.requireNonNull(path, "path can't be null!");
      return ofInteger(Identifier.fromNamespaceAndPath(namespace, path));
   }

   static PermissionNode<String> ofString(Identifier key) {
      Objects.requireNonNull(key, "key can't be null!");
      return new PermissionNodeImpl<>(key, Codec.STRING, PermissionNodeImpl.STRING);
   }

   static PermissionNode<String> ofString(String namespace, String path) {
      Objects.requireNonNull(namespace, "namespace can't be null!");
      Objects.requireNonNull(path, "path can't be null!");
      return ofString(Identifier.fromNamespaceAndPath(namespace, path));
   }

   static <T> PermissionNode<T> ofCustom(Identifier key, Codec<T> codec, Class<T> checkedClass) {
      Objects.requireNonNull(key, "key can't be null!");
      return new PermissionNodeImpl<>(key, codec, i -> checkedClass.isAssignableFrom(i.getClass()));
   }

   static <T> PermissionNode<T> ofCustom(String namespace, String path, Codec<T> codec, Class<T> checkedClass) {
      Objects.requireNonNull(namespace, "namespace can't be null!");
      Objects.requireNonNull(path, "path can't be null!");
      Objects.requireNonNull(codec, "codec can't be null!");
      Objects.requireNonNull(checkedClass, "checkedClass can't be null!");
      return ofCustom(Identifier.fromNamespaceAndPath(namespace, path), codec, checkedClass);
   }

   static <T> PermissionNode<T> ofCustom(Identifier key, Codec<T> codec, Predicate<Object> castValidator) {
      Objects.requireNonNull(key, "key can't be null!");
      Objects.requireNonNull(codec, "codec can't be null!");
      Objects.requireNonNull(castValidator, "castValidator can't be null!");
      return new PermissionNodeImpl<>(key, codec, castValidator);
   }

   static <T> PermissionNode<T> ofCustom(String namespace, String path, Codec<T> codec, Predicate<Object> castValidator) {
      Objects.requireNonNull(namespace, "namespace can't be null!");
      Objects.requireNonNull(path, "path can't be null!");
      return ofCustom(Identifier.fromNamespaceAndPath(namespace, path), codec, castValidator);
   }

   @Nullable T cast(@Nullable Object var1);

   Identifier key();

   Codec<T> codec();
}
