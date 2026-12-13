package dev.architectury.registry.menu.fabric;

import dev.architectury.registry.menu.ExtendedMenuProvider;
import dev.architectury.registry.menu.MenuRegistry;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.function.Function;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class MenuRegistryImpl {
   public static void openExtendedMenu(ServerPlayer player, final ExtendedMenuProvider provider) {
      player.openMenu(new net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<byte[]>() {
         public byte[] getScreenOpeningData(ServerPlayer player) {
            FriendlyByteBuf buf = FriendlyByteBufs.create();
            provider.saveExtraData(buf);
            byte[] bytes = ByteBufUtil.getBytes(buf);
            buf.release();
            return bytes;
         }

         public Component getDisplayName() {
            return provider.getDisplayName();
         }

         @Nullable
         public AbstractContainerMenu createMenu(int i, Inventory inventory, Player playerx) {
            return provider.createMenu(i, inventory, playerx);
         }
      });
   }

   public static <T extends AbstractContainerMenu> MenuType<T> ofExtended(MenuRegistry.ExtendedMenuTypeFactory<T> factory) {
      return new ExtendedMenuType((syncId, inventory, data) -> {
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
         T menu = factory.create(syncId, inventory, buf);
         buf.release();
         return menu;
      }, ByteBufCodecs.BYTE_ARRAY.mapStream(Function.identity()));
   }
}
