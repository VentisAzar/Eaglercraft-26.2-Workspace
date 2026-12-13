package dev.isxander.controlify.ingame;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;

public class ControllerPlayerMovement extends ClientInput {
   private final ControllerEntity controller;
   private final LocalPlayer player;
   private boolean wasFlying;
   private boolean wasPassenger;

   public ControllerPlayerMovement(ControllerEntity controller, LocalPlayer player) {
      this.controller = controller;
      this.player = player;
   }

   public void tick() {
      if (MinecraftUtil.getScreen() == null && this.player != null) {
         float forwardImpulse = ControlifyBindings.WALK_FORWARD.on(this.controller).analogueNow()
            - ControlifyBindings.WALK_BACKWARD.on(this.controller).analogueNow();
         float leftImpulse = ControlifyBindings.WALK_LEFT.on(this.controller).analogueNow() - ControlifyBindings.WALK_RIGHT.on(this.controller).analogueNow();
         if (Controlify.instance().config().getSettings().globalSettings().shouldUseKeyboardMovement()) {
            float threshold = this.controller.input().orElseThrow().settings().buttonActivationThreshold;
            forwardImpulse = Math.abs(forwardImpulse) >= threshold ? Math.copySign(1.0F, forwardImpulse) : 0.0F;
            leftImpulse = Math.abs(leftImpulse) >= threshold ? Math.copySign(1.0F, leftImpulse) : 0.0F;
         }

         boolean shiftKeyDown = this.keyPresses.shift();
         boolean jumping = this.keyPresses.jump();
         boolean up = forwardImpulse > 0.0F;
         boolean down = forwardImpulse < 0.0F;
         boolean left = leftImpulse > 0.0F;
         boolean right = leftImpulse < 0.0F;
         this.setMoveVec(forwardImpulse, leftImpulse);
         InputBinding jump = ControlifyBindings.JUMP.on(this.controller);
         if (jump.justPressed()) {
            jumping = true;
         }

         if (!jump.digitalNow()) {
            jumping = false;
         }

         InputBinding sneak = ControlifyBindings.SNEAK.on(this.controller);
         if (!this.player.getAbilities().flying
            && (!this.player.isInWater() || this.player.onGround())
            && this.player.getVehicle() == null
            && this.controller.settings().generic.toggleSneak) {
            if (sneak.justPressed()) {
               shiftKeyDown = !shiftKeyDown;
            }
         } else {
            if (sneak.justPressed()) {
               shiftKeyDown = true;
            }

            if (!sneak.digitalNow()) {
               shiftKeyDown = false;
            }
         }

         if (!this.player.getAbilities().flying && this.wasFlying && this.player.onGround() || !this.player.isPassenger() && this.wasPassenger) {
            shiftKeyDown = false;
         }

         boolean sprinting = ControlifyBindings.SPRINT.on(this.controller).digitalNow();
         this.keyPresses = new Input(up, down, left, right, jumping, shiftKeyDown, sprinting);
         this.wasFlying = this.player.getAbilities().flying;
         this.wasPassenger = this.player.isPassenger();
      } else {
         this.setMoveVec(0.0F, 0.0F);
         this.keyPresses = Input.EMPTY;
      }
   }

   private void setMoveVec(float forward, float left) {
      this.moveVector = new Vec2(left, forward);
      float length = this.moveVector.length();
      if (length > 1.0F) {
         this.moveVector = this.moveVector.scale(1.0F / length);
      }
   }

   public static void updatePlayerInput(@Nullable LocalPlayer player) {
      if (player != null) {
         if (shouldBeControllerInput()) {
            player.input = new DualInput(
               new KeyboardInput(Minecraft.getInstance().options), new ControllerPlayerMovement(Controlify.instance().getCurrentController().get(), player)
            );
         } else if (!(player.input instanceof KeyboardInput)) {
            player.input = new KeyboardInput(Minecraft.getInstance().options);
         }
      }
   }

   public static void ensureCorrectInput(@Nullable LocalPlayer player) {
      if (player != null) {
         if (shouldBeControllerInput() && player.input.getClass() == KeyboardInput.class) {
            updatePlayerInput(player);
         }
      }
   }

   public static boolean shouldBeControllerInput() {
      return Controlify.instance().getCurrentController().isPresent() && Controlify.instance().currentInputMode().isController();
   }
}
