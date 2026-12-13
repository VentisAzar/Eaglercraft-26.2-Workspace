package com.noxcrew.noxesium.core.fabric.config;

import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.mixin.feature.config.AbstractSliderButtonExt;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.OptionInstance.OptionInstanceSliderButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class NoxesiumSettingsScreen extends Screen {
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final TabManager tabManager = new TabManager(x$0 -> this.addRenderableWidget(x$0), x$0 -> this.removeWidget(x$0));
   private final Screen lastScreen;
   @Nullable
   private TabNavigationBar tabNavigationBar;

   public NoxesiumSettingsScreen(Screen lastScreen) {
      super(Component.translatable("noxesium.options.screen.noxesium"));
      this.lastScreen = lastScreen;
   }

   protected void init() {
      this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width)
         .addTab(new NoxesiumSettingsScreen.GuiTab())
         .addTab(new NoxesiumSettingsScreen.DeveloperTab())
         .build();
      this.addRenderableWidget(this.tabNavigationBar);
      LinearLayout linearlayout = (LinearLayout)this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      linearlayout.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).build());
      this.layout.visitWidgets(widget -> {
         widget.setTabOrderGroup(1);
         this.addRenderableWidget(widget);
      });
      this.tabNavigationBar.selectTab(0, false);
      this.repositionElements();
   }

   public void repositionElements() {
      if (this.tabNavigationBar != null) {
         this.tabNavigationBar.arrangeElements(this.width);
         int bottom = this.tabNavigationBar.getRectangle().bottom();
         ScreenRectangle screenrectangle = new ScreenRectangle(0, bottom, this.width, this.height - this.layout.getFooterHeight() - bottom);
         this.tabManager.setTabArea(screenrectangle);
         this.layout.setHeaderHeight(bottom);
         this.layout.arrangeElements();
      }
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
      graphics.blit(RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16);
      this.extractMenuBackground(graphics, 0, this.layout.getHeaderHeight(), this.width, this.height);
   }

   public void onClose() {
      this.minecraft.gui.setScreen(this.lastScreen);
   }

   public static AbstractWidget createWidget(OptionInstance<?> option) {
      return option.createButton(Minecraft.getInstance().options);
   }

   public static AbstractWidget createWidget(OptionInstance<?> option, Set<OptionInstanceSliderButton<?>> set) {
      OptionInstanceSliderButton<?> widget = (OptionInstanceSliderButton<?>)createWidget(option);
      set.add(widget);
      return widget;
   }

   class DeveloperTab extends GridLayoutTab {
      DeveloperTab() {
         super(Component.translatable("noxesium.options.header.developer_options"));
         RowHelper rowHelper = this.layout.columnSpacing(3).rowSpacing(3).createRowHelper(2);
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.GAME_TIME_OVERLAY));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.DUMP_INCOMING_PACKETS));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.DUMP_OUTGOING_PACKETS));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.DEBUG_SCOREBOARD_TEAMS));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.EXTENDED_PACKET_LOGGING));
         if (NoxesiumMod.getInstance().getConfig().hasOperatorPermissions()) {
            rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.QIB_SYSTEM_VISUAL_DEBUG));
            rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.SHOW_CULLING_HITBOXES));
         }
      }
   }

   class GuiTab extends GridLayoutTab {
      GuiTab() {
         super(Component.translatable("noxesium.options.header.gui_options"));
         RowHelper rowHelper = this.layout.columnSpacing(3).rowSpacing(3).createRowHelper(2);
         HashSet<OptionInstanceSliderButton<?>> positionWidgets = new HashSet<>();
         HashSet<OptionInstanceSliderButton<?>> zeroPositionWidgets = new HashSet<>();
         HashSet<OptionInstanceSliderButton<?>> widgets = new HashSet<>();
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.BOSS_BAR_POSITION, positionWidgets));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.SCOREBOARD_POSITION, positionWidgets));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(NoxesiumOptions.MAP_POSITION, zeroPositionWidgets));
         rowHelper.addChild(NoxesiumSettingsScreen.createWidget(VanillaOptions.MAP_UI_LOCATION));

         for (OptionInstance<Double> scalar : NoxesiumOptions.GUI_SCALES.values()) {
            rowHelper.addChild(NoxesiumSettingsScreen.createWidget(scalar, widgets));
         }

         rowHelper.addChild(
            Button.builder(
                  Component.translatable("noxesium.options.reset_scales"), button -> widgets.forEach(it -> ((AbstractSliderButtonExt)it).invokeSetValue(0.495))
               )
               .bounds(0, 0, 150, 20)
               .build()
         );
         rowHelper.addChild(Button.builder(Component.translatable("noxesium.options.reset_positions"), button -> {
            positionWidgets.forEach(it -> ((AbstractSliderButtonExt)it).invokeSetValue(0.5));
            zeroPositionWidgets.forEach(it -> ((AbstractSliderButtonExt)it).invokeSetValue(0.0));
         }).bounds(0, 0, 150, 20).build());
      }
   }
}
