package net.fabricmc.fabric.api.networking.v1.context;

import com.mojang.authlib.GameProfile;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.impl.networking.context.PacketContextImpl;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface PacketContext {
   PacketContext.ReadKey<MinecraftServer> SERVER_INSTANCE = PacketContextImpl.SERVER_INSTANCE;
   PacketContext.ReadKey<RegistryAccess> REGISTRY_ACCESS = PacketContextImpl.REGISTRY_ACCESS;
   PacketContext.ReadKey<GameProfile> GAME_PROFILE = PacketContextImpl.GAME_PROFILE;
   PacketContext.ReadKey<@NonNull Connection> CONNECTION = PacketContextImpl.CONNECTION;

   <T> @Nullable T get(PacketContext.ReadKey<T> var1);

   default <T> T orElseThrow(PacketContext.ReadKey<T> key) {
      return Objects.requireNonNull(this.get(key), () -> "Packet Context is missing the '" + ((PacketContextImpl.KeyImpl)key).key() + "' value!");
   }

   default <T> T orElse(PacketContext.ReadKey<T> key, T defaultValue) {
      return Objects.requireNonNullElse(this.get(key), defaultValue);
   }

   <T> void set(PacketContext.Key<T> var1, @Nullable T var2);

   static @Nullable PacketContext get() {
      return PacketContextImpl.VALUE.isBound() ? PacketContextImpl.VALUE.get() : null;
   }

   static PacketContext orElseThrow() {
      PacketContext ctx = PacketContextImpl.VALUE.orElseThrow(() -> new RuntimeException("PacketContext is required, but it wasn't set up!"));
      if (ctx == null) {
         throw new RuntimeException("PacketContext is required, but it was disabled!");
      } else {
         return ctx;
      }
   }

   static void runWithContext(PacketContextProvider provider, Runnable runnable) {
      ScopedValue.where(PacketContextImpl.VALUE, provider.getPacketContext()).run(runnable);
   }

   static <T> T supplyWithContext(PacketContextProvider provider, Supplier<T> supplier) {
      return ScopedValue.where(PacketContextImpl.VALUE, provider.getPacketContext()).call(supplier::get);
   }

   static void runWithoutContext(Runnable runnable) {
      if (PacketContextImpl.VALUE.isBound()) {
         ScopedValue.where(PacketContextImpl.VALUE, null).run(runnable);
      } else {
         runnable.run();
      }
   }

   static <T> T supplyWithoutContext(Supplier<T> supplier) {
      return PacketContextImpl.VALUE.isBound() ? ScopedValue.where(PacketContextImpl.VALUE, null).call(supplier::get) : supplier.get();
   }

   static <T> PacketContext.Key<T> key(Identifier key) {
      return new PacketContextImpl.KeyImpl<>(key);
   }

   @NonExtendable
   interface Key<T> extends PacketContext.ReadKey<T> {
   }

   @NonExtendable
   interface ReadKey<T> {
   }
}
