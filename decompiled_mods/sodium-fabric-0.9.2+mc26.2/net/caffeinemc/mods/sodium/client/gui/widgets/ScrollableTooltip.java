package net.caffeinemc.mods.sodium.client.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlElement;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2i;
import org.jspecify.annotations.NonNull;

public class ScrollableTooltip {
   private static final Identifier ARROW_TEXTURE = Identifier.fromNamespaceAndPath("sodium", "textures/gui/tooltip_arrows.png");
   private static final int ARROW_WIDTH = 5;
   private static final int SPRITE_WIDTH = 10;
   private static final int ARROW_HEIGHT = 9;
   private static final int TEXT_HORIZONTAL_PADDING = 4;
   private static final int TEXT_VERTICAL_PADDING = 4;
   private final Font font;
   private ControlElement hoveredElement;
   private ScrollbarWidget scrollbar;
   private final Vector2i contentSize;
   private Dim2i visibleDim;
   private boolean overlayMode;
   private final List<FormattedCharSequence> content;
   private final ScrollableTooltip.TooltipParent parent;
   private Dim2i tooltipArea;
   private final Vector2i reservedArea;

   public ScrollableTooltip(ScrollableTooltip.TooltipParent parent) {
      this.font = Minecraft.getInstance().font;
      this.contentSize = new Vector2i();
      this.content = new ArrayList<>();
      this.reservedArea = new Vector2i();
      this.parent = parent;
   }

   public void setTooltipArea(Dim2i area) {
      this.tooltipArea = area;
   }

   public void onControlHover(ControlElement hovered, int mouseX, int mouseY) {
      if (hovered != null) {
         this.hoveredElement = hovered;
         if (this.scrollbar != null) {
            this.parent.removeWidget(this.scrollbar);
            this.scrollbar = null;
         }

         if (this.positionTooltip(false)) {
            this.positionTooltip(true);
            this.scrollbar = this.parent
               .addRenderableWidget(
                  new ScrollbarWidget(new Dim2i(this.visibleDim.getLimitX() - 7, this.visibleDim.y(), 7, this.visibleDim.height()), false, true)
               );
            this.scrollbar.setScrollbarContext(this.visibleDim.height(), this.contentSize.y());
         }
      } else if (this.hoveredElement != null) {
         this.positionTooltip(this.scrollbar != null);
         if ((
               mouseX < this.hoveredElement.getLimitX()
                  || mouseX >= this.visibleDim.x()
                  || mouseY < this.hoveredElement.getY()
                  || mouseY >= this.hoveredElement.getLimitY()
            )
            && !this.visibleDim.containsCursor(mouseX, mouseY)) {
            this.hoveredElement = null;
            if (this.scrollbar != null) {
               this.parent.removeWidget(this.scrollbar);
               this.scrollbar = null;
            }
         }
      }
   }

   private int getLineHeight() {
      return 9 + 2;
   }

   private int generateTooltipContent(int boxWidth, boolean needsScrolling) {
      int textWidth = boxWidth - 8;
      if (needsScrolling) {
         textWidth -= 7;
      }

      Option option = this.hoveredElement.getOption();
      this.content.clear();
      this.content.addAll(this.font.split(option.getTooltip(), textWidth));
      OptionImpact impact = option.getImpact();
      if (impact != null) {
         MutableComponent impactText = Component.translatable("sodium.options.performance_impact_string", new Object[]{impact.getName()});
         this.content.addAll(this.font.split(impactText.withStyle(ChatFormatting.GRAY), textWidth));
      }

      return this.content.size() * this.getLineHeight() - 2 + 8;
   }

