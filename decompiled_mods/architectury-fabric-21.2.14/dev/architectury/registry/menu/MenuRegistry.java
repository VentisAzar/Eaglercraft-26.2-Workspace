package dev.architectury.registry.menu;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.menu.fabric.MenuRegistryImpl;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public final class MenuRegistry {
   private MenuRegistry() {
   }

   public static void openExtendedMenu(ServerPlayer player, final MenuProvider provider, final Consumer<FriendlyByteBuf> bufWriter) {
      openExtendedMenu(player, new ExtendedMenuProvider() {
         @Override
         public void saveExtraData(FriendlyByteBuf buf) {
            bufWriter.accept(buf);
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

   @ExpectPlatform
   @Transformed
   public static void openExtendedMenu(ServerPlayer player, ExtendedMenuProvider provider) {
      MenuRegistryImpl.openExtendedMenu(player, provider);
   }

   public static void openMenu(ServerPlayer player, MenuProvider provider) {
      player.openMenu(provider);
   }

   @ExpectPlatform
   @Transformed
   public static <T extends AbstractContainerMenu> MenuType<T> ofExtended(MenuRegistry.ExtendedMenuTypeFactory<T> factory) {
      return MenuRegistryImpl.ofExtended(factory);
   }

   @FunctionalInterface
   public interface ExtendedMenuTypeFactory<T extends AbstractContainerMenu> {
      T create(int var1, Inventory var2, FriendlyByteBuf var3);
   }
}
