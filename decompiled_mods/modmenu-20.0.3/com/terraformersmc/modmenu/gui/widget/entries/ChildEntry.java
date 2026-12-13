package com.terraformersmc.modmenu.gui.widget.entries;

import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ChildEntry extends ModListEntry {
   private final boolean bottomChild;
   private final ParentEntry parent;

   public ChildEntry(Mod mod, ParentEntry parent, ModListWidget list, boolean bottomChild) {
      super(mod, list);
      this.bottomChild = bottomChild;
      this.parent = parent;
   }

   @Override
   public void extractContent(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, boolean isSelected, float delta) {
      super.extractContent(drawContext, mouseX, mouseY, isSelected, delta);
      int x = this.getContentX() - 2;
      int y = this.getContentY() + this.getYOffset();
      int rowHeight = this.getContentHeight();
      int color = -6250336;
      drawContext.fill(x, y - 2, x + 1, y + (this.bottomChild ? rowHeight / 2 : rowHeight + 2), color);
      drawContext.fill(x, y + rowHeight / 2, x + 7, y + rowHeight / 2 + 1, color);
   }

   public boolean keyPressed(KeyEvent input) {
      if (input.isLeft()) {
         this.list.setSelected(this.parent);
         this.list.ensureVisible(this.parent);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public int getXOffset() {
      return 13;
   }
}
