package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.RadialIcon;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.bindings.RadialIconExtractor;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.haptic.HapticEffects;
import dev.isxander.controlify.screenop.ScreenControllerEventListener;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.sound.ControlifyClientSounds;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.utils.animation.api.Animation;
import dev.isxander.controlify.utils.animation.api.EasingFunction;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NonNull;

public class RadialMenuScreen extends Screen implements ScreenControllerEventListener, ScreenProcessorProvider {
   private final ControllerEntity controller;
   @Nullable
   private final Screen parent;
   private final Component footerText;
   private final List<RadialMenuScreen.RadialItem[]> userPages;
   private final List<RadialItems.RadialPage> bonusPages;
   @Nullable
   private final InputBinding openBind;
   private RadialMenuScreen.RadialButton[] buttons = new RadialMenuScreen.RadialButton[0];
   private float radialRadius;
   private int pageIndex;
   private int selectedButton = -1;
   private int idleTicks;
   private final int idleTicksTimeout;
   private final RadialMenuScreen.Processor processor = new RadialMenuScreen.Processor(this);

   public RadialMenuScreen(ControllerEntity controller, InputBinding openBind, RadialMenuScreen.RadialItem[] items, Component text, @Nullable Screen parent) {
      this(controller, openBind, Collections.singletonList(items), List.of(), text, parent);
   }

   public RadialMenuScreen(
      ControllerEntity controller, @Nullable InputBinding openBind, List<RadialMenuScreen.RadialItem[]> pages, Component text, @Nullable Screen parent
   ) {
      this(controller, openBind, pages, List.of(), text, parent);
   }

   public RadialMenuScreen(
      ControllerEntity controller,
      @Nullable InputBinding openBind,
      List<RadialMenuScreen.RadialItem[]> userPages,
      List<RadialItems.RadialPage> bonusPages,
      Component text,
      @Nullable Screen parent
   ) {
      super(text);
      this.footerText = text;
      this.controller = controller;
      this.userPages = userPages.isEmpty()
         ? Collections.singletonList(new RadialMenuScreen.RadialItem[0])
         : userPages.stream().map(rec$ -> (RadialMenuScreen.RadialItem[])rec$.clone()).toList();
      this.bonusPages = bonusPages.stream().map(page -> new RadialItems.RadialPage(page.name(), (RadialMenuScreen.RadialItem[])page.items().clone())).toList();
      this.pageIndex = this.bonusPages.size();
      this.parent = parent;
      this.idleTicksTimeout = controller.input().orElseThrow().settings().radialMenu.radialButtonFocusTimeoutTicks;
      this.openBind = openBind;
   }

   protected void init() {
      this.buildCurrentPage();
   }

   private void buildCurrentPage() {
      Stream var10000 = Arrays.stream(this.buttons);
      RadialMenuScreen items = this;
      var10000.forEach(x$0 -> items.removeWidget(x$0));
      this.selectedButton = -1;
      this.idleTicks = 0;
      this.setFocused(null);
      RadialMenuScreen.RadialItem[] itemsx = this.getCurrentPageItems();
      this.buttons = new RadialMenuScreen.RadialButton[itemsx.length];
      if (itemsx.length != 0) {
         int centerX = this.width / 2;
         int centerY = this.height / 2;
         float buttonDiameter = (float)Math.sqrt(2048.0) + 8.0F;
         float circumference = buttonDiameter * itemsx.length;
         this.radialRadius = Math.max(circumference / (float) (Math.PI * 2), 43.0F);
         Animation animation = Animation.of(5).easing(EasingFunction.EASE_OUT_QUAD);

         for (int i = 0; i < itemsx.length; i++) {
            float angle = (float) (Math.PI * 2) * i / itemsx.length - (float) (Math.PI / 2);
            float x = centerX + Mth.cos(angle) * this.radialRadius;
            float y = centerY + Mth.sin(angle) * this.radialRadius;
            RadialMenuScreen.RadialButton button = this.buttons[i] = new RadialMenuScreen.RadialButton(itemsx[i], centerX - 16, centerY - 16);
            animation.consumerF(button::setX, centerX - 16, x - 16.0F).consumerF(button::setY, centerY - 16, y - 16.0F);
            this.addRenderableWidget(button);
         }

         animation.play();
      }
   }

