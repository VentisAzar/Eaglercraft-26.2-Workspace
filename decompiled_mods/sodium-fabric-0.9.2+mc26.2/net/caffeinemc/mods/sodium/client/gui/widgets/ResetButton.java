package net.caffeinemc.mods.sodium.client.gui.widgets;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class ResetButton extends AbstractWidget {
   private static final Identifier ICON = Identifier.fromNamespaceAndPath("sodium", "textures/gui/reset_button.png");
   private static final int ICON_SIZE = 10;
   private static final int COLOR = -29648;
   private final AbstractWidget parent;
   private final Runnable action;

   public ResetButton(AbstractWidget parent, Runnable action) {
      super(new Dim2i(0, 0, 20, 0));
      this.parent = parent;
      this.action = action;
   }

   public static boolean isShiftHeld() {
      return Minecraft.getInstance().hasShiftDown();
   }

   public boolean isActive() {
      return this.parent.isHovered() && isShiftHeld();
   }

   @Override
   public int getX() {
      return this.parent.getLimitX() - this.getWidth();
   }

   @Override
   public int getY() {
      return this.parent.getY();
   }

   @Override
   public int getHeight() {
      return this.parent.getHeight();
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.isActive()) {
         int x = this.getCenterX() - 5;
         int y = this.getCenterY() - 5;
         graphics.blit(RenderPipelines.GUI_TEXTURED, ICON, x, y, 0.0F, 0.0F, 10, 10, 10, 10, -29648);
         graphics.requestCursor(CursorTypes.POINTING_HAND);
      }
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (isShiftHeld() && event.button() == 0) {
         if (this.parent.isMouseOver(event.x(), event.y()) && this.isMouseOver(event.x(), event.y())) {
            this.action.run();
            this.playClickSound();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
      return null;
   }
}
