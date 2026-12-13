package dev.isxander.controlify.gui.screen;

import com.google.common.collect.ImmutableList;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.buttonguide.ButtonGuideApi;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.gui.components.PlainTextWidget;
import dev.isxander.controlify.mixins.feature.ui.AbstractSelectionListAccessor;
import dev.isxander.controlify.screenop.ScreenControllerEventListener;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.MinecraftUtil;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ControlifySettingsScreen extends Screen implements ScreenControllerEventListener {
   private final @Nullable Screen parent;
   private Button globalSettingsButton;
   private Button doneButton;
   private Button controllerNotDetectedButton;
   private int mainPaneHeight;
   private int footerY;
   private int footerHeight;

   public ControlifySettingsScreen(@Nullable Screen parent) {
      super(Component.translatable("controlify.gui.carousel.title"));
      this.parent = parent;
   }

   protected void init() {
      this.footerY = Mth.roundToward(this.height - 36 - 2, 2);
      this.footerHeight = this.height - this.footerY;
      this.mainPaneHeight = this.footerY;
      Component donateText = Component.translatable("controlify.gui.carousel.donate").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD});
      PlainTextButton donateBtn = (PlainTextButton)this.addRenderableWidget(
         new PlainTextButton(3, 3, 100, 11, donateText, btn -> CUtil.openUri("https://patreon.com/isxander"), this.font)
      );
      donateBtn.setTabOrderGroup(2);
      Component artCreditText = Component.translatable("controlify.gui.carousel.art_credit", new Object[]{Component.literal("Andrew Grant")})
         .withStyle(ChatFormatting.DARK_GRAY);
      int artCreditTextWidth = this.font.width(artCreditText);
      PlainTextButton artCreditBtn = (PlainTextButton)this.addRenderableWidget(
         new PlainTextButton(
            this.width - artCreditTextWidth - 3, 3, artCreditTextWidth, 11, artCreditText, btn -> CUtil.openUri("https://github.com/Andrew6rant"), this.font
         )
      );
      artCreditBtn.setTabOrderGroup(2);
      this.controllerNotDetectedButton = (Button)this.addRenderableWidget(
         Button.builder(
               Component.translatable("controlify.gui.carousel.controller_not_detected_btn"),
               btn -> CUtil.openUri("https://docs.isxander.dev/controlify/users/controller-issues#my-controller-is-not-detected")
            )
            .pos(this.width / 2 - 75, (this.height - 36) / 2 + 10)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.carousel.controller_not_detected_btn.tooltip")))
            .build()
      );
      this.controllerNotDetectedButton.visible = !this.hasController();
      FrameLayout.centerInRectangle(this.controllerNotDetectedButton, 0, 0, this.width, this.mainPaneHeight);
      GridLayout grid = new GridLayout().columnSpacing(10);
      RowHelper rowHelper = grid.createRowHelper(2);
      this.globalSettingsButton = (Button)rowHelper.addChild(
         Button.builder(
               Component.translatable("controlify.gui.global_settings.title"),
               btn -> MinecraftUtil.setScreen(GlobalSettingsScreenFactory.createGlobalSettingsScreen(this))
            )
            .build()
      );
      this.doneButton = (Button)rowHelper.addChild(Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose()).build());
      grid.visitWidgets(widget -> {
         widget.setTabOrderGroup(1);
         this.addRenderableWidget(widget);
      });
      grid.arrangeElements();
      FrameLayout.centerInRectangle(grid, 0, this.footerY, this.width, this.footerHeight);
      if (!this.controllerNotDetectedButton.visible) {
         int mainPaneX = 0;
         int mainPaneY = 11;
         int mainPaneHeight = this.mainPaneHeight - mainPaneY;
         int slotPaddingX = 10;
         int slotPaddingY = 10;
         int profileSlotHeight = mainPaneHeight - 2 * slotPaddingY;
         int profileSlotWidth = this.width - 2 * slotPaddingX;
         int activeProfileIndex = Controlify.instance().config().getActiveProfileIndex();
         if (Controlify.instance().config().getSettings().globalSettings().showSplitscreenAd) {
         }

         ControlifySettingsScreen.ProfileSlotEntry profileSlotEntry = new ControlifySettingsScreen.ProfileSlotEntry(
            activeProfileIndex, mainPaneX + slotPaddingX, mainPaneY + slotPaddingY, profileSlotWidth, profileSlotHeight
         );
         this.addRenderableWidget(profileSlotEntry);
      }

      ButtonGuideApi.addGuideToButton(this.globalSettingsButton, ControlifyBindings.GUI_ABSTRACT_ACTION_1, ButtonGuidePredicate.always());
      ButtonGuideApi.addGuideToButton(this.doneButton, ControlifyBindings.GUI_BACK, ButtonGuidePredicate.always());
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      if (this.controllerNotDetectedButton.visible == this.hasController()) {
         this.repositionElements();
      }

      super.extractRenderState(graphics, mouseX, mouseY, a);
      Identifier texture = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
      graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, this.footerY, 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractBackground(graphics, mouseX, mouseY, a);
      Identifier texture = this.minecraft.level == null
         ? AbstractSelectionListAccessor.controlify$getMenuListBackground()
         : AbstractSelectionListAccessor.controlify$getInWorldMenuListBackground();
      graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, this.width, this.footerY, 32, 32);
   }

   @Override
   public void onControllerInput(ControllerEntity controller) {
      if (ControlifyBindings.GUI_ABSTRACT_ACTION_1.on(controller).justPressed()) {
         this.globalSettingsButton.onPress(null);
      }
   }

   public void onClose() {
      MinecraftUtil.setScreen(this.parent);
   }

   private boolean hasController() {
      return Controlify.instance().getControllerManager().map(c -> !c.getConnectedControllers().isEmpty()).orElse(false);
   }

   private class ProfileSlotEntry extends ControlifySettingsScreen.SlotEntry {
      private static final Identifier KEYBOARD_MOUSE_SPRITE = CUtil.rl("keyboard_mouse");
      private final int profileIndex;
      private final Button settingsButton;
      private final Button swapProfileButton;
      private final PlainTextWidget profileNameText;
      private final PlainTextWidget controllerNameText;
      private final ImageWidget controllerIcon;
      private final GridLayout gridLayout;
      private final ImmutableList<? extends GuiEventListener> children;
      private Component displayedProfileName = Component.empty();
      private Component displayedControllerName = Component.empty();
      private Identifier displayedControllerIcon = KEYBOARD_MOUSE_SPRITE;
      private boolean displayedControllerConnected = true;

      public ProfileSlotEntry(int profileIndex, int x, int y, int width, int height) {
         super(x, y, width, height);
         this.profileIndex = profileIndex;
         this.settingsButton = Button.builder(Component.translatable("controlify.gui.carousel.entry.settings"), btn -> this.onSettingsButtonPressed()).build();
         this.swapProfileButton = Button.builder(
               Component.translatable("controlify.gui.carousel.entry.swap_profile"),
               btn -> MinecraftUtil.setScreen(new ProfileSelectionScreen(ControlifySettingsScreen.this))
            )
            .build();
         this.profileNameText = new PlainTextWidget(Component.empty());
         this.controllerNameText = new PlainTextWidget(Component.empty());
         this.controllerIcon = ImageWidget.sprite(64, 64, KEYBOARD_MOUSE_SPRITE);
         this.children = ImmutableList.of(this.settingsButton, this.swapProfileButton, this.profileNameText, this.controllerNameText, this.controllerIcon);
         this.gridLayout = new GridLayout().spacing(10);
         this.gridLayout.defaultCellSetting().alignHorizontallyCenter();
         RowHelper rowHelper = this.gridLayout.createRowHelper(1);
         rowHelper.addChild(this.profileNameText);
         rowHelper.addChild(this.controllerIcon);
         rowHelper.addChild(this.controllerNameText);
         GridLayout buttonGrid = (GridLayout)rowHelper.addChild(new GridLayout().spacing(5));
         RowHelper buttonRow = buttonGrid.createRowHelper(1);
         buttonRow.addChild(this.swapProfileButton);
         buttonRow.addChild(this.settingsButton);
         this.updateProfileInfo(true);
         this.gridLayout.arrangeElements();
         FrameLayout.centerInRectangle(this.gridLayout, x, y, width, height);
      }

      @Override
      public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         super.extractRenderState(graphics, mouseX, mouseY, a);
         this.updateProfileInfo(false);
         this.settingsButton.extractRenderState(graphics, mouseX, mouseY, a);
         this.swapProfileButton.extractRenderState(graphics, mouseX, mouseY, a);
         this.profileNameText.extractRenderState(graphics, mouseX, mouseY, a);
         this.controllerNameText.extractRenderState(graphics, mouseX, mouseY, a);
         this.controllerIcon.extractRenderState(graphics, mouseX, mouseY, a);
      }

      private void onSettingsButtonPressed() {
         ProfileSettings profileSettings = this.getProfileSettings();
         ProfileSettings defaultSettings = ProfileSettings.createDefault();
         Screen screen = ControllerConfigScreenFactory.generateConfigScreen(
            ControlifySettingsScreen.this, profileSettings, defaultSettings, this.getController(profileSettings).orElse(null)
         );
         MinecraftUtil.setScreen(screen);
      }

      private void updateProfileInfo(boolean force) {
         ProfileSettings profileSettings = this.getProfileSettings();
         int displayedProfileIndex = this.profileIndex + 1;
         Component profileName = profileSettings.name == null
            ? Component.translatable("controlify.gui.carousel.entry.profile", new Object[]{displayedProfileIndex})
            : Component.translatable("controlify.gui.carousel.entry.named_profile", new Object[]{displayedProfileIndex, profileSettings.name});
         Optional<ControllerEntity> controller = this.getController(profileSettings);
         Component controllerName;
         Identifier controllerIcon;
         boolean controllerConnected;
         if (controller.isPresent()) {
            ControllerEntity entity = controller.get();
            controllerName = Component.literal(entity.name());
            controllerIcon = entity.info().type().getIconSprite();
            controllerConnected = true;
         } else if (profileSettings.controllerUid != null) {
            DeviceSettings device = Controlify.instance().config().getSettings().deviceSettings().get(profileSettings.controllerUid);
            controllerName = Component.translatable(
                  "controlify.gui.carousel.entry.disconnected_controller", new Object[]{device == null ? profileSettings.controllerUid : device.name}
               )
               .withStyle(ChatFormatting.RED);
            controllerIcon = device == null ? ControllerType.DEFAULT.getIconSprite() : device.controllerType.withPrefix("controllers/");
            controllerConnected = false;
         } else {
            controllerName = Component.translatable("controlify.gui.carousel.entry.keyboard_mouse");
            controllerIcon = KEYBOARD_MOUSE_SPRITE;
            controllerConnected = true;
         }

         if (force
            || !profileName.equals(this.displayedProfileName)
            || !controllerName.equals(this.displayedControllerName)
            || !controllerIcon.equals(this.displayedControllerIcon)
            || controllerConnected != this.displayedControllerConnected) {
            this.displayedProfileName = profileName;
            this.displayedControllerName = controllerName;
            this.displayedControllerIcon = controllerIcon;
            this.displayedControllerConnected = controllerConnected;
            this.profileNameText.setMessage(profileName);
            this.controllerNameText.setMessage(controllerName);
            this.updateIcon(controllerIcon);
            this.controllerIcon.setAlpha(controllerConnected ? 1.0F : 0.4F);
            this.gridLayout.arrangeElements();
            FrameLayout.centerInRectangle(this.gridLayout, this.x, this.y, this.width, this.height);
         }
      }

      private void updateIcon(Identifier iconSprite) {
         this.controllerIcon.updateResource(iconSprite);
      }

      private ProfileSettings getProfileSettings() {
         ProfileSettings profile = Controlify.instance().config().getSettings().getProfileSettings(this.profileIndex);
         if (profile == null) {
            throw new IllegalStateException("Unknown profile index " + this.profileIndex);
         } else {
            return profile;
         }
      }

      private Optional<ControllerEntity> getController(ProfileSettings profileSettings) {
         return profileSettings.controllerUid == null
            ? Controlify.instance().getCurrentController()
            : Controlify.instance()
               .getControllerManager()
               .flatMap(
                  manager -> manager.getConnectedControllers()
                     .stream()
                     .filter(controller -> profileSettings.controllerUid.equals(controller.uid()))
                     .findFirst()
               );
      }

      public @NonNull List<? extends GuiEventListener> children() {
         return this.children;
      }

      public @NonNull NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
         narrationElementOutput.add(NarratedElementType.TITLE, this.profileNameText.getMessage());
         narrationElementOutput.add(NarratedElementType.USAGE, this.controllerNameText.getMessage());
      }
   }

   private abstract static class SlotEntry extends AbstractContainerEventHandler implements Renderable, NarratableEntry {
      protected final int x;
      protected final int y;
      protected final int width;
      protected final int height;

      public SlotEntry(int x, int y, int width, int height) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }

      public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         graphics.fill(this.x, this.y, this.x + this.width, this.y + this.height, 1426063360);
         graphics.outline(this.x, this.y, this.width, this.height, 1526726655);
      }

      public boolean isMouseOver(double mouseX, double mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }

      public @NonNull ScreenRectangle getRectangle() {
         return new ScreenRectangle(this.x, this.y, this.width, this.height);
      }
   }

   private class SplitscreenAdvertisementSlotEntry extends ControlifySettingsScreen.SlotEntry {
      private final PlainTextWidget adText = new PlainTextWidget(
         Component.literal("Try Splitscreen preview!").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})
      );
      private final Button adButton = Button.builder(Component.literal("Donate on Patreon"), btn -> CUtil.openUri("https://patreon.com/isxander")).build();
      private final PlainTextButton disableAdButton;
      private final ImmutableList<? extends GuiEventListener> children;

      public SplitscreenAdvertisementSlotEntry(int x, int y, int width, int height) {
         super(x, y, width, height);
         Component disableAdText = Component.literal("Don't show this again").withStyle(ChatFormatting.DARK_GRAY);
         this.disableAdButton = new PlainTextButton(0, 0, ControlifySettingsScreen.this.font.width(disableAdText), 11, disableAdText, btn -> {
            Controlify.instance().config().getSettings().globalSettings().showSplitscreenAd = false;
            Controlify.instance().config().saveSafely();
            ControlifySettingsScreen.this.rebuildWidgets();
         }, ControlifySettingsScreen.this.font);
         this.children = ImmutableList.of(this.adText, this.adButton, this.disableAdButton);
         GridLayout grid = new GridLayout().spacing(10);
         grid.defaultCellSetting().alignHorizontallyCenter();
         RowHelper rowHelper = grid.createRowHelper(1);
         rowHelper.addChild(this.adText);
         rowHelper.addChild(this.adButton);
         rowHelper.addChild(this.disableAdButton);
         grid.arrangeElements();
         FrameLayout.centerInRectangle(grid, x, y, width, height);
      }

      @Override
      public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         super.extractRenderState(graphics, mouseX, mouseY, a);
         this.adText.extractRenderState(graphics, mouseX, mouseY, a);
         this.adButton.extractRenderState(graphics, mouseX, mouseY, a);
         this.disableAdButton.extractRenderState(graphics, mouseX, mouseY, a);
      }

      public @NonNull List<? extends GuiEventListener> children() {
         return this.children;
      }

      public @NonNull NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(@NonNull NarrationElementOutput narrationElementOutput) {
      }
   }
}
