package team.creative.creativecore.client.gui.control.collection;

import team.creative.creativecore.client.gui.control.parent.GuiClientScrollY;
import team.creative.creativecore.common.gui.control.collection.GuiListBoxBase;

public class GuiClientListBoxBase<T extends GuiListBoxBase> extends GuiClientScrollY<T> implements GuiListBoxBase.GuiListBoxBaseDist {
   public GuiClientListBoxBase(T control) {
      super(control);
   }

   @Override
   public void flowY(int width, int height, int preferred) {
      this.cachedHeight = height;
      super.flowY(width, height, preferred);
   }

   @Override
   public void reflowInternal() {
      if (this.control.hasGui()) {
         super.flowX(this.rect.getContentWidth(), this.preferredWidth(this.rect.getContentWidth()));
         super.flowY(this.rect.getContentWidth(), this.cachedHeight, this.preferredHeight(this.rect.getContentWidth(), this.cachedHeight));
      }
   }
}
