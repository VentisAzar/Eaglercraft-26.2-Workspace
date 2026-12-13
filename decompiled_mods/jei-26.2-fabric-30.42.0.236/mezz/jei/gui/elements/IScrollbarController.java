package mezz.jei.gui.elements;

public interface IScrollbarController {
   int getVisibleScrollAmount();

   int getHiddenScrollAmount();

   float getScrollOffsetY();

   void setScrollOffsetY(float var1);
}
