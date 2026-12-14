package eu.midnightdust.lib.config;

import com.google.common.collect.Lists;
import java.awt.Color;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class MidnightConfigScreen extends Screen {
   public MidnightConfig instance;
   public final String translationPrefix;
   public final String modid;
   public final Screen parent;
   public MidnightConfigListWidget list;
   public TabManager tabManager = new TabManager(a -> {}, a -> {});
   public Map<String, Tab> tabs = new LinkedHashMap<>();
   public Tab prevTab;
   public TabNavigationBar tabNavigation;
   public Button done;
   public double scrollProgress = 0.0;

   public MidnightConfigScreen(Screen parent, String modid) {
      super(Component.translatable(modid + ".midnightconfig.title"));
      this.parent = parent;
      this.modid = modid;
      this.translationPrefix = modid + ".midnightconfig.";
      this.instance = MidnightConfig.configInstances.get(modid);
      this.instance.loadValuesFromJson();
      MidnightConfig.entries.values().forEach(info -> {
         if (Objects.equals(info.modid, modid)) {
            String tabId = info.entry != null ? info.entry.category() : info.comment.category();
            String name = this.translationPrefix + "category." + tabId;
            if (!Language.getInstance().has(name) && tabId.equals("default")) {
               name = this.translationPrefix + "title";
            }

            if (!this.tabs.containsKey(name)) {
               info.tab = new GridLayoutTab(Component.translatable(name));
               this.tabs.put(name, info.tab);
            } else {
               info.tab = this.tabs.get(name);
            }
         }
      });
      this.tabNavigation = MenuTabBar.builder(this.tabManager, this.width).addTabs(this.tabs.values().toArray(new Tab[0])).build();
      this.tabNavigation.selectTab(0, false);
      this.prevTab = this.tabManager.getCurrentTab();
   }

   public void tick() {
      super.tick();
      if (this.prevTab != null && this.prevTab != this.tabManager.getCurrentTab()) {
         this.prevTab = this.tabManager.getCurrentTab();
         this.updateList();
         this.list.setScrollAmount(0.0);
      }

      this.scrollProgress = this.list.scrollAmount();

      for (EntryInfo info : MidnightConfig.entries.values()) {
         if (Objects.equals(this.modid, info.modid)) {
            info.updateFieldValue();
         }
      }

      this.updateButtons();
      if (this.instance.reloadScreen) {
         this.updateList();
         this.instance.reloadScreen = false;
      }
   }

   public void updateButtons() {
      if (this.list != null) {
         for (ButtonEntry entry : this.list.children()) {
            if (entry.buttons != null && entry.buttons.size() > 1 && entry.info.field != null) {
               Optional.ofNullable(entry.buttons.get(0)).ifPresent(widget -> {
                  if (widget.isFocused() || widget.isHovered()) {
                     widget.setTooltip(entry.info.getTooltip(true));
                  }
               });
               if (entry.buttons.get(1) instanceof Button button) {
                  button.active = !Objects.equals(String.valueOf(entry.info.value), String.valueOf(entry.info.defaultValue)) && entry.info.conditionsMet;
               }
            }
         }
      }
   }

   public boolean keyPressed(KeyEvent input) {
      return this.tabNavigation.keyPressed(input) || super.keyPressed(input);
   }

   public void onClose() {
      this.instance.loadValuesFromJson();
      MidnightConfig.entries.values().forEach(info -> {
         info.error = null;
         info.value = null;
         info.tempValue = null;
         info.actionButton = null;
         info.listIndex = 0;
         info.tab = null;
         info.inLimits = true;
      });
      this.minecraft.gui.setScreen(this.parent);
   }

   public void init() {
      super.init();
      this.tabNavigation.arrangeElements(this.width);
      if (this.tabs.size() > 1) {
         this.addRenderableWidget(this.tabNavigation);
      }

      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 - 154, this.height - 26, 150, 20).build()
      );
      this.done = (Button)this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
         for (EntryInfo info : MidnightConfig.entries.values()) {
            if (info.modid.equals(this.modid)) {
               info.updateFieldValue();
            }
         }

         MidnightConfig.write(this.modid);
         this.onClose();
      }).bounds(this.width / 2 + 4, this.height - 26, 150, 20).build());
      this.list = new MidnightConfigListWidget(this.minecraft, this.width, this.height - 57, 24, 25);
      this.addWidget(this.list);
      this.updateList();
      if (this.tabs.size() > 1) {
         this.list.renderHeaderSeparator = false;
      }
   }

   public void updateList() {
      this.list.clear();
      this.instance
         .onTabInit(
            this.prevTab.getTabTitle().getContents() instanceof TranslatableContents translatable
               ? translatable.getKey().substring(translatable.getKey().lastIndexOf(46) + 1)
               : this.prevTab.getTabTitle().toString(),
            this.list,
            this
         );
      Iterator var12 = MidnightConfig.entries.values().iterator();

      while (true) {
         boolean visibleButLocked;
         EntryInfo resolvedInfo = null;
         do {
            if (!var12.hasNext()) {
               return;
            }

            EntryInfo candidate = (EntryInfo)var12.next();
            candidate.updateConditions();
            if (candidate.conditionsMet) {
               resolvedInfo = candidate;
               break;
            }

            visibleButLocked = false;

            for (MidnightConfig.Condition condition : candidate.conditions) {
               visibleButLocked |= condition.visibleButLocked();
            }
            if (visibleButLocked) {
               resolvedInfo = candidate;
               break;
            }
         } while (true);

         final EntryInfo info = resolvedInfo;

         if (info.modid.equals(this.modid) && (info.tab == null || info.tab == this.tabManager.getCurrentTab())) {
            SpriteIconButton resetButton = SpriteIconButton.builder(Component.translatable("controls.reset"), button -> {
               info.value = info.defaultValue;
               info.listIndex = 0;
               info.tempValue = info.toTemporaryValue();
               this.updateList();
            }, true).sprite(Identifier.fromNamespaceAndPath("midnightlib", "icon/reset"), 12, 12).size(20, 20).build();
            resetButton.setPosition(this.width - 205 + 150 + 25, 0);
            if (info.function != null) {
               MidnightConfig.Entry e = info.entry;
               AbstractWidget widget;
               if (info.function instanceof Entry<?, ?> rawValues) {
                  @SuppressWarnings("unchecked")
                  Entry<OnPress, Function<Object, Component>> values = (Entry<OnPress, Function<Object, Component>>)rawValues;
                  if (info.dataType.isEnum()) {
                     values.setValue(value -> this.instance.getEnumTranslatableText(value, info));
                  }

                  widget = Button.builder(values.getValue().apply(info.value), values.getKey())
                     .bounds(this.width - 185, 0, 150, 20)
                     .tooltip(info.getTooltip(true))
                     .build();
               } else if (e.isSlider()) {
                  widget = new MidnightSliderWidget(
                     this.width - 185,
                     0,
                     150,
                     20,
                     Component.nullToEmpty(info.tempValue),
                     (Double.parseDouble(info.tempValue) - e.min()) / (e.max() - e.min()),
                     info
                  );
               } else {
                  widget = new EditBox(this.font, this.width - 185, 0, 150, 20, Component.empty());
               }

               if (widget instanceof EditBox textField) {
                  textField.setMaxLength(e.width());
                  textField.setValue(info.tempValue);
                  Predicate<String> processor = (Predicate<String>)((BiFunction)info.function).apply(textField, this.done);
                  textField.setResponder(s -> {
                     if (!processor.test(s)) {
                        textField.setValue(info.tempValue);
                     }
                  });
               }

               widget.setTooltip(info.getTooltip(true));
               Button cycleButton = null;
               if (info.field.getType() == List.class) {
                  cycleButton = Button.builder(Component.literal(String.valueOf(info.listIndex)).withStyle(ChatFormatting.GOLD), button -> {
                        List<?> values = (List<?>)info.value;
                        values.remove("");
                        info.listIndex = info.listIndex != values.size() ? info.listIndex + 1 : 0;
                        info.tempValue = info.listIndex != values.size() ? info.toTemporaryValue() : "";
                        this.updateList();
                     })
                     .bounds(this.width - 185, 0, 20, 20)
                     .tooltip(Tooltip.create(Component.translatable("midnightconfig.action.list_index", new Object[]{info.listIndex})))
                     .build();
               }

               if (e.isColor()) {
                  Button colorButton = Button.builder(
                        Component.literal("⬛"),
                        button -> Minecraft.getInstance().setScreenAndShow(new MidnightColorChooser(this, Color.decode(info.tempValue), newColor -> {
                           info.setValue("#" + Integer.toHexString(newColor.getRGB()).substring(2));
                           this.updateList();
                        }))
                     )
                     .bounds(this.width - 185, 0, 20, 20)
                     .tooltip(Tooltip.create(Component.translatable("midnightconfig.action.color_chooser")))
                     .build();

                  try {
                     colorButton.setMessage(Component.literal("⬛").setStyle(Style.EMPTY.withColor(Color.decode(info.tempValue).getRGB())));
                  } catch (Exception var10) {
                  }

                  info.actionButton = colorButton;
               } else if (e.selectionMode() > -1) {
                  Button explorerButton = SpriteIconButton.builder(Component.empty(), button -> this.openFilePicker(info), true)
                     .sprite(Identifier.fromNamespaceAndPath("midnightlib", "icon/explorer"), 12, 12)
                     .size(20, 20)
                     .build();
                  explorerButton.setTooltip(Tooltip.create(Component.translatable("midnightconfig.action.file_chooser")));
                  explorerButton.setPosition(this.width - 185, 0);
                  info.actionButton = explorerButton;
               }

               List<AbstractWidget> widgets = Lists.newArrayList(new AbstractWidget[]{widget, resetButton});
               if (info.actionButton != null) {
                  widget.setWidth(widget.getWidth() - 22);
                  widget.setX(widget.getX() + 22);
                  widgets.add(info.actionButton);
               }

               if (cycleButton != null) {
                  if (info.actionButton != null) {
                     info.actionButton.setX(info.actionButton.getX() + 22);
                  }

                  widget.setWidth(widget.getWidth() - 22);
                  widget.setX(widget.getX() + 22);
                  widgets.add(cycleButton);
               }

               if (!info.conditionsMet) {
                  widgets.forEach(w -> w.active = false);
               }

               this.list.addButton(widgets, Component.translatable(info.translationKey), info);
            } else {
               Object[] formatter = new Object[0];

               try {
                  Object value = info.field.get(null);
                  if (value instanceof Supplier<?> supplier) {
                     if (supplier.get() instanceof Object[] args) {
                        formatter = args;
                     } else if (supplier.get() != null) {
                        formatter = new Object[]{supplier.get()};
                     }
                  } else if (value instanceof Iterable<?> iterable) {
                     ArrayList<Object> list = new ArrayList<>();
                     iterable.forEach(list::add);
                     formatter = list.toArray();
                  } else if (value != null && value.getClass().isArray()) {
                     formatter = new Object[Array.getLength(value)];

                     for (int i = 0; i < Array.getLength(value); i++) {
                        formatter[i] = Array.get(value, i);
                     }
                  } else if (value != null) {
                     formatter = new Object[]{value};
                  }
               } catch (IllegalAccessException var11) {
               }

               this.list.addButton(List.of(), Component.translatable(info.translationKey, formatter), info);
            }
         }

         this.list.setScrollAmount(this.scrollProgress);
         this.updateButtons();
      }
   }

   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      super.extractRenderState(context, mouseX, mouseY, delta);
      this.list.extractRenderState(context, mouseX, mouseY, delta);
      if (this.tabs.size() < 2) {
         context.centeredText(this.font, this.title, this.width / 2, 10, -1);
      }
   }

   private void openFilePicker(EntryInfo info) {
      boolean multiSelect = info.field.getType() == List.class;
      CompletableFuture.runAsync(
         () -> {
            MemoryStack stack = MemoryStack.stackPush();

            label76: {
               try {
                  String title = Component.translatable(this.translationPrefix + info.fieldName + ".fileChooser").getString();
                  String result;
                  if (info.entry.selectionMode() == 1) {
                     result = TinyFileDialogs.tinyfd_selectFolderDialog(title, info.tempValue);
                  } else {
                     PointerBuffer pointers = stack.mallocPointer(info.entry.fileExtensions().length);

                     for (String filter : info.entry.fileExtensions()) {
                        pointers.put(stack.UTF8("*." + filter));
                     }

                     pointers.flip();
                     result = TinyFileDialogs.tinyfd_openFileDialog(
                        title,
                        info.tempValue,
                        pointers,
                        Component.translatable(this.translationPrefix + info.fieldName + ".fileFilter").getString(),
                        multiSelect
                     );
                  }

                  if (result != null) {
                     List<String> files = List.of(result.split("\\|"));
                     if (files.isEmpty()) {
                        break label76;
                     }

                     if (!multiSelect) {
                        info.setValue(files.get(0));
                     } else {
                        List<?> list = (List<?>)info.value;
                        list.clear();

                        for (int i = 0; i < files.size(); i++) {
                           info.writeList(i, files.get(i));
                        }

                        info.listIndex = 0;
                        info.tempValue = info.toTemporaryValue();
                     }

                     this.updateList();
                  }
               } catch (Throwable t$) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                     }
                  }

                  throw t$;
               }

               if (stack != null) {
                  stack.close();
               }

               return;
            }

            if (stack != null) {
               stack.close();
            }
         },
         Util.backgroundExecutor()
      );
   }
}
