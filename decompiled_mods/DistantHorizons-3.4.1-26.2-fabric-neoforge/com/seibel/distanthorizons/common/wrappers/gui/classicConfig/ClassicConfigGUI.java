package com.seibel.distanthorizons.common.wrappers.gui.classicConfig;

import com.seibel.distanthorizons.common.wrappers.gui.GuiHelper;
import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigUIComment;
import com.seibel.distanthorizons.core.config.types.enums.EConfigCommentTextPosition;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.config.IConfigGui;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class ClassicConfigGUI {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final DhLogger RATE_LIMITED_LOGGER = new DhLoggerBuilder().maxCountPerSecond(1).build();
   public static final ClassicConfigGUI.ConfigCoreInterface CONFIG_CORE_INTERFACE = new ClassicConfigGUI.ConfigCoreInterface();
   public static final Pattern INTEGER_ONLY_REGEX = Pattern.compile("(-?[0-9]*)");
   public static final Pattern DECIMAL_ONLY_REGEX = Pattern.compile("-?([\\d]+\\.?[\\d]*|[\\d]*\\.?[\\d]+|\\.)");

   public static Screen getScreen(Screen parent, String category) {
      return new DhConfigScreen(parent, category);
   }

   public static class ConfigCoreInterface implements IConfigGui {
      public final ArrayList<Runnable> onScreenChangeListenerList = new ArrayList<>();

      @Override
      public void addOnScreenChangeListener(Runnable newListener) {
         this.onScreenChangeListenerList.add(newListener);
      }

      @Override
      public void removeOnScreenChangeListener(Runnable oldListener) {
         this.onScreenChangeListenerList.remove(oldListener);
      }
   }

   public static class ConfigListWidget extends ContainerObjectSelectionList<ClassicConfigGUI.DhButtonEntry> {
      Font textRenderer;

      public ConfigListWidget(Minecraft minecraftClient, int canvasWidth, int canvasHeight, int topMargin, int botMargin, int itemSpacing) {
         super(minecraftClient, canvasWidth, canvasHeight - (topMargin + botMargin), topMargin, itemSpacing);
         this.centerListVertically = false;
         this.textRenderer = minecraftClient.font;
      }

      public void addButton(
         DhConfigScreen gui, AbstractConfigBase dhConfigType, AbstractWidget button, AbstractWidget resetButton, AbstractWidget indexButton, Component text
      ) {
         this.addEntry(new ClassicConfigGUI.DhButtonEntry(gui, dhConfigType, button, text, resetButton, indexButton));
      }

      public int getRowWidth() {
         return 10000;
      }

      public AbstractWidget getHoveredButton(double mouseX, double mouseY) {
         for (ClassicConfigGUI.DhButtonEntry buttonEntry : this.children()) {
            AbstractWidget button = buttonEntry.button;
            if (button != null && button.visible) {
               double minX = button.getX();
               double minY = button.getY();
               double maxX = minX + button.getWidth();
               double maxY = minY + button.getHeight();
               if (mouseX >= minX && mouseX < maxX && mouseY >= minY && mouseY < maxY) {
                  return button;
               }
            }
         }

         return null;
      }
   }

   public static class ConfigScreenConfigs {
      public static final int SPACE_FROM_RIGHT_SCREEN = 10;
      public static final int SPACE_BETWEEN_TEXT_AND_OPTION_FIELD = 8;
      public static final int BUTTON_WIDTH_SPACING = 5;
      public static final int RESET_BUTTON_WIDTH = 60;
      public static final int RESET_BUTTON_HEIGHT = 20;
      public static final int OPTION_FIELD_WIDTH = 150;
      public static final int OPTION_FIELD_HEIGHT = 20;
      public static final int CATEGORY_BUTTON_WIDTH = 200;
      public static final int CATEGORY_BUTTON_HEIGHT = 20;
   }

   public static class DhButtonEntry extends Entry<ClassicConfigGUI.DhButtonEntry> {
      private static final Font textRenderer = Minecraft.getInstance().font;
      private final DhConfigScreen gui;
      private final AbstractWidget indexButton;
      private final AbstractWidget resetButton;
      private final AbstractWidget button;
      private final Component text;
      private final List<AbstractWidget> children = new ArrayList<>();
      @NotNull
      private final EConfigCommentTextPosition textPosition;
      public final AbstractConfigBase dhConfigType;
      public static final Map<AbstractWidget, Component> TEXT_BY_WIDGET = new HashMap<>();
      public static final Map<AbstractWidget, ClassicConfigGUI.DhButtonEntry> BUTTON_BY_WIDGET = new HashMap<>();

      public DhButtonEntry(
         DhConfigScreen gui, AbstractConfigBase dhConfigType, AbstractWidget button, Component text, AbstractWidget resetButton, AbstractWidget indexButton
      ) {
         TEXT_BY_WIDGET.put(button, text);
         BUTTON_BY_WIDGET.put(button, this);
         this.gui = gui;
         this.dhConfigType = dhConfigType;
         this.button = button;
         this.resetButton = resetButton;
         this.text = text;
         this.indexButton = indexButton;
         if (button != null) {
            this.children.add(button);
         }

         if (resetButton != null) {
            this.children.add(resetButton);
         }

         if (indexButton != null) {
            this.children.add(indexButton);
         }

         EConfigCommentTextPosition textPosition = null;
         if (this.dhConfigType instanceof ConfigUIComment) {
            textPosition = ((ConfigUIComment)this.dhConfigType).textPosition;
         }

         if (textPosition == null) {
            if (this.button != null) {
               textPosition = EConfigCommentTextPosition.RIGHT_JUSTIFIED;
            } else {
               textPosition = EConfigCommentTextPosition.CENTERED_OVER_BUTTONS;
            }
         }

         this.textPosition = textPosition;
      }

      public void extractContent(GuiGraphicsExtractor matrices, int mouseX, int mouseY, boolean hovered, float tickDelta) {
         try {
            int y = this.getY();
            if (this.button != null) {
               GuiHelper.SetY(this.button, y);
               this.button.extractRenderState(matrices, mouseX, mouseY, tickDelta);
            }

            if (this.resetButton != null) {
               GuiHelper.SetY(this.resetButton, y);
               this.resetButton.extractRenderState(matrices, mouseX, mouseY, tickDelta);
            }

            if (this.indexButton != null) {
               GuiHelper.SetY(this.indexButton, y);
               this.indexButton.extractRenderState(matrices, mouseX, mouseY, tickDelta);
            }

            if (this.text != null) {
               int translatedLength = textRenderer.width(this.text);
               int textXPos;
               if (this.textPosition == EConfigCommentTextPosition.RIGHT_JUSTIFIED) {
                  textXPos = this.gui.width - translatedLength - 8 - 10 - 150 - 5 - 60;
               } else if (this.textPosition == EConfigCommentTextPosition.CENTERED_OVER_BUTTONS) {
                  textXPos = this.gui.width - translatedLength / 2 - 100 - 10;
               } else {
                  if (this.textPosition != EConfigCommentTextPosition.CENTER_OF_SCREEN) {
                     throw new UnsupportedOperationException("No text position render defined for [" + this.textPosition + "]");
                  }

                  textXPos = this.gui.width / 2 - translatedLength / 2;
               }

               matrices.text(textRenderer, this.text, textXPos, y + 5, -1);
            }
         } catch (Exception e) {
            ClassicConfigGUI.RATE_LIMITED_LOGGER.error("Unexpected gui rendering issue: [" + e.getMessage() + "]", e);
         }
      }

      @NotNull
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @NotNull
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }
   }
}
