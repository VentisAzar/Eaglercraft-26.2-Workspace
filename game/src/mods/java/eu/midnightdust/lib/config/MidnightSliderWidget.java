package eu.midnightdust.lib.config;

import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public class MidnightSliderWidget extends AbstractSliderButton {
   private final Consumer<Double> applyValue;
   private final Function<Double, Component> updateMessage;

   public MidnightSliderWidget(int x, int y, int width, int height, Component text, double value, EntryInfo info) {
      this(x, y, width, height, value, getApplyValue(info), v -> Component.nullToEmpty(info.tempValue));
   }

   private static Consumer<Double> getApplyValue(EntryInfo info) {
      MidnightConfig.Entry e = info.entry;
      if (info.dataType == int.class) {
         return d -> info.setValue(Double.valueOf(e.min() + d * (e.max() - e.min())).intValue());
      } else if (info.dataType == double.class) {
         return d -> info.setValue((double)Math.round((e.min() + d * (e.max() - e.min())) * e.precision()) / e.precision());
      } else {
         return info.dataType == float.class
            ? d -> info.setValue((float)Math.round((e.min() + d * (e.max() - e.min())) * e.precision()) / e.precision())
            : d -> {};
      }
   }

   public MidnightSliderWidget(int x, int y, int width, int height, double value, Consumer<Double> applyValue, Function<Double, Component> updateMessage) {
      super(x, y, width, height, updateMessage.apply(value), value);
      this.applyValue = applyValue;
      this.updateMessage = updateMessage;
   }

   public void updateMessage() {
      this.setMessage(this.updateMessage.apply(this.value));
   }

   public void applyValue() {
      this.applyValue.accept(this.value);
   }
}
