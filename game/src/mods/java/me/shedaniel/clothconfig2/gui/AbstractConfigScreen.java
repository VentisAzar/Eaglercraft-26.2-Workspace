package me.shedaniel.clothconfig2.gui;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import me.shedaniel.clothconfig2.api.AbstractConfigEntry;
import me.shedaniel.clothconfig2.api.ConfigScreen;
import me.shedaniel.clothconfig2.api.Modifier;
import me.shedaniel.clothconfig2.api.ModifierKeyCode;
import me.shedaniel.clothconfig2.api.TickableWidget;
import me.shedaniel.clothconfig2.api.Tooltip;
import me.shedaniel.clothconfig2.gui.entries.KeyCodeEntry;
import me.shedaniel.math.Color;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class AbstractConfigScreen extends Screen implements ConfigScreen {
   protected static final Identifier CONFIG_TEX = Identifier.fromNamespaceAndPath("cloth-config2", "textures/gui/cloth_config.png");
   private final Identifier backgroundLocation;
   protected boolean confirmSave;
   protected final Screen parent;
   private boolean alwaysShowTabs = false;
   private boolean transparentBackground = false;
   @Nullable
   private Component defaultFallbackCategory = null;
   public int selectedCategoryIndex = 0;
   private boolean editable = true;
   private KeyCodeEntry focusedBinding;
   private ModifierKeyCode startedKeyCode = null;
   private final List<Tooltip> tooltips = Lists.newArrayList();
   @Nullable
   private Runnable savingRunnable = null;
   @Nullable
   protected Consumer<Screen> afterInitConsumer = null;

   protected AbstractConfigScreen(Screen parent, Component title, Identifier backgroundLocation) {
      super(title);
      this.parent = parent;
      this.backgroundLocation = backgroundLocation;
   }

   public List<GuiEventListener> childrenL() {
      return (List<GuiEventListener>)(List<?>)super.children();
   }

   @Override
   public void setSavingRunnable(@Nullable Runnable savingRunnable) {
      this.savingRunnable = savingRunnable;
   }

   @Override
   public void setAfterInitConsumer(@Nullable Consumer<Screen> afterInitConsumer) {
      this.afterInitConsumer = afterInitConsumer;
   }

   @Override
   public Identifier getBackgroundLocation() {
      return this.backgroundLocation;
   }

   @Override
   public boolean isRequiresRestart() {
      for (List<AbstractConfigEntry<?>> entries : this.getCategorizedEntries().values()) {
         for (AbstractConfigEntry<?> entry : entries) {
            if (entry.getConfigError().isEmpty() && entry.isEdited() && entry.isRequiresRestart()) {
               return true;
            }
         }
      }

      return false;
   }

   public abstract Map<Component, List<AbstractConfigEntry<?>>> getCategorizedEntries();

   @Override
   public boolean isEdited() {
      for (List<AbstractConfigEntry<?>> entries : this.getCategorizedEntries().values()) {
         for (AbstractConfigEntry<?> entry : entries) {
            if (entry.isEdited()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isShowingTabs() {
      return this.isAlwaysShowTabs() || this.getCategorizedEntries().size() > 1;
   }

   public boolean isAlwaysShowTabs() {
      return this.alwaysShowTabs;
   }

   @Internal
   public void setAlwaysShowTabs(boolean alwaysShowTabs) {
      this.alwaysShowTabs = alwaysShowTabs;
   }

   public boolean isTransparentBackground() {
      return this.transparentBackground;
   }

   @Internal
   public void setTransparentBackground(boolean transparentBackground) {
      this.transparentBackground = transparentBackground;
   }

   public Component getFallbackCategory() {
      return this.defaultFallbackCategory != null ? this.defaultFallbackCategory : this.getCategorizedEntries().keySet().iterator().next();
   }

   @Internal
   public void setFallbackCategory(@Nullable Component defaultFallbackCategory) {
      this.defaultFallbackCategory = defaultFallbackCategory;
      List<Component> categories = Lists.newArrayList(this.getCategorizedEntries().keySet());

      for (int i = 0; i < categories.size(); i++) {
         Component category = categories.get(i);
         if (category.equals(this.getFallbackCategory())) {
            this.selectedCategoryIndex = i;
            break;
         }
      }
   }

   @Override
   public void saveAll(boolean openOtherScreens) {
      for (List<AbstractConfigEntry<?>> entries : Lists.newArrayList(this.getCategorizedEntries().values())) {
         for (AbstractConfigEntry<?> entry : entries) {
            entry.save();
         }
      }

      this.save();
      if (openOtherScreens) {
         if (this.isRequiresRestart()) {
            this.minecraft.gui.setScreen(new ClothRequiresRestartScreen(this.parent));
         } else {
            this.minecraft.gui.setScreen(this.parent);
         }
      }
   }

   public void save() {
      Optional.ofNullable(this.savingRunnable).ifPresent(Runnable::run);
   }

   public boolean isEditable() {
      return this.editable;
   }

   @Internal
   public void setEditable(boolean editable) {
      this.editable = editable;
   }

   @Internal
   public void setConfirmSave(boolean confirmSave) {
      this.confirmSave = confirmSave;
   }

   public KeyCodeEntry getFocusedBinding() {
      return this.focusedBinding;
   }

   @Internal
   public void setFocusedBinding(KeyCodeEntry focusedBinding) {
      this.focusedBinding = focusedBinding;
      if (focusedBinding != null) {
         this.startedKeyCode = this.focusedBinding.getValue();
         this.startedKeyCode.setKeyCodeAndModifier(InputConstants.UNKNOWN, Modifier.none());
      } else {
         this.startedKeyCode = null;
      }
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      if (this.focusedBinding != null && this.startedKeyCode != null && !this.startedKeyCode.isUnknown() && this.focusedBinding.isAllowMouse()) {
         this.focusedBinding.setValue(this.startedKeyCode);
         this.setFocusedBinding(null);
         return true;
      } else {
         return super.mouseReleased(event);
      }
   }

   public boolean keyReleased(KeyEvent event) {
      if (this.focusedBinding != null && this.startedKeyCode != null && this.focusedBinding.isAllowKey()) {
         this.focusedBinding.setValue(this.startedKeyCode);
         this.setFocusedBinding(null);
         return true;
      } else {
         return super.keyReleased(event);
      }
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (this.focusedBinding != null && this.startedKeyCode != null && this.focusedBinding.isAllowMouse()) {
         if (this.startedKeyCode.isUnknown()) {
            this.startedKeyCode.setKeyCode(Type.MOUSE.getOrCreate(event.button()));
         } else if (this.focusedBinding.isAllowModifiers() && this.startedKeyCode.getType() == Type.KEYSYM) {
            int code = this.startedKeyCode.getKeyCode().getValue();
            if (event.hasControlDown()) {
               Modifier modifier = this.startedKeyCode.getModifier();
               this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), true, modifier.hasShift()));
               this.startedKeyCode.setKeyCode(Type.MOUSE.getOrCreate(event.button()));
               return true;
            }

            if (event.hasShiftDown()) {
               Modifier modifier = this.startedKeyCode.getModifier();
               this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), modifier.hasControl(), true));
               this.startedKeyCode.setKeyCode(Type.MOUSE.getOrCreate(event.button()));
               return true;
            }

            if (event.hasAltDown()) {
               Modifier modifier = this.startedKeyCode.getModifier();
               this.startedKeyCode.setModifier(Modifier.of(true, modifier.hasControl(), modifier.hasShift()));
               this.startedKeyCode.setKeyCode(Type.MOUSE.getOrCreate(event.button()));
               return true;
            }
         }

         return true;
      } else {
         return this.focusedBinding != null ? true : super.mouseClicked(event, doubleClick);
      }
   }

   public boolean keyPressed(KeyEvent event) {
      if (this.focusedBinding == null || !this.focusedBinding.isAllowKey() && event.key() != 256) {
         if (this.focusedBinding != null && !event.isEscape()) {
            return true;
         } else {
            return event.isEscape() && this.shouldCloseOnEsc() ? this.quit() : super.keyPressed(event);
         }
      } else {
         if (event.key() != 256) {
            if (this.startedKeyCode.isUnknown()) {
               this.startedKeyCode.setKeyCode(InputConstants.getKey(event));
            } else if (this.focusedBinding.isAllowModifiers()) {
               if (this.startedKeyCode.getType() == Type.KEYSYM) {
                  int code = this.startedKeyCode.getKeyCode().getValue();
                  if (event.hasControlDown()) {
                     Modifier modifier = this.startedKeyCode.getModifier();
                     this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), true, modifier.hasShift()));
                     this.startedKeyCode.setKeyCode(InputConstants.getKey(event));
                     return true;
                  }

                  if (event.hasShiftDown()) {
                     Modifier modifier = this.startedKeyCode.getModifier();
                     this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), modifier.hasControl(), true));
                     this.startedKeyCode.setKeyCode(InputConstants.getKey(event));
                     return true;
                  }

                  if (event.hasAltDown()) {
                     Modifier modifier = this.startedKeyCode.getModifier();
                     this.startedKeyCode.setModifier(Modifier.of(true, modifier.hasControl(), modifier.hasShift()));
                     this.startedKeyCode.setKeyCode(InputConstants.getKey(event));
                     return true;
                  }
               }

               if (event.hasControlDown()) {
                  Modifier modifier = this.startedKeyCode.getModifier();
                  this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), true, modifier.hasShift()));
                  return true;
               }

               if (event.hasShiftDown()) {
                  Modifier modifier = this.startedKeyCode.getModifier();
                  this.startedKeyCode.setModifier(Modifier.of(modifier.hasAlt(), modifier.hasControl(), true));
                  return true;
               }

               if (event.hasAltDown()) {
                  Modifier modifier = this.startedKeyCode.getModifier();
                  this.startedKeyCode.setModifier(Modifier.of(true, modifier.hasControl(), modifier.hasShift()));
                  return true;
               }
            }
         } else {
            this.focusedBinding.setValue(ModifierKeyCode.unknown());
            this.setFocusedBinding(null);
         }

         return true;
      }
   }

   protected final boolean quit() {
      if (this.confirmSave && this.isEdited()) {
         this.minecraft
            .gui
            .setScreen(
               new ConfirmScreen(
                  new AbstractConfigScreen.QuitSaveConsumer(),
                  Component.translatable("text.cloth-config.quit_config"),
                  Component.translatable("text.cloth-config.quit_config_sure"),
                  Component.translatable("text.cloth-config.quit_discard"),
                  Component.translatable("gui.cancel")
               )
            );
      } else {
         this.minecraft.gui.setScreen(this.parent);
      }

      return true;
   }

   public void tick() {
      super.tick();
      boolean edited = this.isEdited();
      Optional.ofNullable(this.getQuitButton())
         .ifPresent(button -> button.setMessage(edited ? Component.translatable("text.cloth-config.cancel_discard") : Component.translatable("gui.cancel")));

      for (GuiEventListener child : this.children()) {
         if (child instanceof TickableWidget widget) {
            widget.tick();
         }
      }
   }

   @Nullable
   protected AbstractWidget getQuitButton() {
      return null;
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      super.extractRenderState(graphics, mouseX, mouseY, delta);

      for (Tooltip tooltip : this.tooltips) {
         graphics.setTooltipForNextFrame(Minecraft.getInstance().font, tooltip.getText(), tooltip.getX(), tooltip.getY());
      }

      this.tooltips.clear();
   }

   @Override
   public void addTooltip(Tooltip tooltip) {
      this.tooltips.add(tooltip);
   }

   @Deprecated
   protected void overlayBackground(GuiGraphicsExtractor graphics, Rectangle rect, int red, int green, int blue, int alpha) {
      graphics.blit(
         RenderPipelines.GUI_TEXTURED,
         this.getBackgroundLocation(),
         rect.getMinX(),
         rect.getMinY(),
         rect.getMaxX(),
         rect.getMaxY(),
         rect.getWidth(),
         rect.getHeight(),
         rect.getWidth(),
         rect.getHeight(),
         32,
         32,
         Color.ofRGBA(red, green, blue, alpha).getColor()
      );
   }

   public static void handleClickEvent(ClickEvent clickEvent, Minecraft minecraft, @Nullable Screen screen) {
      Screen.defaultHandleClickEvent(clickEvent, minecraft, screen);
   }

   private class QuitSaveConsumer implements BooleanConsumer {
      public void accept(boolean t) {
         if (!t) {
            AbstractConfigScreen.this.minecraft.gui.setScreen(AbstractConfigScreen.this);
         } else {
            AbstractConfigScreen.this.minecraft.gui.setScreen(AbstractConfigScreen.this.parent);
         }
      }
   }
}
