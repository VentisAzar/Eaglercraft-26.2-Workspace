package eu.midnightdust.core.mixin;

import eu.midnightdust.core.config.MidnightLibConfig;
import eu.midnightdust.core.screen.MidnightConfigOverviewScreen;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {
   @Shadow
   @Final
   private HeaderAndFooterLayout layout;
   @Unique
   SpriteIconButton midnightlib$button = SpriteIconButton.builder(
         Component.translatable("midnightlib.overview.title"), buttonWidget -> this.minecraft.gui.setScreen(new MidnightConfigOverviewScreen(this)), true
      )
      .sprite(Identifier.fromNamespaceAndPath("midnightlib", "icon/midnightlib"), 16, 16)
      .size(20, 20)
      .build();

   private MixinOptionsScreen(Component title) {
      super(title);
   }

   @Inject(at = @At("HEAD"), method = "init")
   public void midnightlib$onInit(CallbackInfo ci) {
      if (MidnightLibConfig.shouldShowButton()) {
         this.midnightlib$setButtonPos();
         this.addRenderableWidget(this.midnightlib$button);
      }
   }

   @Inject(at = @At("TAIL"), method = "repositionElements")
   public void midnightlib$onResize(CallbackInfo ci) {
      if (MidnightLibConfig.shouldShowButton()) {
         this.midnightlib$setButtonPos();
      }
   }

   @Unique
   public void midnightlib$setButtonPos() {
      this.midnightlib$button.setPosition(this.layout.getWidth() / 2 + 158, this.layout.getY() + this.layout.getFooterHeight() - 4);
   }
}
