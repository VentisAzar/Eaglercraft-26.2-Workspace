package com.terraformersmc.modmenu.gui.widget.entries;

import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.ModSearch;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ParentEntry extends ModListEntry {
   private static final Identifier PARENT_MOD_TEXTURE = Identifier.fromNamespaceAndPath("modmenu", "textures/gui/parent_mod.png");
   protected List<Mod> children;
   protected ModListWidget list;
   protected boolean hoveringIcon = false;

   public ParentEntry(Mod parent, List<Mod> children, ModListWidget list) {
      super(parent, list);
      this.children = children;
      this.list = list;
   }

   @Override
   public void extractContent(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, boolean isSelected, float delta) {
      super.extractContent(drawContext, mouseX, mouseY, isSelected, delta);
      Font font = this.client.font;
      int x = this.getContentX() - 2;
      int y = this.getContentY() + this.getYOffset();
      int childrenBadgeHeight = 9;
      int childrenBadgeWidth = 9;
      int shownChildren = ModSearch.search(this.list.getParent(), this.list.getParent().getSearchInput(), this.getChildren()).size();
      Component str = shownChildren == this.children.size()
         ? Component.literal(String.valueOf(shownChildren))
         : Component.literal(shownChildren + "/" + this.children.size());
      int childrenWidth = font.width(str) - 1;
      if (childrenBadgeWidth < childrenWidth + 4) {
         childrenBadgeWidth = childrenWidth + 4;
      }

      int iconSize = ModMenuConfig.COMPACT_LIST.getValue() ? 19 : 32;
      int childrenBadgeX = x + iconSize - childrenBadgeWidth;
      int childrenBadgeY = y + iconSize - childrenBadgeHeight;
      int childrenOutlineColor = -15698860;
      int childrenFillColor = -16172759;
      drawContext.fill(childrenBadgeX + 1, childrenBadgeY, childrenBadgeX + childrenBadgeWidth - 1, childrenBadgeY + 1, childrenOutlineColor);
      drawContext.fill(childrenBadgeX, childrenBadgeY + 1, childrenBadgeX + 1, childrenBadgeY + childrenBadgeHeight - 1, childrenOutlineColor);
      drawContext.fill(
         childrenBadgeX + childrenBadgeWidth - 1,
         childrenBadgeY + 1,
         childrenBadgeX + childrenBadgeWidth,
         childrenBadgeY + childrenBadgeHeight - 1,
         childrenOutlineColor
      );
      drawContext.fill(
         childrenBadgeX + 1, childrenBadgeY + 1, childrenBadgeX + childrenBadgeWidth - 1, childrenBadgeY + childrenBadgeHeight - 1, childrenFillColor
      );
      drawContext.fill(
         childrenBadgeX + 1,
         childrenBadgeY + childrenBadgeHeight - 1,
         childrenBadgeX + childrenBadgeWidth - 1,
         childrenBadgeY + childrenBadgeHeight,
         childrenOutlineColor
      );
      drawContext.text(
         font, str.getVisualOrderText(), (int)(childrenBadgeX + childrenBadgeWidth / 2.0F - childrenWidth / 2.0F), childrenBadgeY + 1, -3487030, false
      );
      this.hoveringIcon = mouseX >= x - 1 && mouseX <= x - 1 + iconSize && mouseY >= y - 1 && mouseY <= y - 1 + iconSize;
      if (this.isMouseOver(mouseX, mouseY)) {
         drawContext.fill(x, y, x + iconSize, y + iconSize, -1601138544);
         int xOffset = this.list.getParent().showModChildren.contains(this.getMod().getId()) ? iconSize : 0;
         int yOffset = this.hoveringIcon ? iconSize : 0;
         drawContext.blit(
            RenderPipelines.GUI_TEXTURED,
            PARENT_MOD_TEXTURE,
            x,
            y,
            xOffset,
            yOffset,
            iconSize + xOffset,
            iconSize + yOffset,
            ModMenuConfig.COMPACT_LIST.getValue() ? 152 : 256,
            ModMenuConfig.COMPACT_LIST.getValue() ? 152 : 256,
            -1
         );
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
      int iconSize = ModMenuConfig.COMPACT_LIST.getValue() ? 19 : 32;
      boolean quickConfigure = ModMenuConfig.QUICK_CONFIGURE.getValue();
      if (click.x() - this.list.getRowLeft() <= iconSize) {
         this.toggleChildren();
         return true;
      } else if (!quickConfigure && Util.getMillis() - this.sinceLastClick < 250L) {
         this.toggleChildren();
         return true;
      } else {
         return super.mouseClicked(click, doubleClick);
      }
   }

   private void toggleChildren() {
      String id = this.getMod().getId();
      if (this.list.getParent().showModChildren.contains(id)) {
         this.list.getParent().showModChildren.remove(id);
      } else {
         this.list.getParent().showModChildren.add(id);
      }

      this.list.filter(this.list.getParent().getSearchInput(), false, false);
   }

   public boolean keyPressed(KeyEvent input) {
      String modId = this.getMod().getId();
      if (input.isSelection()) {
         if (this.list.getParent().showModChildren.contains(modId)) {
            this.list.getParent().showModChildren.remove(modId);
         } else {
            this.list.getParent().showModChildren.add(modId);
         }

         this.list.filter(this.list.getParent().getSearchInput(), false);
         return true;
      } else if (input.isLeft()) {
         if (this.list.getParent().showModChildren.contains(modId)) {
            this.list.getParent().showModChildren.remove(modId);
            this.list.filter(this.list.getParent().getSearchInput(), false);
         }

         return true;
      } else if (input.isRight()) {
         if (!this.list.getParent().showModChildren.contains(modId)) {
            this.list.getParent().showModChildren.add(modId);
            this.list.filter(this.list.getParent().getSearchInput(), false);
            return true;
         } else {
            return this.list.keyPressed(new KeyEvent(264, 0, 0));
         }
      } else {
         return super.keyPressed(input);
      }
   }

   public void setChildren(List<Mod> children) {
      this.children = children;
   }

   public void addChildren(List<Mod> children) {
      this.children.addAll(children);
   }

   public void addChildren(Mod... children) {
      this.children.addAll(Arrays.asList(children));
   }

   public List<Mod> getChildren() {
      return this.children;
   }

   public boolean isMouseOver(double double_1, double double_2) {
      return Objects.equals(this.list.getEntryAtPos(double_1, double_2), this);
   }
}
