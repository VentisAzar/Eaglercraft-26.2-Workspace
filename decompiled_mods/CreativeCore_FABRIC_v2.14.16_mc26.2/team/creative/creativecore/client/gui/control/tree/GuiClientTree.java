package team.creative.creativecore.client.gui.control.tree;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonInfo;
import org.joml.Matrix3x2fStack;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.client.gui.GuiControlRect;
import team.creative.creativecore.client.gui.control.parent.GuiClientScrollXY;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.control.tree.GuiTree;
import team.creative.creativecore.common.gui.control.tree.GuiTreeDragPosition;
import team.creative.creativecore.common.gui.control.tree.GuiTreeItem;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.display.DisplayColor;
import team.creative.creativecore.common.gui.style.display.StyleDisplay;
import team.creative.creativecore.common.util.math.geo.Rect;
import team.creative.creativecore.common.util.mc.ColorUtils;

public class GuiClientTree<T extends GuiTree> extends GuiClientScrollXY<T> implements GuiTree.GuiTreeDist {
   private static final int LEVEL_SPACING = 10;
   protected StyleDisplay line = new DisplayColor(-1);
   protected StyleDisplay dragLine = new DisplayColor(-16777216);
   protected StyleDisplay dragHover = new DisplayColor(ColorUtils.rgb(200, 150, 0));
   private int lastWidth;
   private int lastHeight;
   private int lineThickness;
   private int halfLineThickness;
   private boolean orderStrict = false;
   private GuiTreeItem dragged = null;
   private GuiTreeDragPosition lastDragPosition = null;

   public GuiClientTree(T control) {
      super(control);
   }

   @Override
   public void setKeepOrder(boolean keep) {
      this.orderStrict = keep;
   }

   @Override
   public boolean keepOrder() {
      return this.orderStrict;
   }

   @Override
   public void reflowTree() {
      if (this.lastWidth != 0) {
         this.flowX(this.lastWidth, this.preferredWidth(this.lastWidth));
         this.flowY(this.lastWidth, this.lastHeight, this.preferredHeight(this.lastWidth, this.lastHeight));
      }
   }

   @Override
   public void setLineThickness(int thickness) {
      this.lineThickness = thickness;
      this.halfLineThickness = thickness / 2;
   }

   protected int offsetByLevel(int level) {
      return this.control.isRootVisible() ? 10 * level : 10 * (level - 1);
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      int width = 0;

      for (GuiClientControl control : this.controls()) {
         if (control.control instanceof GuiTreeItem item) {
            width = Math.max(width, this.offsetByLevel(item.getLevel()) + 1 + control.rect.getPreferredWidth(availableWidth));
         } else {
            width = Math.max(width, control.rect.getPreferredWidth(availableWidth));
         }
      }

      return width;
   }

   @Override
   public void flowX(int width, int preferred) {
      super.flowX(width, preferred);

      for (GuiClientControl control : this.controls()) {
         if (control.control instanceof GuiTreeItem item) {
            control.rect.setX(this.offsetByLevel(item.getLevel()) + 1);
         }
      }

      this.updateWidth();
      this.lastWidth = width;
   }

   @Override
   public void flowY(int width, int height, int preferred) {
      super.flowY(width, height, preferred);
      this.lastHeight = height;
   }

