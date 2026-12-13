package team.creative.creativecore.client.gui.integration;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import team.creative.creativecore.client.gui.GuiClientLayer;
import team.creative.creativecore.client.gui.IGuiClientIntegratedParent;
import team.creative.creativecore.client.gui.registry.GuiClientRegistry;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.IScaleableGuiScreen;
import team.creative.creativecore.common.gui.integration.ContainerIntegration;
import team.creative.creativecore.common.gui.manager.GuiManager;
import team.creative.creativecore.common.gui.manager.GuiManagerDist;
import team.creative.creativecore.common.network.CreativePacket;

public class GuiScreenIntegration extends Screen implements IGuiClientIntegratedParent, IScaleableGuiScreen {
   public final Minecraft mc = Minecraft.getInstance();
   private List<GuiLayer> layers = new ArrayList<>();
   protected ScreenEventListener listener;

   public GuiScreenIntegration(GuiLayer layer) {
      super(Component.literal("gui-api"));
      layer.setParent(this);
      this.layers.add(layer);
      layer.init();
   }

   protected void init() {
      if (this.listener == null) {
         this.listener = new ScreenEventListener(this, this);
      }

      this.addWidget(this.listener);
   }

   protected void rebuildWidgets() {
      super.rebuildWidgets();

      for (GuiLayer layer : this.layers) {
         layer.reflow();
      }
   }

   @Override
   public int getWidth() {
      int width = 0;

      for (GuiLayer layer : this.layers) {
         width = Math.max(width, ((GuiClientLayer)layer.dist()).getWidth());
      }

      return width;
   }

   @Override
   public int getHeight() {
      int height = 0;

      for (GuiLayer layer : this.layers) {
         height = Math.max(height, ((GuiClientLayer)layer.dist()).getHeight());
      }

      return height;
   }

   @Override
   public void clientTick() {
      for (GuiLayer layer : this.layers) {
         layer.tick();
      }
   }

   public void removed() {
      for (GuiLayer layer : this.layers) {
         layer.closed();
      }
   }

   @Override
   public boolean isContainer() {
      return false;
   }

   @Override
   public boolean isClient() {
      return true;
   }

   @Override
   public Player getPlayer() {
      return this.mc.player;
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      IGuiClientIntegratedParent.render(this, graphics, this, this.listener, mouseX, mouseY);
   }

   @Override
   public List<GuiLayer> getLayers() {
      return this.layers;
   }

   @Override
   public GuiLayer getTopLayer() {
      return this.layers.isEmpty() ? ContainerIntegration.EMPTY_CLIENT : this.layers.get(this.layers.size() - 1);
   }

   @Override
   public void openLayer(GuiLayer layer) {
      layer.setParent(this);
      this.layers.add(layer);
      layer.init();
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

      this.layers = this.layers.subList(0, layer);
      if (this.layers.isEmpty()) {
         this.onClose();
      } else {
         this.getTopLayer().becameTopLayer();
      }
   }

   @Override
   public void closeTopLayer() {
      this.closeLayer(this.layers.size() - 1);
   }

   public void mouseMoved(double x, double y) {
      this.listener.mouseMoved(x, y);
   }

   public boolean keyPressed(KeyEvent key) {
      return this.listener.keyPressed(key) ? true : super.keyPressed(key);
   }

   public boolean keyReleased(KeyEvent key) {
      return this.listener.keyReleased(key) ? true : super.keyReleased(key);
   }

   public boolean charTyped(CharacterEvent event) {
      return this.listener.charTyped(event) ? true : super.charTyped(event);
   }

   @Override
   public void send(CreativePacket message) {
   }

   @Override
   public Provider provider() {
      return this.mc.player != null ? this.mc.player.registryAccess() : null;
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      return GuiClientRegistry.create(control);
   }

   @Override
   public <T extends GuiManagerDist> T createDist(GuiManager<T> manager) {
      return (T)GuiClientRegistry.create(manager);
   }
}
