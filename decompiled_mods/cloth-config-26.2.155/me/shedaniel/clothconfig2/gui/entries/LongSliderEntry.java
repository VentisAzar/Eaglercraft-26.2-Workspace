package me.shedaniel.clothconfig2.gui.entries;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.ApiStatus.Internal;

public class LongSliderEntry extends TooltipListEntry<Long> {
   protected LongSliderEntry.Slider sliderWidget;
   protected Button resetButton;
   protected AtomicLong value;
   protected final long orginial;
   private long minimum;
   private long maximum;
   private final Supplier<Long> defaultValue;
   private Function<Long, Component> textGetter = valuex -> Component.literal(String.format("Value: %d", valuex));
   private final List<AbstractWidget> widgets;

   @Deprecated
   @Internal
   public LongSliderEntry(
      Component fieldName, long minimum, long maximum, long value, Consumer<Long> saveConsumer, Component resetButtonKey, Supplier<Long> defaultValue
   ) {
      this(fieldName, minimum, maximum, value, saveConsumer, resetButtonKey, defaultValue, null);
   }

   @Deprecated
   @Internal
   public LongSliderEntry(
      Component fieldName,
      long minimum,
      long maximum,
      long value,
      Consumer<Long> saveConsumer,
      Component resetButtonKey,
      Supplier<Long> defaultValue,
      Supplier<Optional<Component[]>> tooltipSupplier
   ) {
      this(fieldName, minimum, maximum, value, saveConsumer, resetButtonKey, defaultValue, tooltipSupplier, false);
   }

   @Deprecated
   @Internal
   public LongSliderEntry(
      Component fieldName,
      long minimum,
      long maximum,
      long value,
      Consumer<Long> saveConsumer,
      Component resetButtonKey,
      Supplier<Long> defaultValue,
      Supplier<Optional<Component[]>> tooltipSupplier,
      boolean requiresRestart
   ) {
      super(fieldName, tooltipSupplier, requiresRestart);
      this.orginial = value;
      this.defaultValue = defaultValue;
      this.value = new AtomicLong(value);
      this.saveCallback = saveConsumer;
      this.maximum = maximum;
      this.minimum = minimum;
      this.sliderWidget = new LongSliderEntry.Slider(0, 0, 152, 20, ((double)this.value.get() - minimum) / Math.abs(maximum - minimum));
      this.resetButton = Button.builder(resetButtonKey, widget -> this.setValue(defaultValue.get()))
         .bounds(0, 0, Minecraft.getInstance().font.width(resetButtonKey) + 6, 20)
         .build();
      this.sliderWidget.setMessage(this.textGetter.apply(this.value.get()));
      this.widgets = Lists.newArrayList(new AbstractWidget[]{this.sliderWidget, this.resetButton});
   }

   public Function<Long, Component> getTextGetter() {
      return this.textGetter;
   }

   public LongSliderEntry setTextGetter(Function<Long, Component> textGetter) {
      this.textGetter = textGetter;
      this.sliderWidget.setMessage(textGetter.apply(this.value.get()));
      return this;
   }

   public Long getValue() {
      return this.value.get();
   }

   @Deprecated
   public void setValue(long value) {
      this.sliderWidget.setValue((double)(Mth.clamp(value, this.minimum, this.maximum) - this.minimum) / Math.abs(this.maximum - this.minimum));
      this.value.set(Math.min(Math.max(value, this.minimum), this.maximum));
      this.sliderWidget.updateMessage();
   }

   @Override
   public Optional<Long> getDefaultValue() {
      return this.defaultValue == null ? Optional.empty() : Optional.ofNullable(this.defaultValue.get());
   }

   public List<? extends GuiEventListener> children() {
      return this.widgets;
   }

   @Override
   public List<? extends NarratableEntry> narratables() {
      return this.widgets;
   }

   @Override
   public boolean isEdited() {
      return super.isEdited() || this.getValue() != this.orginial;
   }

   public LongSliderEntry setMaximum(long maximum) {
      this.maximum = maximum;
      return this;
   }

   public LongSliderEntry setMinimum(long minimum) {
      this.minimum = minimum;
      return this;
   }

   @Override
   public void extractRenderState(
      GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta
   ) {
      super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
      Window window = Minecraft.getInstance().getWindow();
      this.resetButton.active = this.isEditable() && this.getDefaultValue().isPresent() && this.defaultValue.get() != this.value.get();
      this.resetButton.setY(y);
      this.sliderWidget.active = this.isEditable();
      this.sliderWidget.setY(y);
      Component displayedFieldName = this.getDisplayedFieldName();
      if (Minecraft.getInstance().font.isBidirectional()) {
         graphics.text(
            Minecraft.getInstance().font,
            displayedFieldName.getVisualOrderText(),
            window.getGuiScaledWidth() - x - Minecraft.getInstance().font.width(displayedFieldName),
            y + 6,
            this.getPreferredTextColor()
         );
         this.resetButton.setX(x);
         this.sliderWidget.setX(x + this.resetButton.getWidth() + 1);
      } else {
         graphics.text(Minecraft.getInstance().font, displayedFieldName.getVisualOrderText(), x, y + 6, this.getPreferredTextColor());
         this.resetButton.setX(x + entryWidth - this.resetButton.getWidth());
         this.sliderWidget.setX(x + entryWidth - 150);
      }

      this.sliderWidget.setWidth(150 - this.resetButton.getWidth() - 2);
      this.resetButton.extractRenderState(graphics, mouseX, mouseY, delta);
      this.sliderWidget.extractRenderState(graphics, mouseX, mouseY, delta);
   }

   private class Slider extends AbstractSliderButton {
      protected Slider(int int_1, int int_2, int int_3, int int_4, double double_1) {
         super(int_1, int_2, int_3, int_4, Component.empty(), double_1);
      }

      public void updateMessage() {
         this.setMessage(LongSliderEntry.this.textGetter.apply(LongSliderEntry.this.value.get()));
      }

      protected void applyValue() {
         LongSliderEntry.this.value
            .set((long)(LongSliderEntry.this.minimum + Math.abs(LongSliderEntry.this.maximum - LongSliderEntry.this.minimum) * this.value));
      }

      public boolean keyPressed(KeyEvent event) {
         return !LongSliderEntry.this.isEditable() ? false : super.keyPressed(event);
      }

      public boolean mouseDragged(MouseButtonEvent event, double double_3, double double_4) {
         return !LongSliderEntry.this.isEditable() ? false : super.mouseDragged(event, double_3, double_4);
      }

      public double getValue() {
         return this.value;
      }

      public void setValue(double integer) {
         super.setValue(integer);
      }
   }
}
