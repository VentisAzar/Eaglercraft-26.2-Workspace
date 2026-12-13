package team.creative.creativecore.client.gui.integration;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import team.creative.creativecore.client.gui.GuiClientLayer;
import team.creative.creativecore.client.gui.IGuiClientIntegratedParent;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.IScaleableGuiScreen;
import team.creative.creativecore.common.gui.integration.ContainerIntegration;
import team.creative.creativecore.common.gui.integration.IGuiIntegratedParent;
import team.creative.creativecore.common.gui.manager.GuiManager;
import team.creative.creativecore.common.gui.manager.GuiManagerDist;
import team.creative.creativecore.common.network.CreativePacket;

public class ContainerScreenIntegration extends AbstractContainerScreen<ContainerIntegration> implements IScaleableGuiScreen, IGuiClientIntegratedParent {
   protected ScreenEventListener listener = new ScreenEventListener((IGuiIntegratedParent)this.getMenu(), this);

   public ContainerScreenIntegration(ContainerIntegration screenContainer, Inventory inv) {
      super(screenContainer, inv, Component.literal("gui-api"));
      screenContainer.setScreen(this);
   }

   protected void init() {
      this.addWidget(this.listener);
   }

   protected void rebuildWidgets() {
      super.rebuildWidgets();

      for (GuiLayer layer : ((ContainerIntegration)this.getMenu()).getLayers()) {
         layer.reflow();
      }
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      return this.getFocused() != null && this.isDragging() && event.button() == 0 && this.getFocused().mouseDragged(event, dragX, dragY);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
      IGuiClientIntegratedParent.render((IGuiIntegratedParent)this.getMenu(), graphics, this, this.listener, mouseX, mouseY);
      int minX = Integer.MAX_VALUE;
      int minY = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int maxY = Integer.MIN_VALUE;

      for (GuiLayer layer : ((ContainerIntegration)this.getMenu()).getLayers()) {
         GuiClientLayer c = (GuiClientLayer)layer.dist();
         int offsetX = (this.width - c.getWidth()) / 2;
         int offsetY = (this.height - c.getHeight()) / 2;
         minX = Math.min(minX, offsetX + c.rect.getX());
         minY = Math.min(minY, offsetY + c.rect.getY());
         maxX = Math.max(maxX, offsetX + c.rect.getRight());
         maxY = Math.max(maxY, offsetY + c.rect.getBottom());
      }

      this.leftPos = minX;
      this.topPos = minY;
   }

   @Override
   public void clientTick() {
      for (GuiLayer layer : ((ContainerIntegration)this.getMenu()).getLayers()) {
         layer.tick();
      }
   }

   @Override
   public int getWidth() {
      int width = 0;

      for (GuiLayer layer : ((ContainerIntegration)this.getMenu()).getLayers()) {
         width = Math.max(width, ((GuiClientLayer)layer.dist()).getWidth());
      }

      return width;
   }

   @Override
   public int getHeight() {
      int height = 0;

      for (GuiLayer layer : ((ContainerIntegration)this.getMenu()).getLayers()) {
         height = Math.max(height, ((GuiClientLayer)layer.dist()).getHeight());
      }

      return height;
   }

   public void mouseMoved(double x, double y) {
      this.listener.mouseMoved(x, y);
   }

   public boolean keyPressed(KeyEvent event) {
      return this.listener.keyPressed(event) ? true : super.keyPressed(event);
   }

   public boolean keyReleased(KeyEvent event) {
      return this.listener.keyReleased(event) ? true : super.keyReleased(event);
   }

   public boolean charTyped(CharacterEvent event) {
      return this.listener.charTyped(event) ? true : super.charTyped(event);
   }

   @Override
   public Provider provider() {
      return ((ContainerIntegration)this.menu).provider();
   }

   @Override
   public List<GuiLayer> getLayers() {
      return ((ContainerIntegration)this.menu).getLayers();
   }

   @Override
   public GuiLayer getTopLayer() {
      return ((ContainerIntegration)this.menu).getTopLayer();
   }

   @Override
   public void openLayer(GuiLayer layer) {
      ((ContainerIntegration)this.menu).openLayer(layer);
   }

   @Override
   public void closeLayer(int layer) {
      ((ContainerIntegration)this.menu).closeLayer(layer);
   }

   @Override
   public void send(CreativePacket message) {
      ((ContainerIntegration)this.menu).send(message);
   }

   @Override
   public boolean isContainer() {
      return ((ContainerIntegration)this.menu).isContainer();
   }

   @Override
   public boolean isClient() {
      return ((ContainerIntegration)this.menu).isClient();
   }

   @Override
   public Player getPlayer() {
      return ((ContainerIntegration)this.menu).getPlayer();
   }

   @Override
   public void closeTopLayer() {
      ((ContainerIntegration)this.menu).closeTopLayer();
   }

   @Override
   public void closeLayer(GuiLayer layer) {
      ((ContainerIntegration)this.menu).closeLayer(layer);
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      return ((ContainerIntegration)this.menu).createDist(control);
   }

   @Override
   public <T extends GuiManagerDist> T createDist(GuiManager<T> manager) {
      return ((ContainerIntegration)this.menu).createDist(manager);
   }
}