   @Override
   protected void renderContent(
      GuiGraphicsExtractor graphics, ControlFormatting formatting, int borderWidth, Rect controlRect, Rect realRect, double scale, int mouseX, int mouseY
   ) {
      Matrix3x2fStack pose = graphics.pose();
      if (this.control.isDragged()) {
         pose.pushMatrix();
         pose.translate((float)(this.getContentOffset() + this.getOffsetX()), (float)(this.getContentOffset() + this.getOffsetY()));
         this.lastDragPosition = this.calculatePosition(
            (int)(mouseX - realRect.minX - this.getContentOffset()), (int)(mouseY - realRect.minY - this.getContentOffset())
         );
         if (this.lastDragPosition != null) {
            GuiControlRect rect = ((GuiClientControl)this.lastDragPosition.item().dist()).rect;
            if (this.lastDragPosition.position() == GuiTreeDragPosition.ItemPosition.IN) {
               this.dragHover.render(graphics, rect);
            } else {
               int thickness = 1;
               int width = rect.getWidth();
               int minY;
               if (this.lastDragPosition.position() == GuiTreeDragPosition.ItemPosition.ABOVE) {
                  minY = rect.getY() - thickness - 1;
                  if (this.lastDragPosition.above() != null) {
                     width = Math.max(width, rect.getWidth());
                  }
               } else {
                  minY = rect.getBottom() + 1;
               }

               if (this.lastDragPosition.above() != null) {
                  this.dragLine.render(graphics, rect.getX() - thickness, minY - thickness, thickness, thickness * 3);
                  this.dragLine.render(graphics, rect.getX() + width, minY - thickness, thickness, thickness * 3);
               } else if (this.lastDragPosition.position() == GuiTreeDragPosition.ItemPosition.ABOVE) {
                  this.dragLine.render(graphics, rect.getX() - thickness, minY, thickness, thickness * 2);
                  this.dragLine.render(graphics, rect.getX() + width, minY, thickness, thickness * 2);
               } else {
                  this.dragLine.render(graphics, rect.getX() - thickness, minY - thickness, thickness, thickness * 2);
                  this.dragLine.render(graphics, rect.getX() + width, minY - thickness, thickness, thickness * 2);
               }

               this.dragLine.render(graphics, rect.getX(), minY, width, thickness);
            }
         }

         pose.popMatrix();
      } else {
         this.lastDragPosition = null;
      }

      super.renderContent(graphics, formatting, borderWidth, controlRect, realRect, scale, mouseX, mouseY);
      pose.pushMatrix();
      pose.translate((float)this.getOffsetX(), (float)(this.getContentOffset() + this.getOffsetY()));
      List<GuiClientTree<T>.GuiTreeLine> lines = new ArrayList<>();
      int size = -1;
      Iterator var21 = this.controls().iterator();

      while (true) {
         int level;
         int lineY;
         label103:
         while (true) {
            if (!var21.hasNext()) {
               if (size >= 0) {
                  for (int i = size; i > -1; i--) {
                     if (!lines.get(i).invalid) {
                        lines.get(i).render(graphics);
                        lines.get(i).invalid = false;
                     }
                  }
               }

               pose.popMatrix();
               return;
            }

            GuiClientControl control = (GuiClientControl)var21.next();
            if (control.control instanceof GuiTreeItem item) {
               lineY = (control.rect.getY() + control.rect.getBottom()) / 2 + this.halfLineThickness;
               level = item.getLevel() - (this.control.isRootVisible() ? 1 : 2);
               if (level > size) {
                  if (level < 0) {
                     continue;
                  }

                  while (true) {
                     if (level <= size) {
                        break label103;
                     }

                     if (lines.size() > size + 1) {
                        lines.get(level).set(control.rect.getY() - 2, lineY);
                     } else {
                        lines.add(new GuiClientTree.GuiTreeLine(size + 1, control.rect.getY() - 2, lineY));
                     }

                     size++;
                  }
               }

               if (level >= 0) {
                  lines.get(level).y2 = lineY;
               }

               for (int i = size; i > level; i--) {
                  if (!lines.get(i).invalid) {
                     lines.get(i).render(graphics);
                     lines.get(i).invalid = false;
                  }
               }

               size = level;
               break;
            }
         }

         if (level >= 0) {
            this.line.render(graphics, lines.get(level).x + this.lineThickness, lineY - this.lineThickness, 5.0, this.lineThickness);
         }
      }
   }

   private GuiTreeDragPosition createPosition(GuiTreeDragPosition.ItemPosition position, GuiTreeItem item, GuiControl before) {
      return item == this.control.root() && position != GuiTreeDragPosition.ItemPosition.IN
         ? null
         : new GuiTreeDragPosition(position, item, before != null && before instanceof GuiTreeItem item2 && item2.getLevel() == item.getLevel() ? before : null);
   }

   protected GuiTreeDragPosition calculatePosition(int mouseX, int mouseY) {
      GuiControl last = null;
      GuiControl before = null;

      for (GuiClientControl control : this.controls()) {
         if (control.control != this.dragged) {
            if (control.control instanceof GuiTreeItem item) {
               if (control.rect.getY() > mouseY) {
                  return this.createPosition(GuiTreeDragPosition.ItemPosition.ABOVE, item, before);
               }

               if (control.rect.inside(mouseX, mouseY)) {
                  return this.createPosition(GuiTreeDragPosition.ItemPosition.IN, item, before);
               }

               last = control.control;
            }

            before = control.control;
         }
      }

      return last != null ? this.createPosition(GuiTreeDragPosition.ItemPosition.BELOW, (GuiTreeItem)last, null) : null;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (super.mouseClicked(x, y, info)) {
         return true;
      }

      if (this.control.canDeselect()) {
         this.control.select(null);
      }

      return true;
   }

   @Override
   public boolean isDragged() {
      return this.dragged != null;
   }

   @Override
   public void startDrag(GuiTreeItem item) {
      this.dragged = item;
   }

   @Override
   public boolean endDrag() {
      if (this.lastDragPosition != null) {
         this.control.performModication(this.dragged, this.lastDragPosition);
      }

      this.lastDragPosition = null;
      this.dragged = null;
      return true;
   }

   private class GuiTreeLine {
      public final int x;
      public int y;
      public int y2;
      public boolean invalid;

      public GuiTreeLine(int level, int minY, int maxY) {
         this.x = GuiClientTree.this.offsetByLevel(level + (GuiClientTree.this.control.isRootVisible() ? 1 : 2)) - 5;
         this.set(minY, maxY);
      }

      public void set(int minY, int maxY) {
         this.y = minY;
         this.y2 = maxY;
         this.invalid = false;
      }

      public void render(GuiGraphicsExtractor graphics) {
         GuiClientTree.this.line.render(graphics, this.x, this.y, GuiClientTree.this.lineThickness, this.y2 - this.y);
      }
   }
}
