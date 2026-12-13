package com.seibel.distanthorizons.common.wrappers.gui.updater;

import com.seibel.distanthorizons.api.enums.config.EDhApiUpdateBranch;
import com.seibel.distanthorizons.common.wrappers.gui.DhScreen;
import com.seibel.distanthorizons.common.wrappers.gui.DhScreenUtil;
import com.seibel.distanthorizons.common.wrappers.gui.GuiHelper;
import com.seibel.distanthorizons.common.wrappers.gui.TexturedButtonWidget;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.jar.ModJarInfo;
import com.seibel.distanthorizons.core.jar.installer.ModrinthGetter;
import com.seibel.distanthorizons.core.jar.updater.SelfUpdater;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.ModInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public class UpdateModScreen extends DhScreen {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private Screen parent;
   private String newVersionID;
   private String currentVer;
   private String nextVer;

   public UpdateModScreen(Screen parent, String newVersionID) throws IllegalArgumentException {
      super(GuiHelper.Translatable("distanthorizons.updater.title"));
      this.parent = parent;
      this.newVersionID = newVersionID;
      EDhApiUpdateBranch updateBranch = EDhApiUpdateBranch.convertAutoToStableOrNightly(Config.Client.Advanced.AutoUpdater.updateBranch.get());
      if (updateBranch == EDhApiUpdateBranch.STABLE) {
         this.currentVer = "3.4.1";
         this.nextVer = ModrinthGetter.releaseNames.get(this.newVersionID);
      } else {
         this.currentVer = ModJarInfo.Git_Commit.substring(0, 7);
         this.nextVer = this.newVersionID.substring(0, 7);
      }

      if (this.nextVer == null) {
         throw new IllegalArgumentException("No new version found with the ID [" + newVersionID + "].");
      }
   }

   protected void init() {
      super.init();

      try {
         this.addBtn(
            new TexturedButtonWidget(
               this.width / 2 - 95,
               this.height / 2 - 110,
               195,
               65,
               0,
               0,
               0,
               Identifier.fromNamespaceAndPath("distanthorizons", "logo.png"),
               195,
               65,
               buttonWidget -> LOGGER.info("Nice, you found an Easter egg :)"),
               GuiHelper.Translatable("distanthorizons.updater.title"),
               false
            )
         );
      } catch (Exception e) {
         LOGGER.error("Failed to setup update mod screen, error: [" + e.getMessage() + "].", e);
      }

      if (!ModInfo.IS_DEV_BUILD) {
         this.addBtn(
            new TexturedButtonWidget(
               this.width / 2 - 97,
               this.height / 2 + 8,
               20,
               20,
               0,
               0,
               0,
               Identifier.fromNamespaceAndPath("distanthorizons", "textures/gui/changelog.png"),
               20,
               20,
               buttonWidget -> DhScreenUtil.setScreen(new ChangelogScreen(this, this.newVersionID)),
               GuiHelper.Translatable("distanthorizons.updater.title")
            )
         );
      }

      this.addBtn(GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.updater.update"), this.width / 2 - 75, this.height / 2 + 8, 150, 20, btn -> {
         SelfUpdater.updateMod();
         this.onClose();
      }));
      this.addBtn(GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.updater.silent"), this.width / 2 - 75, this.height / 2 + 30, 150, 20, btn -> {
         Config.Client.Advanced.AutoUpdater.enableSilentUpdates.set(true);
         SelfUpdater.updateMod();
         this.onClose();
      }));
      this.addBtn(
         GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.updater.later"), this.width / 2 + 2, this.height / 2 + 70, 100, 20, btn -> this.onClose())
      );
      this.addBtn(GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.updater.never"), this.width / 2 - 102, this.height / 2 + 70, 100, 20, btn -> {
         Config.Client.Advanced.AutoUpdater.enableAutoUpdater.set(false);
         this.onClose();
      }));
   }

   public void extractRenderState(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
      super.extractRenderState(matrices, mouseX, mouseY, delta);
      this.DhDrawCenteredString(
         matrices, this.font, GuiHelper.Translatable("distanthorizons.updater.updateAvailable"), this.width / 2, this.height / 2 - 35, -1
      );
      this.DhDrawCenteredString(
         matrices,
         this.font,
         GuiHelper.Translatable("distanthorizons.updater.updateConfirmation", this.currentVer, this.nextVer),
         this.width / 2,
         this.height / 2 - 20,
         -11338414
      );
   }

   public void onClose() {
      DhScreenUtil.setScreen(this.parent);
   }
}
