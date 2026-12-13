package dev.isxander.controlify.compatibility.sodium.mixins;

import dev.isxander.controlify.compatibility.sodium.screenop.SodiumGuiScreenProcessor;
import dev.isxander.controlify.compatibility.sodium.screenop.SodiumScreenOperations;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import java.util.List;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.Page;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.caffeinemc.mods.sodium.client.gui.widgets.FlatButtonWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.KeyBoundButtonWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.OptionListWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoSettingsScreen.class)
public abstract class VideoSettingsScreenMixin extends Screen implements ScreenProcessorProvider, SodiumScreenOperations {
   @Shadow
   private KeyBoundButtonWidget applyButton;
   @Shadow
   private KeyBoundButtonWidget closeButton;
   @Shadow
   private KeyBoundButtonWidget undoButton;
   @Shadow
   private OptionListWidget optionList;
   @Unique
   private Page controlify$currentPage = null;
   @Unique
   private final SodiumGuiScreenProcessor controlify$screenProcessor = new SodiumGuiScreenProcessor((VideoSettingsScreen)this, this);

   protected VideoSettingsScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("RETURN"))
   private void controlify$onInit(CallbackInfo ci) {
      if (this.optionList != null && !this.optionList.getControls().isEmpty()) {
         this.setInitialFocus((GuiEventListener)this.optionList.getControls().get(0));
      }

      this.controlify$screenProcessor.onRebuildGUI();
   }

   @Inject(method = "onSectionFocused", at = @At("HEAD"))
   private void controlify$trackCurrentPage(Page page, CallbackInfo ci) {
      this.controlify$currentPage = page;
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.controlify$screenProcessor;
   }

   @Override
   public void controlify$nextPage() {
      List<Page> pages = this.controlify$getAllPages();
      if (!pages.isEmpty()) {
         int currentIndex = this.controlify$currentPage != null ? pages.indexOf(this.controlify$currentPage) : -1;
         int nextIndex = (currentIndex + 1) % pages.size();
         this.jumpToPage(pages.get(nextIndex));
      }
   }

   @Override
   public void controlify$prevPage() {
      List<Page> pages = this.controlify$getAllPages();
      if (!pages.isEmpty()) {
         int currentIndex = this.controlify$currentPage != null ? pages.indexOf(this.controlify$currentPage) : 0;
         int nextIndex = (currentIndex - 1 + pages.size()) % pages.size();
         this.jumpToPage(pages.get(nextIndex));
      }
   }

   @Unique
   private List<Page> controlify$getAllPages() {
      return ConfigManager.CONFIG.getModOptions().stream().flatMap(mod -> mod.pages().stream()).toList();
   }

   @Shadow
   public abstract void jumpToPage(Page page);

   @Override
   public FlatButtonWidget controlify$getApplyButton() {
      return this.applyButton;
   }

   @Override
   public FlatButtonWidget controlify$getCloseButton() {
      return this.closeButton;
   }

   @Override
   public FlatButtonWidget controlify$getUndoButton() {
      return this.undoButton;
   }
}
