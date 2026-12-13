package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.RadialIcon;
import dev.isxander.controlify.api.buttonguide.ButtonGuideApi;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.bindings.RadialIconExtractor;
import dev.isxander.controlify.bindings.RadialIconManager;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.haptic.HapticEffects;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.ScrollableLayout.ReserveStrategy;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class RadialMenuEditScreen extends Screen implements ScreenProcessorProvider {
   private static final int COLUMN_GAP = 8;
   private static final int COLUMN_PADDING = 4;
   private static final int COLUMN_HEADER_HEIGHT = 24;
   private static final int SECTION_HEIGHT = 19;
   private static final int ACTION_HEIGHT = 26;
   private static final int FOOTER_BUTTON_WIDTH = 200;
   private static final int ROW_GAP = 2;
   private final Screen parent;
   private final ControllerEntity controller;
   private final RadialMenuEditModel model;
   private final List<InputBinding> candidates;
   private final Map<Identifier, InputBinding> candidatesById;
   private final RadialMenuEditScreen.Processor processor = new RadialMenuEditScreen.Processor(this);
   private HeaderAndFooterLayout layout;
   private ContainerEventHandler availableContainer;
   private ContainerEventHandler equippedContainer;
   private final Map<Identifier, RadialMenuEditScreen.ActionEntry> availableEntries = new LinkedHashMap<>();
   private final Map<Identifier, RadialMenuEditScreen.ActionEntry> equippedEntries = new LinkedHashMap<>();
   private Identifier focusAfterRebuild;
   private int equippedInsertionIndex;

   public RadialMenuEditScreen(Screen parent, ControllerEntity controller) {
      super(Component.translatable("controlify.radial_menu.editor.title"));
      this.parent = parent;
      this.controller = controller;
      this.model = new RadialMenuEditModel(controller.settings().input.radialMenu.radialActions);
      this.candidates = controller.input().orElseThrow().getAllBindings().stream().filter(RadialIconManager.INSTANCE::isRadialCandidate).toList();
      this.candidatesById = this.candidates
         .stream()
         .collect(Collectors.toMap(InputBinding::id, Function.identity(), (first, ignored) -> first, LinkedHashMap::new));
      this.equippedInsertionIndex = this.model.actions().size();
   }

   protected void init() {
      this.availableEntries.clear();
      this.equippedEntries.clear();
      this.availableContainer = null;
      this.equippedContainer = null;
      this.layout = new HeaderAndFooterLayout(this);
      this.layout.addTitleHeader(this.title, this.font);
      int columnWidth = Math.max(100, (this.width - 8 - 16) / 2);
      GridLayout columns = new GridLayout().columnSpacing(8);
      RowHelper row = columns.createRowHelper(2);
      row.addChild(this.createAvailableColumn(columnWidth));
      row.addChild(this.createEquippedColumn(columnWidth));
      columns.arrangeElements();
      this.layout.addToContents(columns, LayoutSettings::alignHorizontallyCenter);
      LinearLayout footer = LinearLayout.horizontal();
      Button done = (Button)footer.addChild(Button.builder(CommonComponents.GUI_DONE, var1x -> this.commitAndClose()).width(200).build());
      ButtonGuideApi.addGuideToButton(done, ControlifyBindings.GUI_BACK, ButtonGuidePredicate.always());
      this.layout.addToFooter(footer);
      this.layout.visitWidgets(x$0 -> this.addRenderableWidget(x$0));
      this.repositionElements();
   }

   private LinearLayout createAvailableColumn(int width) {
      LinearLayout column = LinearLayout.vertical().spacing(4);
      long availableCount = this.candidates.stream().filter(binding -> !this.model.actions().contains(binding.id())).count();
      column.addChild(new RadialMenuEditScreen.ColumnHeader(width, Component.translatable("controlify.radial_menu.editor.available"), availableCount));
      int entryWidth = width - 8;
      LinearLayout content = LinearLayout.vertical().spacing(2);
      if (this.model.carriedIsEquipped()) {
         content.addChild(
            new RadialMenuEditScreen.TransferTarget(entryWidth, Component.translatable("controlify.radial_menu.editor.remove"), false, this::finishUnequip)
         );
      }

      Map<Component, List<InputBinding>> grouped = this.candidates
         .stream()
         .filter(binding -> !this.model.actions().contains(binding.id()))
         .collect(Collectors.groupingBy(InputBinding::category, LinkedHashMap::new, Collectors.toList()));
      grouped.forEach((category, bindings) -> {
         content.addChild(new RadialMenuEditScreen.SectionDivider(entryWidth, category, false));

         for (InputBinding binding : bindings) {
            RadialMenuEditScreen.ActionEntry entry = new RadialMenuEditScreen.ActionEntry(binding.id(), binding.name(), false, -1, entryWidth);
            this.availableEntries.put(binding.id(), entry);
            content.addChild(entry);
         }
      });
      if (grouped.isEmpty()) {
         content.addChild(new RadialMenuEditScreen.EmptyState(entryWidth, Component.translatable("controlify.radial_menu.editor.none_available")));
      }

      ScrollableLayout scrollable = this.createScrollable(this.padded(content), width);
      scrollable.visitWidgets(widget -> {
         if (widget instanceof ContainerEventHandler container) {
            this.availableContainer = container;
         }
      });
      column.addChild(scrollable);
      return column;
   }

   private LinearLayout createEquippedColumn(int width) {
      LinearLayout column = LinearLayout.vertical().spacing(4);
      column.addChild(
         new RadialMenuEditScreen.ColumnHeader(width, Component.translatable("controlify.radial_menu.editor.equipped"), this.model.actions().size())
      );
      int entryWidth = width - 8;
      LinearLayout content = LinearLayout.vertical().spacing(2);
      List<Identifier> actions = this.model.actions();

      for (int index = 0; index < actions.size(); index++) {
         if (index % 8 == 0) {
            content.addChild(
               new RadialMenuEditScreen.SectionDivider(
                  entryWidth, Component.translatable("controlify.radial_menu.editor.page", new Object[]{index / 8 + 1}), true
               )
            );
         }

         Identifier id = actions.get(index);
         InputBinding binding = this.candidatesById.get(id);
         Component name = (Component)(binding == null
            ? Component.translatable("controlify.radial_menu.editor.missing", new Object[]{id.toString()}).withStyle(ChatFormatting.RED)
            : binding.name());
         RadialMenuEditScreen.ActionEntry entry = new RadialMenuEditScreen.ActionEntry(id, name, true, index, entryWidth);
         this.equippedEntries.put(id, entry);
         content.addChild(entry);
      }

      if (this.model.isCarrying()) {
         content.addChild(
            new RadialMenuEditScreen.TransferTarget(
               entryWidth,
               Component.translatable(this.model.carriedIsEquipped() ? "controlify.radial_menu.editor.move_to_end" : "controlify.radial_menu.editor.add_to_end"),
               true,
               this::finishAtEnd
            )
         );
      } else if (actions.isEmpty()) {
         content.addChild(new RadialMenuEditScreen.EmptyState(entryWidth, Component.translatable("controlify.radial_menu.editor.none")));
      }

      ScrollableLayout scrollable = this.createScrollable(this.padded(content), width);
      scrollable.visitWidgets(widget -> {
         if (widget instanceof ContainerEventHandler container) {
            this.equippedContainer = container;
         }
      });
      column.addChild(scrollable);
      return column;
   }

   private GridLayout padded(LinearLayout content) {
      GridLayout padded = new GridLayout();
      padded.addChild(content, 0, 0, settings -> settings.paddingHorizontal(4).paddingVertical(4));
      padded.arrangeElements();
      return padded;
   }

   private ScrollableLayout createScrollable(Layout content, int width) {
      int height = this.layout.getContentHeight() - 24 - 4;
      ScrollableLayout scrollable = new ScrollableLayout(this.minecraft, content, height, ReserveStrategy.RIGHT);
      scrollable.setScrollbarSpacing(0);
      scrollable.setMinWidth(width);
      scrollable.setMaxHeight(height);
      scrollable.setMinHeight(height);
      return scrollable;
   }

   private void activate(Identifier id, boolean equipped) {
      if (!this.model.isCarrying()) {
         this.model.pickUp(id);
         if (equipped) {
            this.equippedInsertionIndex = this.model.actions().indexOf(id);
         }

         this.focusAfterRebuild = id;
         this.rebuildWidgets();
      } else if (Objects.equals(id, this.model.carried())) {
         this.model.drop();
         this.focusAfterRebuild = id;
         this.rebuildWidgets();
      } else if (equipped) {
         int destination = this.model.actions().indexOf(id);
         if (this.model.carriedIsEquipped()) {
            this.model.moveCarriedTo(destination);
         } else {
            this.model.equipCarried(destination);
         }

         this.focusAfterRebuild = this.model.carried();
         this.model.drop();
         this.rebuildWidgets();
      } else if (this.model.carriedIsEquipped()) {
         this.model.unequipCarried();
         this.focusAfterRebuild = this.model.carried();
         this.model.drop();
         this.rebuildWidgets();
      }
   }

   private boolean moveCarried(ScreenDirection direction) {
      Identifier carried = this.model.carried();
      if (carried == null) {
         return false;
      }

      boolean changed = switch (direction) {
         case LEFT -> {
            if (this.model.carriedIsEquipped()) {
               this.equippedInsertionIndex = this.model.unequipCarried();
               yield true;
            } else {
               yield false;
            }
         }
         case RIGHT -> this.model.equipCarried(this.equippedInsertionIndex);
         case UP -> this.model.moveCarried(-1);
         case DOWN -> this.model.moveCarried(1);
         default -> throw new MatchException(null, null);
      };
      if (changed) {
         if (this.model.carriedIsEquipped()) {
            this.equippedInsertionIndex = this.model.actions().indexOf(carried);
         }

         this.focusAfterRebuild = carried;
         this.rebuildWidgets();
      }

      return changed;
   }

   private void dropCarried() {
      Identifier carried = this.model.carried();
      this.model.drop();
      this.focusAfterRebuild = carried;
      this.rebuildWidgets();
   }

   private void finishUnequip() {
      Identifier carried = this.model.carried();
      this.model.unequipCarried();
      this.model.drop();
      this.focusAfterRebuild = carried;
      this.rebuildWidgets();
   }

   private void finishAtEnd() {
      Identifier carried = this.model.carried();
      if (this.model.carriedIsEquipped()) {
         this.model.moveCarriedTo(this.model.actions().size() - 1);
      } else {
         this.model.equipCarried(this.model.actions().size());
      }

      this.model.drop();
      this.focusAfterRebuild = carried;
      this.rebuildWidgets();
   }

   protected void setInitialFocus() {
      RadialMenuEditScreen.ActionEntry target = this.focusAfterRebuild == null ? null : this.equippedEntries.get(this.focusAfterRebuild);
      ContainerEventHandler container = this.equippedContainer;
      if (target == null && this.focusAfterRebuild != null) {
         target = this.availableEntries.get(this.focusAfterRebuild);
         container = this.availableContainer;
      }

      this.focusAfterRebuild = null;
      if (target != null && container != null) {
         this.setFocused(container);
         container.setFocused(target);
      } else {
         super.setInitialFocus();
      }
   }

   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
      Identifier headerTexture = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
      graphics.blit(RenderPipelines.GUI_TEXTURED, headerTexture, 0, this.layout.getHeaderHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
      Identifier footerTexture = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
      graphics.blit(RenderPipelines.GUI_TEXTURED, footerTexture, 0, this.height - this.layout.getFooterHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   public boolean keyPressed(@NonNull KeyEvent event) {
      if (this.model.isCarrying()) {
         if (event.key() == 257 || event.key() == 32) {
            this.dropCarried();
            return true;
         }

         if (event.key() == 263) {
            this.moveCarried(ScreenDirection.LEFT);
            return true;
         }

         if (event.key() == 262) {
            this.moveCarried(ScreenDirection.RIGHT);
            return true;
         }

         if (event.key() == 265) {
            this.moveCarried(ScreenDirection.UP);
            return true;
         }

         if (event.key() == 264) {
            this.moveCarried(ScreenDirection.DOWN);
            return true;
         }
      }

      return super.keyPressed(event);
   }

   public void onClose() {
      this.commitAndClose();
   }

   private void commitAndClose() {
      List<Identifier> configured = this.controller.settings().input.radialMenu.radialActions;
      if (!configured.equals(this.model.actions())) {
         configured.clear();
         configured.addAll(this.model.actions());
         Controlify.instance().config().markDirty();
         Controlify.instance().config().saveIfDirty();
      }

      MinecraftUtil.setScreen(this.parent);
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.processor;
   }

   private Component trim(Component text, int maxWidth) {
      String value = text.getString();
      if (this.font.width(value) <= maxWidth) {
         return text;
      }

      int ellipsisWidth = this.font.width("...");
      return Component.literal(this.font.plainSubstrByWidth(value, Math.max(0, maxWidth - ellipsisWidth)) + "...");
   }

   private class ActionEntry extends AbstractButton {
      private final Identifier id;
      private final boolean equipped;
      private final int position;
      private final RadialIcon icon;

      private ActionEntry(Identifier id, Component name, boolean equipped, int position, int width) {
         super(0, 0, width, 26, name);
         this.id = id;
         this.equipped = equipped;
         this.position = position;
         InputBinding binding = RadialMenuEditScreen.this.candidatesById.get(id);
         this.icon = binding == null ? RadialIcon.EMPTY : RadialIconManager.INSTANCE.getIcon(binding);
      }

      public void onPress(InputWithModifiers input) {
         RadialMenuEditScreen.this.activate(this.id, this.equipped);
      }

      protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         boolean columnFocused = RadialMenuEditScreen.this.getFocused()
            == (this.equipped ? RadialMenuEditScreen.this.equippedContainer : RadialMenuEditScreen.this.availableContainer);
         boolean focused = this.isFocused() && columnFocused;
         boolean carried = Objects.equals(this.id, RadialMenuEditScreen.this.model.carried());
         int background = focused ? -584044496 : (this.isHovered() ? -869980891 : -1441787888);
         int border = carried ? -13244 : (focused ? -1 : (this.isHovered() ? -5592406 : -11184811));
         graphics.fill(this.getX() + 1, this.getY() + 1, this.getRight() - 1, this.getBottom() - 1, background);
         graphics.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), border);
         if (carried) {
            graphics.fill(this.getX() + 2, this.getY() + 2, this.getX() + 5, this.getBottom() - 2, -13244);
         } else if (this.equipped) {
            graphics.fill(this.getX() + 2, this.getY() + 2, this.getX() + 4, this.getBottom() - 2, -11167267);
         }

         RadialIconExtractor.extract(graphics, this.icon, this.getX() + 7, this.getY() + 5);
         int textX = this.getX() + 28;
         int rightPadding = this.equipped ? 27 : 8;
         int textY = this.getY() + (this.getHeight() - 9) / 2;
         int textColor = carried ? -8858 : -1;
         graphics.text(
            RadialMenuEditScreen.this.font, RadialMenuEditScreen.this.trim(this.getMessage(), this.getRight() - textX - rightPadding), textX, textY, textColor
         );
         if (this.equipped) {
            String slot = Integer.toString(this.position % 8 + 1);
            graphics.text(RadialMenuEditScreen.this.font, slot, this.getRight() - RadialMenuEditScreen.this.font.width(slot) - 8, textY, -7829368);
         }
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
         this.defaultButtonNarrationText(output);
      }
   }

   private class ColumnHeader extends AbstractWidget {
      private final long count;

      private ColumnHeader(int width, Component message, long count) {
         super(0, 0, width, 24, message);
         this.count = count;
         this.active = false;
      }

      protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         String countLabel = Long.toString(this.count);
         int countWidth = RadialMenuEditScreen.this.font.width(countLabel);
         int textY = this.getY() + 3;
         Component heading = RadialMenuEditScreen.this.trim(this.getMessage().copy().withStyle(ChatFormatting.BOLD), this.getWidth() - countWidth - 24);
         graphics.text(RadialMenuEditScreen.this.font, heading, this.getX() + 2, textY, -1);
         graphics.text(RadialMenuEditScreen.this.font, countLabel, this.getRight() - countWidth - 2, textY, -7303024);
         graphics.fill(this.getX(), this.getBottom() - 3, this.getRight(), this.getBottom() - 2, -2007673515);
         graphics.fill(this.getX(), this.getBottom() - 3, this.getX() + Math.min(40, this.getWidth()), this.getBottom() - 2, -22016);
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
      }
   }

   private class EmptyState extends AbstractWidget {
      private EmptyState(int width, Component message) {
         super(0, 0, width, 52, message);
         this.active = false;
      }

      protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         graphics.centeredText(
            RadialMenuEditScreen.this.font,
            RadialMenuEditScreen.this.trim(this.getMessage(), this.getWidth() - 16),
            this.getX() + this.getWidth() / 2,
            this.getY() + (this.getHeight() - 9) / 2,
            -8947849
         );
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
      }
   }

   public static class Processor extends ScreenProcessor<RadialMenuEditScreen> {
      public Processor(RadialMenuEditScreen screen) {
         super(screen);
      }

      @Override
      protected void handleComponentNavigation(ControllerEntity controller) {
         if (!this.screen.model.isCarrying()) {
            super.handleComponentNavigation(controller);
         } else {
            boolean moved = false;
            if (ControlifyBindings.GUI_NAVI_LEFT.on(controller).justPressed()) {
               moved = this.screen.moveCarried(ScreenDirection.LEFT);
            } else if (ControlifyBindings.GUI_NAVI_RIGHT.on(controller).justPressed()) {
               moved = this.screen.moveCarried(ScreenDirection.RIGHT);
            } else if (ControlifyBindings.GUI_NAVI_UP.on(controller).justPressed()) {
               moved = this.screen.moveCarried(ScreenDirection.UP);
            } else if (ControlifyBindings.GUI_NAVI_DOWN.on(controller).justPressed()) {
               moved = this.screen.moveCarried(ScreenDirection.DOWN);
            }

            if (moved) {
               playFocusChangeSound();
               controller.hdHaptics().ifPresent(haptics -> haptics.playHaptic(HapticEffects.NAVIGATE));
            }
         }
      }

      @Override
      protected void handleButtons(ControllerEntity controller) {
         if (this.screen.model.isCarrying() && ControlifyBindings.GUI_PRESS.on(controller).guiPressed().get()) {
            this.screen.dropCarried();
            playClackSound();
         } else {
            super.handleButtons(controller);
         }
      }

      @Override
      public VirtualMouseBehaviour virtualMouseBehaviour() {
         return VirtualMouseBehaviour.DISABLED;
      }
   }

   private class SectionDivider extends AbstractWidget {
      private final boolean equipped;

      private SectionDivider(int width, Component message, boolean equipped) {
         super(0, 0, width, 19, message);
         this.equipped = equipped;
      }

      protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         Component label = RadialMenuEditScreen.this.trim(this.getMessage(), this.getWidth() - 20);
         int textY = this.getY() + (this.getHeight() - 9) / 2;
         int lineY = this.getY() + this.getHeight() / 2;
         int textWidth = RadialMenuEditScreen.this.font.width(label);
         boolean columnFocused = RadialMenuEditScreen.this.getFocused()
            == (this.equipped ? RadialMenuEditScreen.this.equippedContainer : RadialMenuEditScreen.this.availableContainer);
         boolean focused = this.isFocused() && columnFocused;
         if (focused) {
            graphics.fill(this.getX(), this.getY() + 1, this.getRight(), this.getBottom() - 1, -2010107856);
            graphics.fill(this.getX() + 1, this.getY() + 2, this.getX() + 3, this.getBottom() - 2, -13244);
         }

         graphics.text(RadialMenuEditScreen.this.font, label, this.getX() + 5, textY, focused ? -1 : -22016);
         graphics.fill(this.getX() + textWidth + 12, lineY, this.getRight() - 5, lineY + 1, focused ? -5592406 : -2007673515);
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
         output.add(NarratedElementType.TITLE, this.getMessage());
      }
   }

   private class TransferTarget extends AbstractButton {
      private final boolean equipped;
      private final Runnable action;

      private TransferTarget(int width, Component message, boolean equipped, Runnable action) {
         super(0, 0, width, 26, message);
         this.equipped = equipped;
         this.action = action;
      }

      public void onPress(InputWithModifiers input) {
         this.action.run();
      }

      protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         boolean columnFocused = RadialMenuEditScreen.this.getFocused()
            == (this.equipped ? RadialMenuEditScreen.this.equippedContainer : RadialMenuEditScreen.this.availableContainer);
         boolean focused = this.isFocused() && columnFocused;
         int background = focused ? -1154469840 : (this.isHovered() ? -1440406235 : 1712328720);
         int border = focused ? -1 : (this.isHovered() ? -5592406 : -8947849);
         graphics.fill(this.getX() + 1, this.getY() + 1, this.getRight() - 1, this.getBottom() - 1, background);
         graphics.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), border);
         graphics.centeredText(
            RadialMenuEditScreen.this.font,
            RadialMenuEditScreen.this.trim(this.getMessage(), this.getWidth() - 16),
            this.getX() + this.getWidth() / 2,
            this.getY() + (this.getHeight() - 9) / 2,
            -13244
         );
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
         this.defaultButtonNarrationText(output);
      }
   }
}