   private boolean positionTooltip(boolean needsScrolling) {
      int defaultBoxWidth = Math.min(this.tooltipArea.getLimitX() - this.tooltipArea.x(), 200);
      int defaultBoxY = this.hoveredElement.getY();
      int defaultBoxX = this.tooltipArea.x();
      int boxWidth = 0;
      int boxX = 0;
      int boxY = 0;
      boolean fixedBoxY = false;
      int boxYCutoff = this.tooltipArea.getLimitY();
      this.overlayMode = defaultBoxWidth < 100;
      if (!this.overlayMode) {
         if (this.hoveredElement.getLimitY() < this.reservedArea.y) {
            boxWidth = defaultBoxWidth;
            boxX = defaultBoxX;
            boxY = defaultBoxY;
            boxYCutoff = this.reservedArea.y;
         } else if (this.tooltipArea.x() < this.reservedArea.x) {
            int availableWidth = this.reservedArea.x - this.tooltipArea.x();
            if (availableWidth >= 100) {
               boxWidth = Math.min(availableWidth, 200);
               boxX = defaultBoxX;
               boxY = defaultBoxY;
            } else {
               this.overlayMode = true;
            }
         } else {
            boxWidth = defaultBoxWidth;
            boxX = defaultBoxX;
            boxY = defaultBoxY;
         }
      }

      if (this.overlayMode) {
         boxWidth = this.hoveredElement.getWidth() - 6;
         boxX = this.hoveredElement.getX() + 3;
         int spaceAbove = this.hoveredElement.getY() - this.tooltipArea.y();
         int spaceBelow = this.tooltipArea.getLimitY() - this.hoveredElement.getLimitY() - 3;
         if (spaceBelow >= spaceAbove) {
            boxY = this.hoveredElement.getLimitY() + 3;
            boxYCutoff = this.tooltipArea.getLimitY() - 3;
            fixedBoxY = true;
         } else {
            boxY = this.hoveredElement.getY() - 3;
            boxYCutoff = this.hoveredElement.getY() - 3;
         }
      }

      int contentHeight = this.generateTooltipContent(boxWidth, needsScrolling);
      int boxYLimit = boxY + contentHeight;
      if (!fixedBoxY) {
         if (boxYLimit > boxYCutoff) {
            boxY -= boxYLimit - boxYCutoff;
         }

         if (boxY < this.tooltipArea.y()) {
            boxY = this.tooltipArea.y();
         }
      }

      this.contentSize.set(boxWidth, contentHeight);
      int maxVisibleHeight = boxYCutoff - boxY;
      int visibleHeight = Math.min(contentHeight, maxVisibleHeight);
      this.visibleDim = new Dim2i(boxX, boxY, boxWidth, visibleHeight);
      return contentHeight > maxVisibleHeight;
   }

   public void render(@NonNull GuiGraphicsExtractor graphics) {
      if (this.hoveredElement != null) {
         if (!this.overlayMode) {
            int arrowX = this.visibleDim.x() - 5;
            int arrowY = this.hoveredElement.getCenterY() - 4;
            arrowY = Math.max(arrowY, this.tooltipArea.y());
            arrowY = Math.min(arrowY + 9, this.tooltipArea.getLimitY()) - 9;
            graphics.nextStratum();
            graphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, arrowX, arrowY, 5.0F, 0.0F, 5, 9, 10, 9, 1073741824);
            graphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, arrowX, arrowY, 0.0F, 0.0F, 5, 9, 10, 9, -1879048192);
         }

         int lineHeight = this.getLineHeight();
         int scrollAmount = 0;
         if (this.scrollbar != null) {
            scrollAmount = this.scrollbar.getScrollAmount();
         }

         int backgroundColor = this.overlayMode ? -369098752 : 1073741824;
         graphics.enableScissor(this.visibleDim.x(), this.visibleDim.y(), this.visibleDim.getLimitX(), this.visibleDim.getLimitY());
         graphics.fill(this.visibleDim.x(), this.visibleDim.y(), this.visibleDim.getLimitX(), this.visibleDim.getLimitY(), backgroundColor);
         graphics.nextStratum();

         for (int i = 0; i < this.content.size(); i++) {
            graphics.text(this.font, this.content.get(i), this.visibleDim.x() + 4, this.visibleDim.y() + 4 + i * lineHeight - scrollAmount, -1);
         }

         graphics.disableScissor();
      }
   }

   public boolean mouseScrolled(double d, double e, double amount) {
      if (this.visibleDim != null && this.visibleDim.containsCursor(d, e) && this.scrollbar != null) {
         this.scrollbar.scroll((int)(-amount * 10.0));
         return true;
      } else {
         return false;
      }
   }

   public void setReservedAreaTopLeftCorner(int x, int y) {
      this.reservedArea.set(x - 3, y - 3);
   }

   public interface TooltipParent {
      <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T var1);

      void removeWidget(GuiEventListener var1);
   }
}
