package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.DeadzoneGroup;
import dev.isxander.controlify.controller.input.GamepadInputs;
import dev.isxander.controlify.controller.input.HatState;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.controller.input.mapping.ControllerMapping;
import dev.isxander.controlify.controller.input.mapping.MapType;
import dev.isxander.controlify.controller.input.mapping.MappingEntry;
import dev.isxander.controlify.screenop.ScreenControllerEventListener;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.ColorUtils;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.utils.render.RenderUtils;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NonNull;

public class ControllerMappingMakerScreen extends Screen implements ScreenControllerEventListener, ScreenProcessorProvider, DontInterruptScreen {
   private final InputComponent inputComponent;
   private final ControllerMapping.Builder mappingBuilder = new ControllerMapping.Builder();
   private final ScreenProcessor<ControllerMappingMakerScreen> screenProcessor = new ControllerMappingMakerScreen.ScreenProcessorImpl(this);
   private int delayTillNextStage = 20;
   public static final List<ControllerMappingMakerScreen.MappingStage> GAMEPAD_STAGES = List.of(
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.SOUTH_BUTTON, MapType.BUTTON, button("face_down"), "face_down", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.WEST_BUTTON, MapType.BUTTON, button("face_left"), "face_left", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.EAST_BUTTON, MapType.BUTTON, button("face_right"), "face_right", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.NORTH_BUTTON, MapType.BUTTON, button("face_up"), "face_up", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.LEFT_SHOULDER_BUTTON, MapType.BUTTON, button("left_bumper"), "left_bumper", "triggerview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.RIGHT_SHOULDER_BUTTON, MapType.BUTTON, button("right_bumper"), "right_bumper", "triggerview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.BACK_BUTTON, MapType.BUTTON, button("left_special"), "left_special", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.START_BUTTON, MapType.BUTTON, button("right_special"), "right_special", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.LEFT_STICK_BUTTON, MapType.BUTTON, button("left_stick_down"), "left_stick_press", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.RIGHT_STICK_BUTTON, MapType.BUTTON, button("right_stick_down"), "right_stick_press", "faceview"
      ),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.DPAD_UP_BUTTON, MapType.BUTTON, button("dpad_up"), "dpad_up", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.DPAD_LEFT_BUTTON, MapType.BUTTON, button("dpad_left"), "dpad_left", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.DPAD_DOWN_BUTTON, MapType.BUTTON, button("dpad_down"), "dpad_down", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.DPAD_RIGHT_BUTTON, MapType.BUTTON, button("dpad_right"), "dpad_right", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.LEFT_STICK_AXIS_LEFT, MapType.AXIS, axis("left_stick", "left"), "left_stick_left", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.LEFT_STICK_AXIS_DOWN, MapType.AXIS, axis("left_stick", "down"), "left_stick_down", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.LEFT_STICK_AXIS_RIGHT, MapType.AXIS, axis("left_stick", "right"), "left_stick_right", "faceview"
      ),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.LEFT_STICK_AXIS_UP, MapType.AXIS, axis("left_stick", "up"), "left_stick_up", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.RIGHT_STICK_AXIS_LEFT, MapType.AXIS, axis("right_stick", "left"), "right_stick_left", "faceview"
      ),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.RIGHT_STICK_AXIS_DOWN, MapType.AXIS, axis("right_stick", "down"), "right_stick_down", "faceview"
      ),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.RIGHT_STICK_AXIS_RIGHT, MapType.AXIS, axis("right_stick", "right"), "right_stick_right", "faceview"
      ),
      new ControllerMappingMakerScreen.MappingStage(GamepadInputs.RIGHT_STICK_AXIS_UP, MapType.AXIS, axis("right_stick", "up"), "right_stick_up", "faceview"),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.LEFT_TRIGGER_AXIS,
         MapType.AXIS,
         Component.translatable("controlify.gui.mapping_maker.instruction.left_trigger"),
         "left_trigger",
         "triggerview"
      ),
      new ControllerMappingMakerScreen.MappingStage(
         GamepadInputs.RIGHT_TRIGGER_AXIS,
         MapType.AXIS,
         Component.translatable("controlify.gui.mapping_maker.instruction.right_trigger"),
         "right_trigger",
         "triggerview"
      )
   );
   private ControllerMappingMakerScreen.MappingStage currentStage = null;
   private final List<ControllerMappingMakerScreen.MappingStage> stages;
   private Button goBackButton;
   private final Screen lastScreen;

   public ControllerMappingMakerScreen(
      InputComponent inputComponent, Screen lastScreen, List<ControllerMappingMakerScreen.MappingStage> stages, Iterable<DeadzoneGroup> deadzoneGroups
   ) {
      super(Component.literal("Gamepad Emulation Mapping Creator"));
      this.inputComponent = inputComponent;
      this.lastScreen = lastScreen;
      this.stages = stages;
      this.mappingBuilder.putDeadzoneGroups(deadzoneGroups);
      DeviceSettings deviceSettings = Controlify.instance().config().getSettings().getOrCreateDeviceSettings(inputComponent.getController().uid());
      deviceSettings.mapping = null;
   }

   public static ControllerMappingMakerScreen createGamepadMapping(InputComponent inputComponent, Screen lastScreen) {
      return new ControllerMappingMakerScreen(inputComponent, lastScreen, GAMEPAD_STAGES, GamepadInputs.DEADZONE_GROUPS);
   }

   protected void init() {
      this.addRenderableWidget(
         this.goBackButton = Button.builder(Component.translatable("controlify.gui.mapping_maker.go_back"), button -> this.goBackStage())
            .bounds(this.width / 2 - 152, this.height - 60, 150, 20)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.mapping_maker.go_back.tooltip")))
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("controlify.gui.mapping_maker.no_map"), button -> this.mapAsNone())
            .bounds(this.width / 2 + 2, this.height - 60, 150, 20)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.mapping_maker.no_map.tooltip")))
            .build()
      );
      this.goBackButton.active = false;
   }

   public void tick() {
      if (this.delayTillNextStage >= 0) {
         this.delayTillNextStage--;
         if (this.delayTillNextStage == -1) {
            if (this.currentStage == null) {
               this.setStage(this.stages.get(0));
            } else {
               int index = this.stages.indexOf(this.currentStage);
               int nextIndex = index + 1;
               if (nextIndex >= this.stages.size()) {
                  this.onClose();
               } else {
                  this.setStage(this.stages.get(index + 1));
                  this.goBackButton.active = true;
               }
            }
         }
      } else {
         if (this.currentStage == null) {
            this.setStage(this.stages.get(0));
         } else if (this.currentStage.isSatisfied() && this.delayTillNextStage == -1) {
            this.delayTillNextStage = 20;
         }

         if (this.currentStage != null && !this.currentStage.isSatisfied()) {
            ControllerStateView stateNow = this.inputComponent.stateNow();
            ControllerStateView stateThen = this.inputComponent.stateThen();
            this.processStage(this.currentStage, stateNow, stateThen);
         }
      }
   }

   private void processStage(ControllerMappingMakerScreen.MappingStage stage, ControllerStateView stateNow, ControllerStateView stateThen) {
      for (Identifier button : stateNow.getButtons()) {
         boolean now = stateNow.isButtonDown(button);
         boolean prev = stateThen.isButtonDown(button);
         if (now != prev) {
            MappingEntry mapping = switch (stage.outputType()) {
               case BUTTON -> new MappingEntry.FromButton.ToButton(button, stage.originInput(), !now);
               case AXIS -> new MappingEntry.FromButton.ToAxis(button, stage.originInput(), prev ? 1.0F : 0.0F, now ? 1.0F : 0.0F);
               case HAT -> {
                  HatState state = now ? HatState.DOWN : HatState.UP;
                  yield new MappingEntry.FromButton.ToHat(button, stage.originInput(), HatState.CENTERED, state);
               }
               case NOTHING -> null;
            };
            this.mappingBuilder.putMapping(mapping);
            stage.setSatisfied(true);
            return;
         }
      }

      for (Identifier axis : stateNow.getAxes()) {
         float now = stateNow.getAxisState(axis);
         float prev = stateThen.getAxisState(axis);
         float diff = prev - now;
         if (Math.abs(diff) > 0.3F) {
            MappingEntry mapping = switch (stage.outputType()) {
               case BUTTON -> new MappingEntry.FromAxis.ToButton(axis, stage.originInput(), 0.5F);
               case AXIS -> new MappingEntry.FromAxis.ToAxis(axis, stage.originInput(), 0.0F, 0.0F, 1.0F, 1.0F);
               case HAT -> new MappingEntry.FromAxis.ToHat(axis, stage.originInput(), 0.5F, diff > 0.0F ? HatState.UP : HatState.DOWN);
               case NOTHING -> null;
            };
            this.mappingBuilder.putMapping(mapping);
            stage.setSatisfied(true);
            return;
         }
      }

      for (Identifier hat : stateNow.getHats()) {
         HatState now = stateNow.getHatState(hat);
         HatState prev = stateThen.getHatState(hat);
         if (now != prev) {
            MappingEntry mapping = switch (stage.outputType()) {
               case BUTTON -> new MappingEntry.FromHat.ToButton(hat, stage.originInput(), now);
               case AXIS -> new MappingEntry.FromHat.ToAxis(hat, stage.originInput(), now, 0.0F, 1.0F);
               case HAT -> new MappingEntry.FromHat.ToHat(hat, stage.originInput());
               case NOTHING -> null;
            };
            this.mappingBuilder.putMapping(mapping);
            stage.setSatisfied(true);
            return;
         }
      }
   }

   private void setStage(ControllerMappingMakerScreen.MappingStage stage) {
      this.currentStage = stage;
   }

   private void mapAsNone() {
      MappingEntry mapping = switch (this.currentStage.outputType()) {
         case BUTTON -> new MappingEntry.FromNothing.ToButton(this.currentStage.originInput(), false);
         case AXIS -> new MappingEntry.FromNothing.ToAxis(this.currentStage.originInput(), 0.0F);
         case HAT -> new MappingEntry.FromNothing.ToHat(this.currentStage.originInput());
         case NOTHING -> null;
      };
      this.mappingBuilder.putMapping(mapping);
      this.delayTillNextStage = 0;
   }

   public void onClose() {
      MinecraftUtil.setScreen(this.lastScreen);
      DeviceSettings deviceSettings = Controlify.instance().config().getSettings().getOrCreateDeviceSettings(this.inputComponent.getController().uid());
      deviceSettings.mapping = this.mappingBuilder.build();
      Controlify.instance().config().saveSafely();
   }

   private void goBackStage() {
      int index = this.stages.indexOf(this.currentStage);
      int nextIndex = index - 1;
      if (nextIndex >= 0) {
         this.setStage(this.stages.get(index - 1));
         this.currentStage.setSatisfied(false);
      }

      this.goBackButton.active = nextIndex > 0;
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      graphics.centeredText(this.font, Component.translatable("controlify.gui.mapping_maker.title"), this.width / 2, 15, -1);
      graphics.centeredText(
         this.font,
         (Component)(this.currentStage == null ? Component.translatable("controlify.gui.mapping_maker.please_wait") : this.currentStage.name()),
         this.width / 2,
         this.height - 20,
         -1
      );
      int safeZone = Math.min(this.width, this.height) - 30;
      float scale = safeZone / 32.0F;
      Matrix3x2fStack pose = graphics.pose();
      pose.pushMatrix();
      pose.translate(this.width / 2.0F, -5.0F);
      pose.translate(-32.0F * scale / 2.0F, 0.0F);
      pose.scale(scale, scale);
      float colour = this.currentStage != null && this.currentStage.isSatisfied() ? 0.46F : 1.0F;
      if (this.currentStage != null && this.currentStage.background() != null) {
         Identifier texture = this.currentStage.background();
         int color = ColorUtils.grey(colour, 1.0F);
         graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32, color);
      }

      if (this.currentStage == null || !this.currentStage.isSatisfied()) {
         Identifier texture = this.currentStage != null ? this.currentStage.foreground() : CUtil.rl("textures/gui/controllerdiagram/faceview.png");
         int color = ColorUtils.grey(colour, 1.0F);
         graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, 32, 32, 32, 32, color);
      }

      pose.popMatrix();
      float progress = this.currentStage != null ? (float)(this.stages.indexOf(this.currentStage) + 1) / this.stages.size() : 0.0F;
      RenderUtils.extractBar(graphics, this.width / 2, this.height - 30, progress);
   }

   private static Component button(String buttonName) {
      return Component.translatable(
         "controlify.gui.mapping_maker.instruction.button", new Object[]{Component.translatable("controlify.gui.mapping_maker.instruction." + buttonName)}
      );
   }

   private static Component axis(String axisName, String direction) {
      MutableComponent axisText = Component.translatable("controlify.gui.mapping_maker.instruction." + axisName);
      MutableComponent directionText = Component.translatable("controlify.gui.mapping_maker.instruction.axis_" + direction);
      return Component.translatable("controlify.gui.mapping_maker.instruction.axis", new Object[]{axisText, directionText});
   }

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.screenProcessor;
   }

   public static class MappingStage {
      private final Identifier originInput;
      private final MapType outputType;
      private final Component name;
      private final Identifier foreground;
      private final Identifier background;
      private boolean satisfied;

      public MappingStage(Identifier originInput, MapType outputType, Component name, String foreground, String background) {
         this.originInput = originInput;
         this.outputType = outputType;
         this.name = name;
         this.foreground = CUtil.rl("textures/gui/controllerdiagram/" + foreground + ".png");
         this.background = CUtil.rl("textures/gui/controllerdiagram/" + foreground + ".png");
      }

      public Identifier originInput() {
         return this.originInput;
      }

      public MapType outputType() {
         return this.outputType;
      }

      public Component name() {
         return this.name;
      }

      public Identifier foreground() {
         return this.foreground;
      }

      public Identifier background() {
         return this.background;
      }

      public boolean isSatisfied() {
         return this.satisfied;
      }

      public void setSatisfied(boolean satisfied) {
         this.satisfied = satisfied;
      }
   }

   private static class ScreenProcessorImpl extends ScreenProcessor<ControllerMappingMakerScreen> {
      public ScreenProcessorImpl(ControllerMappingMakerScreen screen) {
         super(screen);
      }

      @Override
      public void onControllerUpdate(ControllerEntity controller) {
      }
   }
}
