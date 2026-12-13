package net.fabricmc.fabric.impl.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Networking implements ModInitializer {
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-menu-api-v1/server");
   public static final Identifier OPEN_ID = Identifier.fromNamespaceAndPath("fabric-menu-api-v1", "open_screen");
   public static final Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> CODEC_BY_ID = new HashMap<>();

   public static <D> void sendOpenPacket(ServerPlayer player, ExtendedMenuProvider<D> factory, AbstractContainerMenu menu, int containerId) {
      Objects.requireNonNull(player, "player is null");
      Objects.requireNonNull(factory, "factory is null");
      Objects.requireNonNull(menu, "menu is null");
      Identifier typeId = BuiltInRegistries.MENU.getKey(menu.getType());
      if (typeId == null) {
         LOGGER.warn("Trying to open unregistered menu {}", menu);
      } else {
         StreamCodec<RegistryFriendlyByteBuf, D> codec = Objects.requireNonNull(
            (StreamCodec<RegistryFriendlyByteBuf, D>)CODEC_BY_ID.get(typeId), () -> "Codec for " + typeId + " is not registered!"
         );
         D data = factory.getScreenOpeningData(player);
         ServerPlayNetworking.send(player, new Networking.OpenScreenPayload(typeId, containerId, factory.getDisplayName(), codec, data));
      }
   }

   public void onInitialize() {
      PayloadTypeRegistry.clientboundPlay().register(Networking.OpenScreenPayload.ID, Networking.OpenScreenPayload.CODEC);
      forEachEntry(BuiltInRegistries.MENU, (type, id) -> {
         if (type instanceof ExtendedMenuType<?, ?> extended) {
            CODEC_BY_ID.put(id, extended.getStreamCodec());
         }
      });
   }

   private static <T> void forEachEntry(Registry<T> registry, BiConsumer<T, Identifier> consumer) {
      for (T type : registry) {
         consumer.accept(type, registry.getKey(type));
      }

      RegistryEntryAddedCallback.event(registry).register((RegistryEntryAddedCallback)(rawId, id, typex) -> consumer.accept((T)typex, id));
   }

   public record OpenScreenPayload<D>(Identifier identifier, int containerId, Component title, StreamCodec<RegistryFriendlyByteBuf, D> innerCodec, D data)
      implements CustomPacketPayload {
      public static final StreamCodec<RegistryFriendlyByteBuf, Networking.OpenScreenPayload<?>> CODEC = CustomPacketPayload.codec(
         Networking.OpenScreenPayload::write, Networking.OpenScreenPayload::fromBuf
      );
      public static final Type<Networking.OpenScreenPayload<?>> ID = new Type(Networking.OPEN_ID);

      private static <D> Networking.OpenScreenPayload<D> fromBuf(RegistryFriendlyByteBuf buf) {
         Identifier id = buf.readIdentifier();
         StreamCodec<RegistryFriendlyByteBuf, D> codec = (StreamCodec<RegistryFriendlyByteBuf, D>)Networking.CODEC_BY_ID.get(id);
         return new Networking.OpenScreenPayload<>(
            id, buf.readByte(), (Component)ComponentSerialization.STREAM_CODEC.decode(buf), codec, (D)(codec == null ? null : codec.decode(buf))
         );
      }

      private void write(RegistryFriendlyByteBuf buf) {
         buf.writeIdentifier(this.identifier);
         buf.writeByte(this.containerId);
         ComponentSerialization.STREAM_CODEC.encode(buf, this.title);
         this.innerCodec.encode(buf, this.data);
      }

      public Type<? extends CustomPacketPayload> type() {
         return ID;
      }
   }
}
