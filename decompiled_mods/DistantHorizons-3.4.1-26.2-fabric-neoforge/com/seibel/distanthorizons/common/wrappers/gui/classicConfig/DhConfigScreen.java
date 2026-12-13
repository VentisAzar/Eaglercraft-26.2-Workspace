package com.seibel.distanthorizons.common.wrappers.gui.classicConfig;

import com.mojang.blaze3d.platform.InputConstants;
import com.seibel.distanthorizons.api.enums.config.DisallowSelectingViaConfigGui;
import com.seibel.distanthorizons.common.wrappers.gui.DhScreen;
import com.seibel.distanthorizons.common.wrappers.gui.DhScreenUtil;
import com.seibel.distanthorizons.common.wrappers.gui.GuiHelper;
import com.seibel.distanthorizons.common.wrappers.gui.TexturedButtonWidget;
import com.seibel.distanthorizons.common.wrappers.gui.config.ConfigGuiInfo;
import com.seibel.distanthorizons.common.wrappers.gui.updater.ChangelogScreen;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftClientWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.ConfigHandler;
import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigCategory;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.config.types.ConfigUIButton;
import com.seibel.distanthorizons.core.config.types.ConfigUIComment;
import com.seibel.distanthorizons.core.config.types.ConfigUISpacer;
import com.seibel.distanthorizons.core.config.types.ConfigUiLinkedEntry;
import com.seibel.distanthorizons.core.config.types.enums.EConfigValidity;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.jar.updater.SelfUpdater;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.AnnotationUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.config.ILangWrapper;
import com.seibel.distanthorizons.coreapi.ModInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

class DhConfigScreen extends DhScreen {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final ILangWrapper LANG_WRAPPER = SingletonInjector.INSTANCE.get(ILangWrapper.class);
   private static final String TRANSLATION_PREFIX = "distanthorizons.config.";
   private static final MinecraftClientWrapper MC_CLIENT = MinecraftClientWrapper.INSTANCE;
   private final Screen parent;
   private final String category;
   private ClassicConfigGUI.ConfigListWidget configListWidget;
   private boolean reload = false;
   private Button doneButton;

   protected DhConfigScreen(Screen parent, String category) {
      super(
         GuiHelper.Translatable(
            LANG_WRAPPER.langExists("distanthorizons.config" + (category.isEmpty() ? "." + category : "") + ".title")
               ? "distanthorizons.config.title"
               : "distanthorizons.config" + (category.isEmpty() ? "" : "." + category) + ".title"
         )
      );
      this.parent = parent;
      this.category = category;
   }

   public void tick() {
      super.tick();
   }

