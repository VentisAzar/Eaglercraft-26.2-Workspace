package dev.isxander.controlify.ingame;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.api.ingameinput.LookInputModifier;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.config.settings.profile.GyroSettings;
import dev.isxander.controlify.config.settings.profile.InputSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.gyro.GyroButtonMode;
import dev.isxander.controlify.controller.gyro.GyroComponent;
import dev.isxander.controlify.controller.gyro.GyroState;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.driver.steamdeck.SteamDeckDriver;
import dev.isxander.controlify.gui.screen.RadialItems;
import dev.isxander.controlify.gui.screen.RadialMenuScreen;
import dev.isxander.controlify.mixins.feature.steamdeck.ScreenshotAccessor;
import dev.isxander.controlify.server.ServerPolicies;
import dev.isxander.controlify.utils.ControllerUtils;
import dev.isxander.controlify.utils.DebugOverlayHelper;
import dev.isxander.controlify.utils.HoldRepeatHelper;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.utils.animation.api.Animation;
import dev.isxander.controlify.utils.animation.api.EasingFunction;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2d;
import org.joml.Vector2f;

public class InGameInputHandler {
   private final ControllerEntity controller;
   private final Controlify controlify;
   private final Minecraft minecraft;
   private double lookInputX;
   private double lookInputY;
   private final GyroState gyroInput = new GyroState();
   private boolean gyroToggledOn;
   private boolean wasAiming;
   private Animation flickAnimation;
   private boolean shouldShowPlayerList;
   private final HoldRepeatHelper dropRepeatHelper;
   private boolean dropRepeating;
   private final HoldRepeatHelper hotbarNextRepeatHelper;
   private final HoldRepeatHelper hotbarPrevRepeatHelper;

   public InGameInputHandler(ControllerEntity controller) {
      this.controller = controller;
      this.minecraft = Minecraft.getInstance();
      this.controlify = Controlify.instance();
      this.dropRepeatHelper = new HoldRepeatHelper(20, 1);
      this.hotbarNextRepeatHelper = new HoldRepeatHelper(10, 4);
      this.hotbarPrevRepeatHelper = new HoldRepeatHelper(10, 4);
      this.gyroToggledOn = false;
   }

   public void inputTick() {
      boolean isController = ControllerPlayerMovement.shouldBeControllerInput();
      this.handlePlayerLookInput(isController);
      ControllerPlayerMovement.ensureCorrectInput(this.minecraft.player);
      if (isController) {
         this.handleKeybinds();
         this.preventFlyDrifting();
      }
   }