   private void changePage(int direction) {
      if (this.pageCount() > 1) {
         this.pageIndex = Math.floorMod(this.pageIndex + direction, this.pageCount());
         this.buildCurrentPage();
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ControlifyClientSounds.SCREEN_FOCUS_CHANGE.get(), 1.0F));
         this.controller.hdHaptics().ifPresent(haptics -> haptics.playHaptic(HapticEffects.NAVIGATE));
      }
   }

   @Override
   public void onControllerInput(ControllerEntity controller) {
      if (this.controller == controller) {
         if (this.openBind == null) {
            if (ControlifyBindings.GUI_BACK.on(controller).justPressed()) {
               this.onClose();
            }
         } else if (!this.openBind.digitalNow()) {
            if (this.selectedButton >= 0 && this.selectedButton < this.buttons.length && this.buttons[this.selectedButton].invoke()) {
               this.playClickSound();
            }

            this.onClose();
         } else if (this.buttons.length != 0) {
            float x = ControlifyBindings.RADIAL_AXIS_RIGHT.on(controller).analogueNow() - ControlifyBindings.RADIAL_AXIS_LEFT.on(controller).analogueNow();
            float y = ControlifyBindings.RADIAL_AXIS_DOWN.on(controller).analogueNow() - ControlifyBindings.RADIAL_AXIS_UP.on(controller).analogueNow();
            float threshold = controller.input().orElseThrow().settings().buttonActivationThreshold;
            if (!(Math.abs(x) >= threshold) && !(Math.abs(y) >= threshold)) {
               this.idleTicks++;
               if (this.idleTicks >= this.idleTicksTimeout && this.selectedButton != -1) {
                  this.selectedButton = -1;

                  for (RadialMenuScreen.RadialButton button : this.buttons) {
                     button.setFocused(false);
                  }

                  controller.hdHaptics().ifPresent(haptics -> haptics.playHaptic(HapticEffects.NAVIGATE));
               }
            } else {
               float angle = Mth.wrapDegrees((180.0F / (float)Math.PI) * (float)Mth.atan2(y, x) - 90.0F) + 180.0F;
               float each = 360.0F / this.buttons.length;
               int newSelected = Mth.floor((angle + each / 2.0F) / each) % this.buttons.length;
               if (newSelected != this.selectedButton) {
                  this.selectedButton = newSelected;
                  this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ControlifyClientSounds.SCREEN_FOCUS_CHANGE.get(), 1.0F));
                  controller.hdHaptics().ifPresent(haptics -> haptics.playHaptic(HapticEffects.NAVIGATE));
               }

               for (int i = 0; i < this.buttons.length; i++) {
                  boolean selected = i == this.selectedButton;
                  this.buttons[i].setFocused(selected);
                  if (selected) {
                     this.setFocused(this.buttons[i]);
                  }
               }

               this.idleTicks = 0;
            }
         }
      }
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      if (this.buttons.length == 0) {
         graphics.centeredText(this.font, Component.translatable("controlify.radial_menu.empty"), this.width / 2, this.height / 2, -1);
      }

      graphics.centeredText(this.font, this.footerText, this.width / 2, this.height - 39, -1);
      if (this.pageCount() > 1) {
         Component page = this.getPageTitle();
         graphics.centeredText(this.font, page, this.width / 2, this.height - 25, -1);
         this.renderPageDots(graphics);
         Component previous = ControlifyBindings.GUI_PREV_TAB.on(this.controller).inputGlyph();
         Component next = ControlifyBindings.GUI_NEXT_TAB.on(this.controller).inputGlyph();
         int pageWidth = this.font.width(page);
         graphics.text(this.font, previous, this.width / 2 - pageWidth / 2 - this.font.width(previous) - 8, this.height - 25, -1);
         graphics.text(this.font, next, this.width / 2 + pageWidth / 2 + 8, this.height - 25, -1);
      }
   }

   private RadialMenuScreen.RadialItem[] getCurrentPageItems() {
      return this.pageIndex < this.bonusPages.size()
         ? this.bonusPages.get(this.pageIndex).items()
         : this.userPages.get(this.pageIndex - this.bonusPages.size());
   }

   private Component getPageTitle() {
      return (Component)(this.pageIndex < this.bonusPages.size()
         ? this.bonusPages.get(this.pageIndex).name()
         : Component.translatable("controlify.radial_menu.page", new Object[]{this.pageIndex + 1 - this.bonusPages.size(), this.userPages.size()}));
   }

   private int pageCount() {
      return this.bonusPages.size() + this.userPages.size();
   }

   private void renderPageDots(GuiGraphicsExtractor graphics) {
      int visibleCount = Math.min(this.pageCount(), 15);
      int firstPage = Math.clamp(this.pageIndex - visibleCount / 2, 0, this.pageCount() - visibleCount);
      int totalWidth = visibleCount * 5 - 2;
      int startX = (this.width - totalWidth) / 2;

      for (int index = 0; index < visibleCount; index++) {
         int representedPage = firstPage + index;
         int color = representedPage == this.pageIndex ? -1 : -2130706433;
         graphics.fill(startX + index * 5, this.height - 13, startX + index * 5 + 3, this.height - 10, color);
      }
   }

   public void onClose() {
      MinecraftUtil.setScreen(this.parent);
   }

   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.processor;
   }

   private void playClickSound() {
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }

   public static class Processor extends ScreenProcessor<RadialMenuScreen> {
      public Processor(RadialMenuScreen screen) {
         super(screen);
      }

      @Override
      protected void handleTabNavigation(ControllerEntity controller) {
         if (ControlifyBindings.GUI_NEXT_TAB.on(controller).justPressed()) {
            this.screen.changePage(1);
         } else if (ControlifyBindings.GUI_PREV_TAB.on(controller).justPressed()) {
            this.screen.changePage(-1);
         }
      }

      @Override
      public VirtualMouseBehaviour virtualMouseBehaviour() {
         return VirtualMouseBehaviour.DISABLED;
      }
   }

   public class RadialButton implements Renderable, GuiEventListener, NarratableEntry {
      public static final Identifier TEXTURE = CUtil.rl("textures/gui/radial-buttons.png");
      private int x;
      private int y;
      private float translateX;
      private float translateY;
      private boolean focused;
      private final RadialMenuScreen.RadialItem item;
      private final MultiLineLabel name;

      private RadialButton(RadialMenuScreen.RadialItem item, float x, float y) {
         this.setX(x);
         this.setY(y);
         this.item = item;
         this.name = MultiLineLabel.create(RadialMenuScreen.this.font, item.name(), (int)(RadialMenuScreen.this.radialRadius * 2.0F - 32.0F));
      }

      public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         Matrix3x2fStack pose = graphics.pose().pushMatrix();
         pose.translate(this.x + this.translateX, this.y + this.translateY);
         pose.pushMatrix();
         pose.scale(2.0F, 2.0F);
         graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, this.focused ? 16.0F : 0.0F, 0.0F, 16, 16, 32, 16);
         pose.popMatrix();
         pose.pushMatrix();
         pose.translate(4.0F, 4.0F);
         pose.scale(1.5F, 1.5F);
         RadialIconExtractor.extract(graphics, this.item.icon(), 0, 0);
         pose.popMatrix();
         pose.popMatrix();
         if (this.focused) {
            int topY = RadialMenuScreen.this.height / 2 - 9 / 2 - (this.name.getLineCount() - 1) * 9;
            this.name.visitLines(TextAlignment.CENTER, RadialMenuScreen.this.width / 2, topY, 9, graphics.textRenderer());
         }
      }

      private boolean invoke() {
         return this.item.playAction();
      }

      private void setX(float x) {
         this.x = (int)x;
         this.translateX = x - this.x;
      }

      private void setY(float y) {
         this.y = (int)y;
         this.translateY = y - this.y;
      }

      public boolean isFocused() {
         return this.focused;
      }

      public void setFocused(boolean focused) {
         this.focused = focused;
      }

      public @NonNull NarrationPriority narrationPriority() {
         return this.focused ? NarrationPriority.FOCUSED : NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput builder) {
         builder.add(NarratedElementType.TITLE, this.item.name());
      }

      public @NonNull ScreenRectangle getRectangle() {
         return new ScreenRectangle(this.x, this.y, 32, 32);
      }
   }

   public interface RadialItem {
      Component name();

      RadialIcon icon();

      boolean playAction();
   }
}
