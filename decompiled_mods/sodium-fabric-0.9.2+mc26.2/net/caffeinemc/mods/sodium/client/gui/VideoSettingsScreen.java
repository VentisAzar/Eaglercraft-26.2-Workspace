package net.caffeinemc.mods.sodium.client.gui;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.IntegerOption;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.config.structure.OptionPage;
import net.caffeinemc.mods.sodium.client.config.structure.Page;
import net.caffeinemc.mods.sodium.client.data.fingerprint.HashedFingerprint;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlElement;
import net.caffeinemc.mods.sodium.client.gui.prompt.ScreenPrompt;
import net.caffeinemc.mods.sodium.client.gui.prompt.ScreenPromptable;
import net.caffeinemc.mods.sodium.client.gui.screen.ConfigCorruptedScreen;
import net.caffeinemc.mods.sodium.client.gui.widgets.AbstractWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.DonationButtonWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.KeyBoundButtonWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.OptionListWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.PageListWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.ScrollableTooltip;
import net.caffeinemc.mods.sodium.client.gui.widgets.SearchWidget;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class VideoSettingsScreen extends Screen implements ScreenPromptable, ScrollableTooltip.TooltipParent {
   private final Screen prevScreen;
   @Nullable
   private final OptionPage initiallyFocusedPage;
   private Dim2i dim;
   private boolean insetX;
   private boolean insetY;
   private PageListWidget pageList;
   private SearchWidget searchWidget;
   private OptionListWidget optionList;
   private KeyBoundButtonWidget applyButton;
   private KeyBoundButtonWidget closeButton;
   private KeyBoundButtonWidget undoButton;
   private List<KeyBoundButtonWidget> shortcutButtons = List.of();
   private DonationButtonWidget donateButton;
   private boolean hasPendingChanges;
   private final ScrollableTooltip tooltip = new ScrollableTooltip(this);
   @Nullable
   private ScreenPrompt prompt;
   private static final List<FormattedText> DONATION_PROMPT_MESSAGE = List.of(
      FormattedText.composite(new FormattedText[]{Component.literal("Hello!")}),
      FormattedText.composite(
         new FormattedText[]{
            Component.literal("It seems that you've been enjoying "),
            Component.literal("Sodium").withColor(2616210),
            Component.literal(", the powerful and open rendering optimization mod for Minecraft.")
         }
      ),
      FormattedText.composite(
         new FormattedText[]{
            Component.literal("Mods like these are complex. They require "),
            Component.literal("thousands of hours").withColor(16739840),
            Component.literal(" of development, debugging, and tuning to create the experience that players have come to expect.")
         }
      ),
      FormattedText.composite(
         new FormattedText[]{
            Component.literal("If you'd like to show your token of appreciation, and support the development of our mod in the process, then consider "),
            Component.literal("buying us a coffee").withColor(15550926),
            Component.literal(".")
         }
      ),
      FormattedText.composite(new FormattedText[]{Component.literal("And thanks again for using our mod! We hope it helps you (and your computer.)")})
   );

   private VideoSettingsScreen(Screen prevScreen) {
      this(prevScreen, null);
   }

   private VideoSettingsScreen(Screen prevScreen, @Nullable OptionPage initiallyFocusedPage) {
      super(Component.literal("Sodium Renderer Settings"));
      this.prevScreen = prevScreen;
      this.initiallyFocusedPage = initiallyFocusedPage;
      this.checkPromptTimers();
      ConfigManager.CONFIG.resetAllOptionsFromBindings();
   }

   private void checkPromptTimers() {
      if (!PlatformRuntimeInformation.getInstance().isDevelopmentEnvironment()) {
         SodiumOptions options = SodiumClientMod.options();
         if (!options.notifications.hasSeenDonationPrompt) {
            HashedFingerprint fingerprint = null;

            try {
               fingerprint = HashedFingerprint.loadFromDisk();
            } catch (Throwable t) {
               SodiumClientMod.logger().error("Failed to read the fingerprint from disk", t);
            }

            if (fingerprint != null) {
               Instant now = Instant.now();
               Instant threshold = Instant.ofEpochSecond(fingerprint.timestamp()).plus(3L, ChronoUnit.DAYS);
               if (now.isAfter(threshold)) {
                  this.openDonationPrompt(options);
               }
            }
         }
      }
   }

   private void openDonationPrompt(SodiumOptions options) {
      ScreenPrompt prompt = new ScreenPrompt(
         this, DONATION_PROMPT_MESSAGE, 320, 190, new ScreenPrompt.Action(Component.literal("Buy us a coffee"), this::openDonationPage)
      );
      prompt.setFocused(true);
      options.notifications.hasSeenDonationPrompt = true;

      try {
         SodiumOptions.writeToDisk(options);
      } catch (IOException e) {
         SodiumClientMod.logger().error("Failed to update config file", e);
      }
   }

   public static Screen createScreen(Screen currentScreen) {
      return createScreen(currentScreen, null);
   }

   public static Screen createScreen(Screen currentScreen, @Nullable OptionPage initiallyFocusedPage) {
      return (Screen)(SodiumClientMod.options().isReadOnly()
         ? new ConfigCorruptedScreen(currentScreen, VideoSettingsScreen::new)
         : new VideoSettingsScreen(currentScreen, initiallyFocusedPage));
   }

   protected void init() {
      super.init();
      ConfigManager.CONFIG.invalidateGlobalRebuildDependents();
      this.rebuild();
      if (this.prompt != null) {
         this.prompt.init();
      }

      if (this.initiallyFocusedPage != null) {
         this.jumpToPage(this.initiallyFocusedPage);
         this.onSectionFocused(this.initiallyFocusedPage);
      }
   }

   private int ifInsetX(int value) {
      return this.insetX ? value : 0;
   }

   private int ifInsetY(int value) {
      return this.insetY ? value : 0;
   }

   private int ifNotInsetX(int value) {
      return this.insetX ? 0 : value;
   }

   private int ifNotInsetY(int value) {
      return this.insetY ? 0 : value;
   }

   private void rebuild() {
      this.clearWidgets();
      this.updateScreenDimensions();
      int x = this.getX();
      int y = this.getY();
      int w = this.getWidth();
      int h = this.getHeight();
      int topBarHeight = 20;
      this.searchWidget = new SearchWidget(this::onSearchResults, new Dim2i(x, y, w, topBarHeight));
      int topBarClear = topBarHeight + this.ifInsetY(5);
      this.pageList = new PageListWidget(new Dim2i(x, y + topBarClear, 125, h - topBarClear), this);
      this.addRenderableWidget(this.pageList);
      boolean stackVertically = false;
      boolean reserveBottomSpace = false;
      int minWidthToStack = 422;
      int maxWidthToStack = minWidthToStack + 130 + 5;
      if (w > minWidthToStack && w < maxWidthToStack) {
         stackVertically = true;
      } else if (w < minWidthToStack) {
         reserveBottomSpace = true;
      }

      this.rebuildActionButtons(stackVertically);
      this.donateButton = new DonationButtonWidget(this, this::openDonationPage, this::hideDonationButton);
      this.addRenderableWidget(this.searchWidget);
      this.updateSearchWidgetWidth();
      Dim2i optionListDim = new Dim2i(
         this.pageList.getLimitX(), y + topBarHeight + 5, 222, h - topBarHeight - (reserveBottomSpace ? 30 : 5) - this.ifNotInsetY(5)
      );
      this.optionList = new OptionListWidget(this, optionListDim, this::onSectionFocused);
      this.addRenderableWidget(this.optionList);
      int tooltipAreaY = y + topBarHeight + this.ifInsetY(3);
      this.tooltip
         .setTooltipArea(
            new Dim2i(
               this.optionList.getLimitX(),
               tooltipAreaY,
               this.getLimitX() - this.optionList.getLimitX() - this.ifNotInsetX(3),
               this.getLimitY() - tooltipAreaY - this.ifNotInsetY(3)
            )
         );
   }

   private void rebuildActionButtons(boolean stackVertically) {
      int buttonW = 65;
      int buttonH = 20;
      int closeX = this.getLimitX() - buttonW - this.ifNotInsetX(5);
      int closeY = this.getLimitY() - (this.ifNotInsetY(5) + buttonH);
      int dx = stackVertically ? 0 : -(5 + buttonW);
      int dy = stackVertically ? -(5 + buttonH) : 0;
      int actionRowX = closeX + dx;
      int actionRowY = stackVertically ? closeY + dy : this.getLimitY() - (5 + buttonH);
      this.closeButton = new KeyBoundButtonWidget(
         new Dim2i(closeX, closeY, buttonW, buttonH), Component.translatable("gui.done"), this::onClose, true, false, 68
      );
      this.applyButton = new KeyBoundButtonWidget(
         new Dim2i(actionRowX, actionRowY, buttonW, buttonH),
         Component.translatable("sodium.options.buttons.apply"),
         ConfigManager.CONFIG::applyAllOptions,
         true,
         false,
         65
      );
      this.undoButton = new KeyBoundButtonWidget(
         new Dim2i(actionRowX + dx, actionRowY + dy, buttonW, buttonH),
         Component.translatable("sodium.options.buttons.undo"),
         this::undoChanges,
         true,
         false,
         85
      );
      this.addRenderableWidget(this.closeButton);
      this.addRenderableWidget(this.undoButton);
      this.addRenderableWidget(this.applyButton);
      this.shortcutButtons = List.of(this.closeButton, this.applyButton, this.undoButton);
   }

   private void updateScreenDimensions() {
      int baseContentWidth = 355;
      int minContentWidth = baseContentWidth + 50 + 100;
      int maxContentWidth = baseContentWidth + 200;
      int maxInterpolatingBorderWidth = 100;
      int widthInterpolationStart = minContentWidth + 100;
      int widthInterpolationEnd = maxContentWidth + maxInterpolatingBorderWidth;
      int contentWidth = this.width;
      this.insetX = false;
      if (this.width > minContentWidth + 100) {
         if (this.width < widthInterpolationEnd) {
            float t = (float)(this.width - widthInterpolationStart) / (widthInterpolationEnd - widthInterpolationStart);
            contentWidth = minContentWidth + (int)(t * (maxContentWidth - minContentWidth));
         } else {
            contentWidth = maxContentWidth;
         }

         this.insetX = true;
      }

      int contentHeight = this.height;
      this.insetY = false;
      if (this.height > 312 && this.insetX) {
         contentHeight = this.height - 12;
         this.insetY = true;
      }

      this.dim = new Dim2i((this.width - contentWidth) / 2, (this.height - contentHeight) / 2, contentWidth, contentHeight);
   }

   private void onSearchResults(List<Option.OptionNameSource> searchResults) {
      if (searchResults.isEmpty()) {
         this.optionList.clearFilter();
      } else {
         this.optionList.setFilteredOptions(searchResults);
      }

      this.optionList.rebuild(this);
   }

   private void onSectionFocused(Page page) {
      this.pageList.switchSelected(page);
   }

   public void jumpToPage(Page page) {
      if (this.optionList != null) {
         this.optionList.jumpToPage(page);
      }
   }

   private void updateSearchWidgetWidth() {
      this.searchWidget.updateWidgetWidth(this.getWidth() - this.donateButton.getWidth());
   }

   private void hideDonationButton() {
      SodiumOptions options = SodiumClientMod.options();
      options.notifications.hasClearedDonationButton = true;

      try {
         SodiumOptions.writeToDisk(options);
      } catch (IOException e) {
         throw new RuntimeException("Failed to save configuration", e);
      }

      this.donateButton.updateDisplay(this, false);
      this.updateSearchWidgetWidth();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.updateControls(mouseX, mouseY);
      super.extractRenderState(graphics, this.prompt != null ? -1 : mouseX, this.prompt != null ? -1 : mouseY, delta);
      if (this.prompt != null) {
         this.prompt.extractRenderState(graphics, mouseX, mouseY, delta);
      } else {
         this.tooltip.render(graphics);
      }
   }

   private void updateControls(int mouseX, int mouseY) {
      boolean hasChanges = ConfigManager.CONFIG.anyOptionChanged();
      this.applyButton.setEnabled(hasChanges);
      this.undoButton.setVisible(hasChanges);
      this.closeButton.setEnabled(!hasChanges);
      AbstractWidget reservedAreaBlocker;
      if (hasChanges) {
         reservedAreaBlocker = this.undoButton;
      } else {
         reservedAreaBlocker = this.applyButton;
      }

      this.tooltip.setReservedAreaTopLeftCorner(reservedAreaBlocker.getX(), reservedAreaBlocker.getY());
      this.hasPendingChanges = hasChanges;
      ControlElement hovered = null;
      ControlElement focused = null;
      if (mouseX >= this.optionList.getX()
         && mouseX <= this.optionList.getLimitX()
         && mouseY >= this.optionList.getY()
         && mouseY <= this.optionList.getLimitY()) {
         for (ControlElement element : this.optionList.getControls()) {
            if (element.isMouseOver(mouseX, mouseY)) {
               hovered = element;
               break;
            }

            if (element.isFocused()) {
               focused = element;
            }
         }
      }

      ControlElement hoverTarget = hovered != null ? hovered : focused;
      this.tooltip.onControlHover(hoverTarget, mouseX, mouseY);
   }

   private void undoChanges() {
      ConfigManager.CONFIG.resetAllOptionsFromBindings();
   }

   private void openDonationPage() {
      Util.getPlatform().openUri("https://caffeinemc.net/donate");
   }

   public boolean keyPressed(KeyEvent event) {
      if (this.prompt != null && this.prompt.keyPressed(event)) {
         return true;
      } else {
         return this.searchWidget.keyPressed(event) ? true : super.keyPressed(event);
      }
   }

   public boolean keyReleased(KeyEvent event) {
      if (this.prompt == null && !this.searchWidget.isSearching()) {
         if (event.key() == 80 && (event.modifiers() & 1) != 0) {
            Minecraft.getInstance()
               .gui
               .setScreen(
                  new net.minecraft.client.gui.screens.options.VideoSettingsScreen(this.prevScreen, Minecraft.getInstance(), Minecraft.getInstance().options)
               );
            return true;
         }

         if (event.key() == 84) {
            this.setFocused(this.searchWidget);
            return true;
         }
      }

      for (KeyBoundButtonWidget button : this.shortcutButtons) {
         if (button.tryActivateShortcut(event)) {
            return true;
         }
      }

      if (event.key() == 256) {
         if (this.hasPendingChanges) {
            this.undoChanges();
         }

         this.onClose();
      }

      return super.keyReleased(event);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (this.prompt != null) {
         return this.prompt.mouseClicked(event, doubleClick);
      }

      if (!super.mouseClicked(event, doubleClick)) {
         if (!this.searchWidget.isFocused()) {
            this.setFocused(this.searchWidget);
            return true;
         } else {
            this.setFocused(null);
            return true;
         }
      } else {
         return true;
      }
   }

   public boolean mouseScrolled(double x, double y, double f, double amount) {
      if (Minecraft.getInstance().hasControlDown()) {
         Identifier location = Identifier.parse("sodium:general.gui_scale");
         if (ConfigManager.CONFIG.getOption(location) instanceof IntegerOption guiScaleOption && guiScaleOption.getValidatedValue() instanceof Integer intValue
            )
          {
            SteppedValidator range = guiScaleOption.getSteppedValidator();
            int top = range.max() + 1;
            int auto = range.min();
            if (intValue == auto) {
               intValue = top;
            }

            int newValue = Math.clamp(intValue + (int)Math.signum(amount), auto + 1, top);
            if (newValue != intValue) {
               if (newValue == top) {
                  newValue = auto;
               }

               if (range.isValueValid(newValue)) {
                  guiScaleOption.modifyValue(newValue);
                  ConfigManager.CONFIG.applyOption(location);
                  return true;
               }
            }
         }

         return false;
      } else {
         return this.tooltip.mouseScrolled(x, y, amount) ? true : super.mouseScrolled(x, y, f, amount);
      }
   }

   @Override
   public <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T guiEventListener) {
      return (T)super.addRenderableWidget(guiEventListener);
   }

   @Override
   public void removeWidget(GuiEventListener guiEventListener) {
      super.removeWidget(guiEventListener);
   }

   public <T extends GuiEventListener & Renderable & NarratableEntry> void setWidgetPresence(T guiEventListener, boolean present) {
      this.removeWidget(guiEventListener);
      if (present) {
         this.addRenderableWidget(guiEventListener);
      }
   }

   public boolean shouldCloseOnEsc() {
      return !this.hasPendingChanges;
   }

   public void onClose() {
      this.minecraft.gui.setScreen(this.prevScreen);
   }

   public List<? extends GuiEventListener> children() {
      return this.prompt == null ? super.children() : this.prompt.getWidgets();
   }

   @Override
   public void setPrompt(@Nullable ScreenPrompt prompt) {
      this.prompt = prompt;
   }

   @Nullable
   @Override
   public ScreenPrompt getPrompt() {
      return this.prompt;
   }

   @Override
   public Dim2i getDimensions() {
      return this.dim;
   }

   public static int renderIconWithSpacing(
      GuiGraphicsExtractor graphics, Identifier icon, int color, boolean iconMonochrome, int x, int y, int height, int margin
   ) {
      int iconSize = height - margin * 2;
      AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(icon);
      int w = texture.getTexture().getWidth(0);
      int h = texture.getTexture().getHeight(0);
      x += margin;
      y = y + height / 2 - iconSize / 2;
      if (iconMonochrome) {
         graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, iconSize, iconSize, w, h, w, h, color);
      } else {
         graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0F, 0.0F, iconSize, iconSize, w, h, w, h);
      }

      return margin * 2 + iconSize;
   }
}
