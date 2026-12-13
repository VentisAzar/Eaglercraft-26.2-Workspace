package team.creative.creativecore.common.gui.integration;

import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.event.GuiEvent;
import team.creative.creativecore.common.network.CreativePacket;
import team.creative.creativecore.common.util.math.geo.Rect;

public interface IGuiIntegratedParent extends IGuiParent {
   Provider provider();

   List<GuiLayer> getLayers();

   GuiLayer getTopLayer();

   default boolean isOpen(Class<? extends GuiLayer> clazz) {
      for (GuiLayer layer : this.getLayers()) {
         if (clazz.isInstance(layer)) {
            return true;
         }
      }

      return false;
   }

   @Override
   default void raiseEvent(GuiEvent event) {
   }

   @Override
   default void reflow() {
   }

   void openLayer(GuiLayer var1);

   void closeLayer(int var1);

   @Override
   default boolean isParent(IGuiParent parent) {
      return parent == this;
   }

   @Override
   default boolean hasGui() {
      return true;
   }

   default GuiControl get(String control) {
      for (GuiLayer layer : this.getLayers()) {
         if (control.startsWith(layer.getNestedName())) {
            if (control.equals(layer.getNestedName())) {
               return layer;
            }

            return layer.get(control.substring(layer.getNestedName().length() + 1));
         }
      }

      return null;
   }

   @Override
   default Rect toLayerRect(GuiControl control, Rect rect) {
      return rect;
   }

   @Override
   default IGuiIntegratedParent getIntegratedParent() {
      return this;
   }

   void send(CreativePacket var1);
}
