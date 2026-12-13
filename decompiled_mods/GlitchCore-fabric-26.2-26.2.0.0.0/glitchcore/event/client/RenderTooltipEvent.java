package glitchcore.event.client;

import glitchcore.event.Event;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;

public class RenderTooltipEvent extends Event {
   private final ItemStack stack;
   private final GuiGraphicsExtractor graphics;
   private final int x;
   private final int y;
   private final int screenWidth;
   private final int screenHeight;
   private final List<ClientTooltipComponent> components;
   private final ClientTooltipPositioner positioner;

   public RenderTooltipEvent(
      ItemStack stack,
      GuiGraphicsExtractor graphics,
      int x,
      int y,
      int screenWidth,
      int screenHeight,
      List<ClientTooltipComponent> components,
      ClientTooltipPositioner positioner
   ) {
      this.stack = stack;
      this.graphics = graphics;
      this.x = x;
      this.y = y;
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
      this.components = components;
      this.positioner = positioner;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getScreenWidth() {
      return this.screenWidth;
   }

   public int getScreenHeight() {
      return this.screenHeight;
   }

   public List<ClientTooltipComponent> getComponents() {
      return this.components;
   }

   public ClientTooltipPositioner getPositioner() {
      return this.positioner;
   }
}