   protected void handleKeybinds() {
      if (MinecraftUtil.getScreen() == null) {
         if (ControlifyBindings.PAUSE.on(this.controller).justPressed()) {
            this.minecraft.pauseGame(false);
         }

         if (this.minecraft.player != null) {
            Inventory inventory = this.minecraft.player.getInventory();
            if (this.hotbarNextRepeatHelper.shouldAction(ControlifyBindings.NEXT_SLOT.on(this.controller))) {
               this.hotbarNextRepeatHelper.onNavigate();
               inventory.setSelectedSlot((inventory.getSelectedSlot() + 1) % Inventory.getSelectionSize());
            }

            if (this.hotbarPrevRepeatHelper.shouldAction(ControlifyBindings.PREV_SLOT.on(this.controller))) {
               this.hotbarPrevRepeatHelper.onNavigate();
               inventory.setSelectedSlot((inventory.getSelectedSlot() - 1 + Inventory.getSelectionSize()) % Inventory.getSelectionSize());
            }

            List<InputBindingSupplier> hotbarSlots = List.of(
               ControlifyBindings.HOTBAR_SLOT_1,
               ControlifyBindings.HOTBAR_SLOT_2,
               ControlifyBindings.HOTBAR_SLOT_3,
               ControlifyBindings.HOTBAR_SLOT_4,
               ControlifyBindings.HOTBAR_SLOT_5,
               ControlifyBindings.HOTBAR_SLOT_6,
               ControlifyBindings.HOTBAR_SLOT_7,
               ControlifyBindings.HOTBAR_SLOT_8,
               ControlifyBindings.HOTBAR_SLOT_9
            );

            for (int i = 0; i < hotbarSlots.size(); i++) {
               if (hotbarSlots.get(i).on(this.controller).justPressed()) {
                  inventory.setSelectedSlot(i);
               }
            }

            if (!this.minecraft.player.isSpectator()) {
               if (ControlifyBindings.DROP_STACK.on(this.controller).justPressed()) {
                  dropItem(this.minecraft.player, true);
               } else {
                  if (ControlifyBindings.DROP_INGAME.on(this.controller).justPressed()) {
                     this.dropRepeating = true;
                  } else if (ControlifyBindings.DROP_INGAME.on(this.controller).justReleased()) {
                     this.dropRepeating = false;
                  }

                  if (this.dropRepeating
                     && this.dropRepeatHelper.shouldAction(ControlifyBindings.DROP_INGAME.on(this.controller))
                     && dropItem(this.minecraft.player, false)) {
                     this.dropRepeatHelper.onNavigate();
                  }
               }

               if (ControlifyBindings.SWAP_HANDS.on(this.controller).justPressed()) {
                  this.minecraft.player.connection.send(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
               }
            }

            if (ControlifyBindings.INVENTORY.on(this.controller).justPressed()) {
               if (this.minecraft.gameMode.isServerControlledInventory()) {
                  this.minecraft.player.sendOpenInventory();
               } else {
                  this.minecraft.getTutorial().onOpenInventory();
                  MinecraftUtil.setScreen(new InventoryScreen(this.minecraft.player));
               }
            }

            if (ControlifyBindings.CHANGE_PERSPECTIVE.on(this.controller).justPressed()) {
               CameraType cameraType = this.minecraft.options.getCameraType();
               this.minecraft.options.setCameraType(this.minecraft.options.getCameraType().cycle());
               if (cameraType.isFirstPerson() != this.minecraft.options.getCameraType().isFirstPerson()) {
                  this.minecraft
                     .gameRenderer
                     .checkEntityPostEffect(this.minecraft.options.getCameraType().isFirstPerson() ? this.minecraft.getCameraEntity() : null);
               }
            }
         }

         if (ControlifyBindings.TOGGLE_HUD_VISIBILITY.on(this.controller).justPressed()) {
            this.minecraft.gui.hud.toggle();
         }

         if (ControlifyBindings.SHOW_PLAYER_LIST.on(this.controller).justPressed()) {
            this.shouldShowPlayerList = !this.shouldShowPlayerList;
         }

         if (ControlifyBindings.TOGGLE_DEBUG_MENU.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleOverlay();
         }

         if (ControlifyBindings.TOGGLE_DEBUG_MENU_FPS.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleFpsOverlay();
         }

         if (ControlifyBindings.TOGGLE_DEBUG_MENU_NET.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleNetworkOverlay();
         }

         if (ControlifyBindings.TOGGLE_DEBUG_MENU_PROF.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleProfilerOverlay();
         }

         if (ControlifyBindings.DEBUG_RELOAD_CHUNKS.on(this.controller).justPressed()) {
            DebugOverlayHelper.reloadChunks();
         }

         if (ControlifyBindings.DEBUG_TOGGLE_CHUNK_BORDERS.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleChunkBorders();
         }

         if (ControlifyBindings.DEBUG_TOGGLE_ADVANCED_TOOLTIPS.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleAdvancedTooltips();
         }

         if (ControlifyBindings.DEBUG_TOGGLE_ENTITY_HITBOXES.on(this.controller).justPressed()) {
            DebugOverlayHelper.toggleEntityHitboxes();
         }

         if (ControlifyBindings.DEBUG_RELOAD_RESOURCE_PACKS.on(this.controller).justPressed()) {
            DebugOverlayHelper.reloadResourcePacks();
         }

         if (ControlifyBindings.DEBUG_CLEAR_CHAT.on(this.controller).justPressed()) {
            DebugOverlayHelper.clearChat();
         }

         if (ControlifyBindings.DEBUG_START_STOP_PROFILING.on(this.controller).justPressed()) {
            DebugOverlayHelper.startStopProfiling();
         }

         if (ControlifyBindings.DEBUG_RADIAL.on(this.controller).justPressed()) {
            MinecraftUtil.setScreen(
               new RadialMenuScreen(
                  this.controller, ControlifyBindings.DEBUG_RADIAL.on(this.controller), RadialItems.createDebug(this.controller), Component.empty(), null
               )
            );
         }

         if (ControlifyBindings.TAKE_SCREENSHOT.on(this.controller).justPressed()) {
            File screenshotFile = ScreenshotAccessor.controlify$invokeGetFile(new File(this.minecraft.gameDirectory, "screenshots"));
            Screenshot.grab(this.minecraft.gameDirectory, this.minecraft.gameRenderer.mainRenderTarget(), component -> this.minecraft.execute(() -> {
               this.minecraft.gui.hud.getChat().addClientSystemMessage(component);
               SteamDeckDriver.getDeck().ifPresent(deck -> deck.doSteamScreenshot(screenshotFile.getAbsoluteFile().toPath(), ""));
            }));
         }

         if (ControlifyBindings.PICK_BLOCK.on(this.controller).justPressed()) {
            ((PickBlockAccessor)this.minecraft).controlify$pickBlock();
         }

         if (ControlifyBindings.PICK_BLOCK_NBT.on(this.controller).justPressed()) {
            ((PickBlockAccessor)this.minecraft).controlify$pickBlockWithNbt();
         }

         if (ControlifyBindings.RADIAL_MENU.on(this.controller).justPressed()) {
            ArrayList<RadialItems.RadialPage> bonusPages = new ArrayList<>();
            if (this.canSwitchGameMode()) {
               bonusPages.add(RadialItems.createGameModes());
            }

            MinecraftUtil.setScreen(
               new RadialMenuScreen(
                  this.controller,
                  ControlifyBindings.RADIAL_MENU.on(this.controller),
                  RadialItems.createBindingPages(this.controller),
                  bonusPages,
                  Component.translatable("controlify.radial_menu.configure_hint"),
                  null
               )
            );
         }

         if (ControlifyBindings.GAME_MODE_SWITCHER.on(this.controller).justPressed() && this.canSwitchGameMode()) {
            MinecraftUtil.setScreen(
               new RadialMenuScreen(
                  this.controller, ControlifyBindings.GAME_MODE_SWITCHER.on(this.controller), RadialItems.createGameModes().items(), Component.empty(), null
               )
            );
         }

         if (ControlifyBindings.HOTBAR_SLOT_SELECT.on(this.controller).justPressed()) {
            MinecraftUtil.setScreen(
               new RadialMenuScreen(
                  this.controller, ControlifyBindings.HOTBAR_SLOT_SELECT.on(this.controller), RadialItems.createHotbarItemSelect(), Component.empty(), null
               )
            );
         }

         if (this.minecraft.player != null && this.minecraft.player.hasInfiniteMaterials()) {
            if (ControlifyBindings.HOTBAR_LOAD_RADIAL.on(this.controller).justPressed()) {
               MinecraftUtil.setScreen(
                  new RadialMenuScreen(
                     this.controller,
                     ControlifyBindings.HOTBAR_LOAD_RADIAL.on(this.controller),
                     RadialItems.createHotbarLoad().items(),
                     Component.translatable("controlify.radial.hotbar_load_hint"),
                     null
                  )
               );
            }

            if (ControlifyBindings.HOTBAR_SAVE_RADIAL.on(this.controller).justPressed()) {
               MinecraftUtil.setScreen(
                  new RadialMenuScreen(
                     this.controller,
                     ControlifyBindings.HOTBAR_SAVE_RADIAL.on(this.controller),
                     RadialItems.createHotbarSave().items(),
                     Component.translatable("controlify.radial.hotbar_save_hint"),
                     null
                  )
               );
            }
         }
      }
   }

   private boolean canSwitchGameMode() {
      return this.minecraft.canSwitchGameMode() && this.minecraft.player != null && GameModeCommand.PERMISSION_CHECK.check(this.minecraft.player.permissions());
   }

   protected void handlePlayerLookInput(boolean isController) {
      LocalPlayer player = this.minecraft.player;
      if (isController && this.canProcessLookInput()) {
         boolean aiming = this.isAiming(player);
         Vector2d lookImpulse = new Vector2d();
         this.controller.gyro().ifPresent(gyro -> this.handleGyroLook(gyro, lookImpulse, aiming));
         if (this.controller.gyro().map(gyro -> gyro.settings().lookSensitivity > 0.0F && gyro.settings().flickStick).orElse(false)) {
            this.handleFlickStick(player);
         } else {
            this.controller.input().ifPresent(input -> this.handleRegularLook(input, lookImpulse, aiming, player));
         }

         LookInputModifier modifier = new LookInputModifier(new Vector2f((float)lookImpulse.x, (float)lookImpulse.y), this.controller);
         ControlifyEvents.LOOK_INPUT_MODIFIER.invoke(modifier);
         lookImpulse.set(modifier.lookInput());
         this.lookInputX = lookImpulse.x;
         this.lookInputY = lookImpulse.y;
         this.wasAiming = aiming;
      } else {
         this.lookInputX = 0.0;
         this.lookInputY = 0.0;
      }
   }

   protected void handleRegularLook(InputComponent input, Vector2d impulse, boolean aiming, LocalPlayer player) {
      InputSettings settings = input.settings();
      Vector2d regularImpulse = new Vector2d(
         ControlifyBindings.LOOK_RIGHT.on(this.controller).analogueNow() - ControlifyBindings.LOOK_LEFT.on(this.controller).analogueNow(),
         ControlifyBindings.LOOK_DOWN.on(this.controller).analogueNow() - ControlifyBindings.LOOK_UP.on(this.controller).analogueNow()
      );
      if (settings.sensitivity.hLookInvert) {
         regularImpulse.x *= -1.0;
      }

      if (settings.sensitivity.vLookInvert) {
         regularImpulse.y *= -1.0;
      }

      if (!settings.sensitivity.isLCE) {
         regularImpulse = ControllerUtils.applyEasingToLength(regularImpulse, settings.sensitivity.lookInputCurve::apply);
      } else {
         regularImpulse.x = regularImpulse.x * Math.abs(regularImpulse.x) * 0.75;
         regularImpulse.y = regularImpulse.y * Math.abs(regularImpulse.y) * 0.75;
      }

      if (settings.sensitivity.reduceAimingSensitivity && player.isUsingItem()) {
         float var10000;
         if (settings.sensitivity.isLCE) {
            switch (player.getUseItem().getUseAnimation()) {
               case BOW:
               case CROSSBOW:
               case SPEAR:
               case SPYGLASS:
                  var10000 = 0.15F;
                  break;
               default:
                  var10000 = 1.0F;
            }
         } else {
            switch (player.getUseItem().getUseAnimation()) {
               case BOW:
               case CROSSBOW:
               case SPEAR:
                  var10000 = 0.6F;
                  break;
               case SPYGLASS:
                  var10000 = 0.2F;
                  break;
               default:
                  var10000 = 1.0F;
            }
         }

         float aimMultiplier = var10000;
         regularImpulse.mul(aimMultiplier);
      }

      regularImpulse.x = regularImpulse.x * (settings.sensitivity.hLookSensitivity * 10.0F);
      regularImpulse.y = regularImpulse.y * (settings.sensitivity.vLookSensitivity * 10.0F);
      impulse.add(regularImpulse);
   }

   protected void handleGyroLook(GyroComponent gyro, Vector2d impulse, boolean aiming) {
      GyroSettings settings = gyro.settings();
      InputBinding gyroButton = ControlifyBindings.GYRO_BUTTON.on(this.controller);
      if (settings.buttonMode.equals(GyroButtonMode.ON) && !gyroButton.digitalNow() && !aiming) {
         this.gyroInput.set(0.0F);
      } else if (settings.buttonMode.equals(GyroButtonMode.INVERT) && gyroButton.digitalNow() && !aiming) {
         this.gyroInput.set(0.0F);
      } else if (settings.buttonMode.equals(GyroButtonMode.TOGGLE) && !this.gyroToggledOn && !aiming) {
         this.gyroInput.set(0.0F);
      } else if (settings.relativeMode) {
         this.gyroInput.add(new GyroState(gyro.getState()).mul(0.1F));
      } else {
         this.gyroInput.set(gyro.getState());
      }

      if (settings.buttonMode.equals(GyroButtonMode.TOGGLE) && gyroButton.justPressed()) {
         this.gyroToggledOn = !this.gyroToggledOn;
      }

      GyroState thisInput = new GyroState(this.gyroInput).mul(180.0F / (float)Math.PI).div(20.0F).mul(settings.lookSensitivity);
      impulse.y = impulse.y + -thisInput.pitch() * (settings.invertPitch ? -1 : 1);

      impulse.x = impulse.x + switch (settings.yawMode) {
         case YAW -> -thisInput.yaw();
         case ROLL -> -thisInput.roll();
         case BOTH -> -thisInput.yaw() - thisInput.roll();
      } * (settings.invertYaw ? -1 : 1);
   }

   protected void handleFlickStick(LocalPlayer player) {
      float y = ControlifyBindings.LOOK_DOWN.on(this.controller).analogueNow() - ControlifyBindings.LOOK_UP.on(this.controller).analogueNow();
      float x = ControlifyBindings.LOOK_RIGHT.on(this.controller).analogueNow() - ControlifyBindings.LOOK_LEFT.on(this.controller).analogueNow();
      float flickAngle = Mth.wrapDegrees((float)Mth.atan2(y, x) * (180.0F / (float)Math.PI) + 90.0F);
      if (ControlifyBindings.LOOK_DOWN.on(this.controller).justPressed()
         || ControlifyBindings.LOOK_UP.on(this.controller).justPressed()
         || ControlifyBindings.LOOK_LEFT.on(this.controller).justPressed()
         || ControlifyBindings.LOOK_RIGHT.on(this.controller).justPressed()) {
         if (this.flickAnimation != null && this.flickAnimation.isPlaying()) {
            this.flickAnimation.skipToEnd();
         }

         this.flickAnimation = Animation.of(8)
            .easing(EasingFunction.EASE_OUT_EXPO)
            .deltaConsumerD(angle -> player.turn(angle, 0.0), 0.0, flickAngle / 0.15)
            .play();
      }
   }

   public void processPlayerLook(float deltaTime) {
      if (this.minecraft.player != null) {
         double velX = this.lookInputX / 0.15 * deltaTime;
         double velY = this.lookInputY / 0.15 * deltaTime;
         this.minecraft.player.turn(velX, velY);
         this.minecraft.getTutorial().onMouse(velX, velY);
      }
   }

   public boolean shouldShowPlayerList() {
      return this.shouldShowPlayerList;
   }

   public void preventFlyDrifting() {
      if (this.controller.settings().generic.disableFlyDrifting && !ServerPolicies.DISABLE_FLY_DRIFTING.get()) {
         LocalPlayer player = this.minecraft.player;
         if (player != null && player.getAbilities().flying && !player.onGround()) {
            Vec3 motion = player.getDeltaMovement();
            double x = motion.x;
            double y = motion.y;
            double z = motion.z;
            boolean jumping = player.input.keyPresses.jump();
            boolean shiftKeyDown = player.input.keyPresses.shift();
            if (!jumping) {
               y = Math.min(y, 0.0);
            }

            if (!shiftKeyDown) {
               y = Math.max(y, 0.0);
            }

            Vec2 moveVec = getMoveVec(player.input);
            if (moveVec.x == 0.0F && moveVec.y == 0.0F) {
               x = 0.0;
               z = 0.0;
            }

            player.setDeltaMovement(x, y, z);
         }
      }
   }

   private boolean isAiming(Player player) {
      if (player.isUsingItem()) {
         switch (player.getUseItem().getUseAnimation()) {
            case BOW:
            case CROSSBOW:
            case SPEAR:
            case SPYGLASS:
               return true;
         }
      }

      return false;
   }

   private boolean canProcessLookInput() {
      boolean mouseNotGrabbed = !this.minecraft.mouseHandler.isMouseGrabbed() && !this.controlify.config().getSettings().globalSettings().outOfFocusInput;
      boolean outOfFocus = !this.minecraft.isWindowActive() && !this.controlify.config().getSettings().globalSettings().outOfFocusInput;
      boolean screenVisible = MinecraftUtil.getScreen() != null;
      boolean playerExists = this.minecraft.player != null;
      return !mouseNotGrabbed && !outOfFocus && !screenVisible && playerExists;
   }

   public static Vec2 getMoveVec(ClientInput input) {
      return input.getMoveVector();
   }

   private static boolean dropItem(LocalPlayer player, boolean all) {
      if (player.drop(all)) {
         player.swing(InteractionHand.MAIN_HAND);
         return true;
      } else {
         return false;
      }
   }
}
