package team.creative.creativecore.common.gui.integration;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import team.creative.creativecore.CreativeCore;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.manager.GuiManager;
import team.creative.creativecore.common.gui.manager.GuiManagerDist;
import team.creative.creativecore.common.gui.packet.LayerClosePacket;
import team.creative.creativecore.common.network.CreativePacket;
import team.creative.creativecore.common.util.math.geo.Rect;

public class ContainerIntegration extends AbstractContainerMenu implements IGuiIntegratedParent {
   public static GuiLayer EMPTY_CLIENT;
   public static GuiLayer EMPTY_SERVER = new GuiLayer(false, "empty") {
      @Override
      public void create() {
      }
   };
   private List<GuiLayer> layers = new ArrayList<>();
   private final Player player;
   private IGuiIntegratedParent screen;

   public ContainerIntegration(MenuType<ContainerIntegration> type, int id, Player player, GuiLayer layer) {
      super(type, id);
      this.player = player;
      layer.setParent(this);
      this.layers.add(layer);
   }

   public ContainerIntegration(MenuType<ContainerIntegration> type, int id, Player player) {
      super(type, id);
      this.player = player;
   }

   public void setScreen(IGuiIntegratedParent screen) {
      this.screen = screen;
   }

   public void broadcastChanges() {
      super.broadcastChanges();
      this.tick();
   }

   public void tick() {
      for (GuiLayer layer : this.layers) {
         layer.tick();
      }
   }

   @Override
   public List<GuiLayer> getLayers() {
      return this.layers;
   }

   @Override
   public GuiLayer getTopLayer() {
      if (this.layers.isEmpty()) {
         return this.isClient() ? EMPTY_CLIENT : EMPTY_SERVER;
      } else {
         return this.layers.get(this.layers.size() - 1);
      }
   }

   @Override
   public boolean isContainer() {
      return true;
   }

   public void removed(Player playerIn) {
      super.removed(playerIn);

      for (GuiLayer layer : this.layers) {
         layer.closed();
      }
   }

   public boolean stillValid(Player playerIn) {
      return true;
   }

   @Override
   public Player getPlayer() {
      return this.player;
   }

   @Override
   public boolean isClient() {
      return this.player.level().isClientSide();
   }

   @Override
   public void openLayer(GuiLayer layer) {
      layer.setParent(this);
      this.layers.add(layer);
      layer.init();
   }

   @Override
   public void closeTopLayer() {
      int index = this.layers.size() - 1;
      if (index != -1) {
         this.closeLayer(index);
      }
   }

   @Override
   public void closeLayer(GuiLayer layer) {
      int index = this.layers.indexOf(layer);
      if (index != -1) {
         this.closeLayer(index);
      }
   }

   @Override
   public void closeLayer(int layer) {
      for (int i = layer; i < this.layers.size(); i++) {
         this.layers.get(i).closed();
      }

      this.send(new LayerClosePacket(layer));
      this.layers = this.layers.subList(0, layer);
      if (this.layers.isEmpty()) {
         if (this.isClient()) {
            Minecraft.getInstance().gui.setScreen(null);
         } else {
            ((ServerPlayer)this.player).closeContainer();
         }
      } else {
         this.getTopLayer().becameTopLayer();
      }
   }

   @Override
   public void send(CreativePacket packet) {
      if (this.isClient()) {
         CreativeCore.NETWORK.sendToServer(packet);
      } else {
         CreativeCore.NETWORK.sendToClient(packet, (ServerPlayer)this.player);
      }
   }

   public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
      return null;
   }

   @Override
   public Provider provider() {
      return this.player.registryAccess();
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      return (this.isClient() ? GuiLayer.CLIENT : GuiLayer.SERVER).createDist(control);
   }

   @Override
   public <T extends GuiManagerDist> T createDist(GuiManager<T> manager) {
      return (this.isClient() ? GuiLayer.CLIENT : GuiLayer.SERVER).createDist(manager);
   }

   @Override
   public Rect toScreenRect(GuiControl control, Rect rect) {
      if (this.screen != null) {
         return this.screen.toScreenRect(control, rect);
      } else {
         throw new UnsupportedOperationException();
      }
   }
}