   protected void init() {
      super.init();
      if (!this.reload) {
         ConfigHandler.INSTANCE.configFileHandler.loadFromFile();
      }

      if (Config.Client.Advanced.AutoUpdater.enableAutoUpdater.get() && !ModInfo.IS_DEV_BUILD) {
         this.addBtn(
            new TexturedButtonWidget(
               this.width - 28,
               this.height - 28,
               20,
               20,
               0,
               0,
               0,
               Identifier.fromNamespaceAndPath("distanthorizons", "textures/gui/changelog.png"),
               20,
               20,
               buttonWidget -> {
                  ChangelogScreen changelogScreen = new ChangelogScreen(this);
                  if (changelogScreen.usable) {
                     DhScreenUtil.setScreen(changelogScreen);
                  } else {
                     LOGGER.warn("Changelog was not able to open");
                  }
               },
               GuiHelper.Translatable("distanthorizons.updater.title")
            )
         );
      }

      this.addBtn(GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.general.back"), this.width / 2 - 154, this.height - 28, 150, 20, button -> {
         ConfigHandler.INSTANCE.configFileHandler.loadFromFile();
         DhScreenUtil.setScreen(this.parent);
      }));
      this.doneButton = this.addBtn(
         GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.general.done"), this.width / 2 + 4, this.height - 28, 150, 20, button -> {
            ConfigHandler.INSTANCE.configFileHandler.saveToFile();
            DhScreenUtil.setScreen(this.parent);
         })
      );
      this.configListWidget = new ClassicConfigGUI.ConfigListWidget(this.minecraft, this.width * 2, this.height, 32, 32, 25);
      this.addWidget(this.configListWidget);

      for (AbstractConfigBase<?> configEntry : ConfigHandler.INSTANCE.configBaseList) {
         try {
            if (configEntry.getCategory().matches(this.category) && configEntry.getAppearance().showInGui) {
               this.addMenuItem(configEntry);
            }
         } catch (Exception e) {
            String message = "ERROR: Failed to show [" + configEntry.getNameAndCategory() + "], error: [" + e.getMessage() + "]";
            if (configEntry.get() != null) {
               message = message + " with the value [" + configEntry.get() + "] with type [" + configEntry.getType() + "]";
            }

            LOGGER.error(message, e);
         }
      }

      ClassicConfigGUI.CONFIG_CORE_INTERFACE.onScreenChangeListenerList.forEach(listener -> listener.run());
   }

   private void addMenuItem(AbstractConfigBase<?> configEntry) {
      this.trySetupConfigEntry(configEntry);
      if (!this.tryCreateInputField(configEntry)) {
         if (!this.tryCreateCategoryButton(configEntry)) {
            if (!this.tryCreateButton(configEntry)) {
               if (!this.tryCreateComment(configEntry)) {
                  if (!this.tryCreateSpacer(configEntry)) {
                     if (!this.tryCreateLinkedEntry(configEntry)) {
                        LOGGER.warn("Config [" + configEntry.getNameAndCategory() + "] failed to show. Please try something like changing its type.");
                     }
                  }
               }
            }
         }
      }
   }

   private void trySetupConfigEntry(AbstractConfigBase<?> configMenuOption) {
      configMenuOption.guiValue = new ConfigGuiInfo();
      Class<?> configValueClass = configMenuOption.getType();
      if (configMenuOption instanceof ConfigEntry<?> configEntry) {
         if (configValueClass == Integer.class) {
            setupTextMenuOption(configEntry, Integer::parseInt, ClassicConfigGUI.INTEGER_ONLY_REGEX, true);
         } else if (configValueClass == Double.class) {
            setupTextMenuOption(configEntry, Double::parseDouble, ClassicConfigGUI.DECIMAL_ONLY_REGEX, false);
         } else if (configValueClass == Float.class) {
            setupTextMenuOption(configEntry, Float::parseFloat, ClassicConfigGUI.DECIMAL_ONLY_REGEX, false);
         } else if (configValueClass == String.class || configValueClass == List.class) {
            setupTextMenuOption(configEntry, String::length, null, true);
         } else if (configValueClass == Boolean.class) {
            ConfigEntry<Boolean> booleanConfigEntry = (ConfigEntry<Boolean>)configEntry;
            this.setupBooleanMenuOption(booleanConfigEntry);
         } else if (configValueClass.isEnum()) {
            ConfigEntry<Enum<?>> enumConfigEntry = (ConfigEntry<Enum<?>>)configEntry;
            Class<? extends Enum<?>> configEnumClass = (Class<? extends Enum<?>>)configValueClass;
            setupEnumMenuOption(enumConfigEntry, configEnumClass);
         } else {
            LOGGER.error("No definition for config with type: [" + configValueClass.getName() + "], for config: [" + configMenuOption.name + "].");
         }
      }
   }

   private static void setupTextMenuOption(
      AbstractConfigBase<?> configMenuOption, Function<String, Number> parsingFunc, @Nullable Pattern pattern, boolean cast
   ) {
      ConfigGuiInfo configGuiInfo = (ConfigGuiInfo)configMenuOption.guiValue;
      configGuiInfo.tooltipFunction = (editBox, button) -> stringValue -> {
         boolean isNumber = pattern != null;
         stringValue = stringValue.trim();
         if (!stringValue.isEmpty() && isNumber && !pattern.matcher(stringValue).matches()) {
            return false;
         }

         Number numberValue = configMenuOption.typeIsFloatingPointNumber() ? 0.0 : 0.0;
         configGuiInfo.errorMessage = null;
         if (isNumber && !stringValue.isEmpty() && !stringValue.equals("-") && !stringValue.equals(".")) {
            ConfigEntry<Number> numberConfigEntry = (ConfigEntry<Number>)configMenuOption;

            try {
               numberValue = parsingFunc.apply(stringValue);
            } catch (Exception e) {
               numberValue = null;
            }

            EConfigValidity validity = numberConfigEntry.getValidity(numberValue);
            switch (validity) {
               case VALID:
                  configGuiInfo.errorMessage = null;
                  break;
               case NUMBER_TOO_LOW:
                  configGuiInfo.errorMessage = GuiHelper.TextOrTranslatable("§cMinimum length is " + numberConfigEntry.getMin());
                  break;
               case NUMBER_TOO_HIGH:
                  configGuiInfo.errorMessage = GuiHelper.TextOrTranslatable("§cMaximum length is " + numberConfigEntry.getMax());
                  break;
               case INVALID:
                  configGuiInfo.errorMessage = GuiHelper.TextOrTranslatable("§cValue is invalid");
            }
         }

         editBox.setTextColor(((ConfigEntry)configMenuOption).getValidity(numberValue) == EConfigValidity.VALID ? -1 : -34953);
         if (configMenuOption.getType() == String.class || configMenuOption.getType() == List.class) {
            ((AbstractConfigBase<String>)((ConfigEntry)configMenuOption)).uiSetWithoutSaving(stringValue);
         } else if (((AbstractConfigBase<Number>)((ConfigEntry)configMenuOption)).getValidity(numberValue) == EConfigValidity.VALID) {
            if (!cast) {
               ((AbstractConfigBase<Number>)((ConfigEntry)configMenuOption)).uiSetWithoutSaving(numberValue);
            } else {
               ((AbstractConfigBase<Integer>)((ConfigEntry)configMenuOption)).uiSetWithoutSaving(numberValue != null ? numberValue.intValue() : 0);
            }
         }

         return true;
      };
   }

   private void setupBooleanMenuOption(ConfigEntry<Boolean> booleanConfigEntry) {
      Function<Object, Component> func = value -> GuiHelper.Translatable("distanthorizons.general." + ((Boolean)value ? "true" : "false"))
         .withStyle((Boolean)value ? ChatFormatting.GREEN : ChatFormatting.RED);
      ConfigGuiInfo configGuiInfo = (ConfigGuiInfo)booleanConfigEntry.guiValue;
      configGuiInfo.buttonOptionMap = new SimpleEntry<>(
         button -> {
            button.active = !booleanConfigEntry.apiIsOverriding();
            booleanConfigEntry.uiSetWithoutSaving(!booleanConfigEntry.get());

            for (AbstractConfigBase<?> configBase : ConfigHandler.INSTANCE.configBaseList) {
               if (configBase instanceof ConfigEntry
                  && ((ConfigEntry)configBase).getOnlyEnabledWhen() == booleanConfigEntry
                  && configBase.getCategory().matches(this.category)) {
                  this.reload = true;
                  DhScreenUtil.setScreen(this);
                  return;
               }
            }

            button.setMessage(func.apply(booleanConfigEntry.get()));
         },
         func
      );
   }

   private static void setupEnumMenuOption(ConfigEntry<Enum<?>> enumConfigEntry, Class<? extends Enum<?>> enumClass) {
      List<Enum<?>> enumList = Arrays.asList((Enum<?>[])enumClass.getEnumConstants());
      ConfigGuiInfo configGuiInfo = (ConfigGuiInfo)enumConfigEntry.guiValue;
      String translatableEnumPrefix = "distanthorizons.config.enum." + enumClass.getSimpleName() + ".";
      Function<Object, Component> getEnumTranslatableFunc = value -> GuiHelper.Translatable(translatableEnumPrefix + value.toString());
      configGuiInfo.buttonOptionMap = new SimpleEntry<>(
         button -> {
            int startingIndex = enumList.indexOf(enumConfigEntry.get());
            Enum<?> enumValue = enumList.get(startingIndex);
            boolean shiftPressed = InputConstants.isKeyDown(MC_CLIENT.getGlfwWindowId(), 340) || InputConstants.isKeyDown(MC_CLIENT.getGlfwWindowId(), 344);
            int index = shiftPressed ? startingIndex - 1 : startingIndex + 1;
            if (index >= enumList.size()) {
               index = 0;
            } else if (index < 0) {
               index = enumList.size() - 1;
            }

            while (index != startingIndex) {
               enumValue = enumList.get(index);
               boolean selectable = !AnnotationUtil.doesEnumHaveAnnotation(enumValue, DisallowSelectingViaConfigGui.class);
               if (selectable) {
                  ConfigEntry.IShowEnumOptionFunc showEnumFunc = enumConfigEntry.getShowEnumOptionFunc();
                  if (showEnumFunc != null) {
                     selectable = showEnumFunc.shouldShowEnum(enumValue);
                  }
               }

               if (selectable) {
                  break;
               }

               index = shiftPressed ? index - 1 : index + 1;
               if (index >= enumList.size()) {
                  index = 0;
               } else if (index < 0) {
                  index = enumList.size() - 1;
               }
            }

            if (index == startingIndex) {
               enumValue = enumList.get(startingIndex);
               LOGGER.warn(
                  "Enum ["
                     + enumValue.getClass()
                     + "] doesn't contain any values that should be selectable via the UI, sticking to the currently selected value ["
                     + enumValue
                     + "]."
               );
            }

            enumConfigEntry.uiSetWithoutSaving(enumValue);
            button.active = !enumConfigEntry.apiIsOverriding();
            button.setMessage(getEnumTranslatableFunc.apply(enumConfigEntry.get()));
         },
         getEnumTranslatableFunc
      );
   }

   private boolean tryCreateInputField(AbstractConfigBase<?> configBase) {
      ConfigGuiInfo configGuiInfo = (ConfigGuiInfo)configBase.guiValue;
      if (!(configBase instanceof ConfigEntry configEntry)) {
         return false;
      } else {
         ConfigEntry<Boolean> onlyEnabledWhen = ((ConfigEntry)configBase).getOnlyEnabledWhen();
         boolean disabledByOtherOption = onlyEnabledWhen != null && !onlyEnabledWhen.get();
         OnPress btnAction = button -> {
            if (!configEntry.getDefaultValue().equals(configEntry.getTrueValue())) {
               configEntry.uiSetWithoutSaving(configEntry.getDefaultValue());
            }

            this.reload = true;
            DhScreenUtil.setScreen(this);
         };
         int resetButtonPosX = this.width - 60 - 10;
         int resetButtonPosZ = 0;
         Button resetButton = GuiHelper.MakeBtn(
            GuiHelper.Translatable("distanthorizons.general.reset").withStyle(ChatFormatting.RED), resetButtonPosX, resetButtonPosZ, 60, 20, btnAction
         );
         if (configEntry.mcVersionOverridePresent()) {
            resetButton.active = false;
            resetButton.setMessage(GuiHelper.Translatable("distanthorizons.general.unsupportedMcVersion").withStyle(ChatFormatting.DARK_GRAY));
         } else if (configEntry.apiIsOverriding()) {
            resetButton.active = false;
            resetButton.setMessage(GuiHelper.Translatable("distanthorizons.general.apiOverride").withStyle(ChatFormatting.DARK_GRAY));
         } else {
            resetButton.active = !disabledByOtherOption;
         }

         Component textComponent = this.GetTranslatableTextComponentForConfig(configEntry);
         int optionFieldPosX = this.width - 10 - 60 - 5 - 150;
         int optionFieldPosZ = 0;
         if (configGuiInfo.buttonOptionMap != null) {
            Entry<OnPress, Function<Object, Component>> widget = configGuiInfo.buttonOptionMap;
            if (configEntry.getType().isEnum()) {
               widget.setValue(value -> GuiHelper.Translatable("distanthorizons.config.enum." + configEntry.getType().getSimpleName() + "." + value.toString()));
            }

            Button button = GuiHelper.MakeBtn(widget.getValue().apply(configEntry.get()), optionFieldPosX, optionFieldPosZ, 150, 20, widget.getKey());
            if (configEntry.mcVersionOverridePresent() || configEntry.apiIsOverriding() || disabledByOtherOption) {
               button.active = false;
            }

            this.configListWidget.addButton(this, configEntry, button, resetButton, null, textComponent);
            return true;
         } else {
            EditBox widget = new EditBox(this.font, optionFieldPosX, optionFieldPosZ, 146, 20, GuiHelper.Translatable(""));
            widget.setMaxLength(3000000);
            widget.insertText(String.valueOf(configEntry.get()));
            Predicate<String> processor = configGuiInfo.tooltipFunction.apply(widget, this.doneButton);
            widget.setResponder(processor::test);
            this.configListWidget.addButton(this, configEntry, widget, resetButton, null, textComponent);
            return true;
         }
      }
   }

   private boolean tryCreateCategoryButton(AbstractConfigBase<?> configType) {
      if (configType instanceof ConfigCategory configCategory) {
         Component textComponent = this.GetTranslatableTextComponentForConfig(configCategory);
         int categoryPosX = this.width - 200 - 10;
         int categoryPosZ = this.height - 20;
         Button widget = GuiHelper.MakeBtn(textComponent, categoryPosX, categoryPosZ, 200, 20, button -> {
            ConfigHandler.INSTANCE.configFileHandler.saveToFile();
            DhScreenUtil.setScreen(ClassicConfigGUI.getScreen(this, configCategory.getDestination()));
         });
         this.configListWidget.addButton(this, configType, widget, null, null, null);
         return true;
      } else {
         return false;
      }
   }

   private boolean tryCreateButton(AbstractConfigBase<?> configType) {
      if (configType instanceof ConfigUIButton configUiButton) {
         Component textComponent = this.GetTranslatableTextComponentForConfig(configUiButton);
         int buttonPosX = this.width - 200 - 10;
         Button widget = GuiHelper.MakeBtn(textComponent, buttonPosX, this.height - 28, 200, 20, button -> ((ConfigUIButton)configType).runAction());
         this.configListWidget.addButton(this, configType, widget, null, null, null);
         return true;
      } else {
         return false;
      }
   }

   private boolean tryCreateComment(AbstractConfigBase<?> configType) {
      if (configType instanceof ConfigUIComment configUiComment) {
         Component textComponent = this.GetTranslatableTextComponentForConfig(configUiComment);
         if (configUiComment.parentConfigPath != null) {
            textComponent = GuiHelper.Translatable("distanthorizons.config." + configUiComment.parentConfigPath);
         }

         this.configListWidget.addButton(this, configType, null, null, null, textComponent);
         return true;
      } else {
         return false;
      }
   }

   private boolean tryCreateSpacer(AbstractConfigBase<?> configType) {
      if (configType instanceof ConfigUISpacer) {
         Button spacerButton = GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.general.spacer"), 10, 10, 1, 1, button -> {});
         spacerButton.visible = false;
         this.configListWidget.addButton(this, configType, spacerButton, null, null, null);
         return true;
      } else {
         return false;
      }
   }

   private boolean tryCreateLinkedEntry(AbstractConfigBase<?> configType) {
      if (configType instanceof ConfigUiLinkedEntry) {
         this.addMenuItem(((ConfigUiLinkedEntry)configType).get());
         return true;
      } else {
         return false;
      }
   }

   private Component GetTranslatableTextComponentForConfig(AbstractConfigBase<?> configType) {
      return GuiHelper.Translatable("distanthorizons.config." + configType.getNameAndCategory());
   }

   public void extractRenderState(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
      super.extractRenderState(matrices, mouseX, mouseY, delta);
      this.configListWidget.extractRenderState(matrices, mouseX, mouseY, delta);
      this.DhDrawCenteredString(matrices, this.font, this.title, this.width / 2, 15, -1);
      this.DhDrawString(matrices, this.font, GuiHelper.TextOrLiteral("3.4.1"), 2, this.height - 10, -5592406);
      if (SelfUpdater.deleteOldJarOnJvmShutdown) {
         this.DhDrawString(matrices, this.font, GuiHelper.Translatable("distanthorizons.updater.waitingForClose"), 4, this.height - 42, -1);
      }

      this.renderTooltip(matrices, mouseX, mouseY, delta);
   }

   private void renderTooltip(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
      AbstractWidget hoveredWidget = this.configListWidget.getHoveredButton(mouseX, mouseY);
      if (hoveredWidget != null) {
         ClassicConfigGUI.DhButtonEntry button = ClassicConfigGUI.DhButtonEntry.BUTTON_BY_WIDGET.get(hoveredWidget);
         AbstractConfigBase<?> configBase = ConfigUiLinkedEntry.class.isAssignableFrom(button.dhConfigType.getClass())
            ? ((ConfigUiLinkedEntry)button.dhConfigType).get()
            : button.dhConfigType;
         boolean apiOverrideActive = false;
         boolean unsupportedMcVersion = false;
         String apiUser = null;
         if (configBase instanceof ConfigEntry) {
            apiOverrideActive = ((ConfigEntry)configBase).apiIsOverriding();
            unsupportedMcVersion = ((ConfigEntry)configBase).mcVersionOverridePresent();
            apiUser = ((ConfigEntry)configBase).getApiUser();
         }

         if (apiUser == null || apiUser.isEmpty()) {
            apiUser = "UNKNOWN";
         }

         String key = "distanthorizons.config." + (configBase.category.isEmpty() ? "" : configBase.category + ".") + configBase.getName() + ".@tooltip";
         if (unsupportedMcVersion) {
            key = "distanthorizons.general.unsupportedMcVersion.@tooltip";
         } else if (apiOverrideActive) {
            key = "distanthorizons.general.disabledByApi.@tooltip";
         }

         ConfigGuiInfo configGuiInfo = (ConfigGuiInfo)configBase.guiValue;
         if (configGuiInfo.errorMessage != null) {
            this.DhRenderTooltip(matrices, this.font, configGuiInfo.errorMessage, mouseX, mouseY);
         } else if (LANG_WRAPPER.langExists(key)) {
            List<Component> list = new ArrayList<>();
            String lang = LANG_WRAPPER.getLang(key).replace("\\n", "\n");

            for (String langLine : lang.split("\n")) {
               list.add(GuiHelper.TextOrTranslatable(langLine));
            }

            if (apiOverrideActive) {
               list.add(GuiHelper.TextOrLiteral("§6" + apiUser + "§r"));
            }

            this.DhRenderComponentTooltip(matrices, this.font, list, mouseX, mouseY);
         }
      }
   }

   public void onClose() {
      ConfigHandler.INSTANCE.configFileHandler.saveToFile();
      DhScreenUtil.setScreen(this.parent);
      ClassicConfigGUI.CONFIG_CORE_INTERFACE.onScreenChangeListenerList.forEach(listener -> listener.run());
   }
}
