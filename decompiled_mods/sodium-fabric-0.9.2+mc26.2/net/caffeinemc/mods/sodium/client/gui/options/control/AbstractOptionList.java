package net.caffeinemc.mods.sodium.client.gui.options.control;

import java.util.ArrayList;
import java.util.List;
import net.caffeinemc.mods.sodium.client.util.Dim2i;

public abstract class AbstractOptionList extends AbstractScrollable {
   protected final List<ControlElement> controls = new ArrayList<>();

   protected AbstractOptionList(Dim2i dim) {
      super(dim);
   }

   public List<ControlElement> getControls() {
      return this.controls;
   }
}
