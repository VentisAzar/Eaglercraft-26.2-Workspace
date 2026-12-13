package dev.isxander.controlify.virtualmouse;

import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.InputMode;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.api.vmousesnapping.ISnapBehaviour;
import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.input.GamepadInputs;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.controller.touchpad.TouchpadComponent;
import dev.isxander.controlify.debug.DebugProperties;
import dev.isxander.controlify.mixins.feature.virtualmouse.MouseHandlerAccessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.ControllerUtils;
import dev.isxander.controlify.utils.HoldRepeatHelper;
import dev.isxander.controlify.utils.MinecraftUtil;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2d;
import org.joml.Vector2dc;
import org.joml.Vector2i;

public class VirtualMouseHandler {
   private static final Identifier CURSOR_TEXTURE = CUtil.rl("textures/gui/virtual_mouse.png");
   private double targetX;
   private double targetY;
   private double currentX;
   private double currentY;
   private double scrollX;
   private double scrollY;
   private float prevXFinger;
   private float prevYFinger;
   private final Minecraft minecraft;
   private boolean virtualMouseEnabled;
   private Set<SnapPoint> snapPoints;
   private SnapPoint lastSnappedPoint;
   private final HoldRepeatHelper holdRepeatHelper = new HoldRepeatHelper(10, 3);

   public VirtualMouseHandler() {
      this.minecraft = Minecraft.getInstance();
      this.snapPoints = this.collectSnapPoints();
      ControlifyEvents.INPUT_MODE_CHANGED.register(event -> this.onInputModeChanged(event.mode()));
   }

   public void handleControllerInput(ControllerEntity controller) {
      if (MinecraftUtil.getScreen() != null) {
         if (ControlifyBindings.VMOUSE_TOGGLE.on(controller).justPressed()) {
            this.toggleVirtualMouse();
         }

         if (this.virtualMouseEnabled) {
            InputComponent input = controller.input().orElseThrow();
            Optional<TouchpadComponent> touchpad = controller.touchpad();
            InputBinding moveRight = ControlifyBindings.VMOUSE_MOVE_RIGHT.on(controller);
            InputBinding moveLeft = ControlifyBindings.VMOUSE_MOVE_LEFT.on(controller);
            InputBinding moveDown = ControlifyBindings.VMOUSE_MOVE_DOWN.on(controller);
            InputBinding moveUp = ControlifyBindings.VMOUSE_MOVE_UP.on(controller);
            Vector2d impulse = ControllerUtils.applyEasingToLength(
               moveRight.analogueNow() - moveLeft.analogueNow(), moveDown.analogueNow() - moveUp.analogueNow(), x -> Math.pow(x, 3.0)
            );
            Vector2d prevImpulse = ControllerUtils.applyEasingToLength(
               moveRight.analoguePrev() - moveLeft.analoguePrev(), moveDown.analoguePrev() - moveUp.analoguePrev(), x -> Math.pow(x, 3.0)
            );
            this.snapPoints = this.collectSnapPoints();
            if (impulse.x == 0.0 && impulse.y == 0.0 && (prevImpulse.x != 0.0 || prevImpulse.y != 0.0)) {
               this.snapToClosestPoint();
            }

            float sensitivity = input.settings().sensitivity.virtualMouseSensitivity;
            if (!input.settings().sensitivity.isLCE) {
               float windowSizeModifier = Math.max(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight()) / 800.0F;
               this.targetX = this.targetX + impulse.x * 20.0 * sensitivity * windowSizeModifier;
               this.targetY = this.targetY + impulse.y * 20.0 * sensitivity * windowSizeModifier;
            } else {
               float windowSizeModifier = (float)this.minecraft.getWindow().getScreenWidth() / this.minecraft.getWindow().getGuiScaledWidth();
               this.targetX = this.targetX + impulse.x * 10.0 * sensitivity * windowSizeModifier;
               this.targetY = this.targetY + impulse.y * 10.0 * sensitivity * windowSizeModifier;
            }

            this.targetX = Mth.clamp(this.targetX, 0.0, this.minecraft.getWindow().getWidth());
            this.targetY = Mth.clamp(this.targetY, 0.0, this.minecraft.getWindow().getHeight());
            if (this.holdRepeatHelper.shouldAction(ControlifyBindings.VMOUSE_SNAP_UP.on(controller))) {
               this.snapInDirection(ScreenDirection.UP);
               this.holdRepeatHelper.onNavigate();
            } else if (this.holdRepeatHelper.shouldAction(ControlifyBindings.VMOUSE_SNAP_DOWN.on(controller))) {
               this.snapInDirection(ScreenDirection.DOWN);
               this.holdRepeatHelper.onNavigate();
            } else if (this.holdRepeatHelper.shouldAction(ControlifyBindings.VMOUSE_SNAP_LEFT.on(controller))) {
               this.snapInDirection(ScreenDirection.LEFT);
               this.holdRepeatHelper.onNavigate();
            } else if (this.holdRepeatHelper.shouldAction(ControlifyBindings.VMOUSE_SNAP_RIGHT.on(controller))) {
               this.snapInDirection(ScreenDirection.RIGHT);
               this.holdRepeatHelper.onNavigate();
            }

            VirtualMouseBehaviour vmouseBehaviour = ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).virtualMouseBehaviour();
            if (vmouseBehaviour.isDefaultOr(VirtualMouseBehaviour.ENABLED)) {
               this.handleCompatibilityBinds(controller);
               this.handleScroll(controller);
            } else if (vmouseBehaviour.isDefaultOr(VirtualMouseBehaviour.CURSOR_SCROLL)) {
               this.handleScroll(controller);
            }

            if (ControlifyBindings.GUI_BACK.on(controller).justPressed() && MinecraftUtil.getScreen() != null) {
               ScreenProcessor.playClackSound();
               MinecraftUtil.getScreen().onClose();
            }
         }
      }
   }

   public void handleCompatibilityBinds(ControllerEntity controller) {
      long windowHandle = this.minecraft.getWindow().handle();
      InputComponent input = controller.input().orElseThrow();
      boolean touchpadPressed = input.stateNow().isButtonDown(GamepadInputs.TOUCHPAD_1_BUTTON);
      boolean prevTouchpadPressed = input.stateThen().isButtonDown(GamepadInputs.TOUCHPAD_1_BUTTON);
      if (!ControlifyBindings.VMOUSE_LCLICK.on(controller).justPressed() && (!touchpadPressed || prevTouchpadPressed)) {
         if (ControlifyBindings.VMOUSE_LCLICK.on(controller).justReleased() || !touchpadPressed && prevTouchpadPressed) {
            this.simulateMousePress(0, 0, 0);
         }
      } else {
         this.simulateMousePress(0, 1, 0);
      }

      if (!ControlifyBindings.VMOUSE_RCLICK.on(controller).justPressed() && (!touchpadPressed || prevTouchpadPressed)) {
         if (ControlifyBindings.VMOUSE_RCLICK.on(controller).justReleased() || !touchpadPressed && prevTouchpadPressed) {
            this.simulateMousePress(1, 0, 0);
         }
      } else {
         this.simulateMousePress(1, 1, 0);
      }

      if (ControlifyBindings.VMOUSE_SHIFT_CLICK.on(controller).justPressed()) {
         this.simulateMousePress(0, 1, 1);
         this.simulateMousePress(0, 0, 1);
      }
   }

   public void handleScroll(ControllerEntity controller) {
      this.scrollY = this.scrollY
         + (ControlifyBindings.VMOUSE_SCROLL_UP.on(controller).analogueNow() - ControlifyBindings.VMOUSE_SCROLL_DOWN.on(controller).analogueNow());
   }

   private void simulateMousePress(int button, int action, int modifiers) {
      MouseHandlerAccessor mouseHandler = (MouseHandlerAccessor)this.minecraft.mouseHandler;
      long windowHandle = this.minecraft.getWindow().handle();
      mouseHandler.controlify$invokeOnButton(windowHandle, new MouseButtonInfo(button, modifiers), action);
   }

   public void updateMouse() {
      if (this.virtualMouseEnabled) {
         float delta = this.minecraft.getDeltaTracker().getRealtimeDeltaTicks();
         long windowHandle = this.minecraft.getWindow().handle();
         if (Math.round(this.targetX * 100.0) / 100.0 == Math.round(this.currentX * 100.0) / 100.0
            && Math.round(this.targetY * 100.0) / 100.0 == Math.round(this.currentY * 100.0) / 100.0) {
            this.currentX = this.targetX;
            this.currentY = this.targetY;
         } else {
            double newX = Mth.lerp(delta, this.currentX, this.targetX);
            double newY = Mth.lerp(delta, this.currentY, this.targetY);
            double relX = newX - this.currentX;
            double relY = newY - this.currentY;
            ((MouseHandlerAccessor)this.minecraft.mouseHandler).controlify$invokeOnMove(windowHandle, newX, newY);
            this.currentX = newX;
            this.currentY = newY;
         }

         if (!(Math.abs(this.scrollX) >= 0.01) && !(Math.abs(this.scrollY) >= 0.01)) {
            this.scrollX = this.scrollY = 0.0;
         } else {
            double currentScrollY = this.scrollY * delta;
            this.scrollY -= currentScrollY;
            double currentScrollX = this.scrollX * delta;
            this.scrollX -= currentScrollX;
            ((MouseHandlerAccessor)this.minecraft.mouseHandler).controlify$invokeOnScroll(windowHandle, currentScrollX, currentScrollY);
         }
      }
   }

   public void snapToClosestPoint() {
      Window window = this.minecraft.getWindow();
      Vector2d scaleFactor = new Vector2d(
         (double)window.getGuiScaledWidth() / window.getScreenWidth(), (double)window.getGuiScaledHeight() / window.getScreenHeight()
      );
      Vector2d target = new Vector2d(this.targetX, this.targetY).mul(scaleFactor);
      if (this.lastSnappedPoint != null
         && this.lastSnappedPoint.position().distanceSquared(new Vector2i(target, 2)) > (long)this.lastSnappedPoint.range() * this.lastSnappedPoint.range()) {
         this.lastSnappedPoint = null;
      }

      SnapPoint closestSnapPoint = (SnapPoint)this.snapPoints
         .stream()
         .filter(snapPoint -> !snapPoint.equals(this.lastSnappedPoint))
         .map(snapPoint -> new Pair(snapPoint, snapPoint.position().distanceSquared(new Vector2i(target, 2))))
         .filter(point -> (Long)point.getSecond() <= (long)((SnapPoint)point.getFirst()).range() * ((SnapPoint)point.getFirst()).range())
         .min(Comparator.comparingLong(Pair::getSecond))
         .orElse(new Pair(null, Long.MAX_VALUE))
         .getFirst();
      if (closestSnapPoint != null) {
         this.snapToPoint(closestSnapPoint, scaleFactor);
      }
   }

   public void snapInDirection(ScreenDirection direction) {
      Window window = this.minecraft.getWindow();
      Vector2d scaleFactor = new Vector2d(
         (double)window.getGuiScaledWidth() / window.getScreenWidth(), (double)window.getGuiScaledHeight() / window.getScreenHeight()
      );
      Vector2d target = new Vector2d(this.targetX, this.targetY).mul(scaleFactor);
      Optional<SnapPoint> closestSnapPoint = findOrthogonalSnapPoint(this.lastSnappedPoint, direction, target, this.snapPoints).or(() -> {
         Vector2d orthogonalTarget = new Vector2d(target);
         switch (direction) {
            case UP:
               orthogonalTarget.y = window.getGuiScaledHeight();
               break;
            case DOWN:
               orthogonalTarget.y = 0.0;
               break;
            case LEFT:
               orthogonalTarget.x = window.getGuiScaledWidth();
               break;
            case RIGHT:
               orthogonalTarget.x = 0.0;
         }

         return findOrthogonalSnapPoint(this.lastSnappedPoint, direction, orthogonalTarget, this.snapPoints);
      });
      closestSnapPoint.ifPresent(snapPoint -> this.snapToPoint(snapPoint, scaleFactor));
   }

   private static Optional<SnapPoint> findOrthogonalSnapPoint(SnapPoint from, ScreenDirection direction, Vector2d target, Collection<SnapPoint> snapPoints) {
      return snapPoints.stream()
         .filter(snapPoint -> !snapPoint.equals(from))
         .map(snapPoint -> new Pair(snapPoint, new Vector2d(snapPoint.position().x() - target.x(), snapPoint.position().y() - target.y())))
         .filter(pair -> {
            Vector2d dist = (Vector2d)pair.getSecond();
            double axis = direction.getAxis() == ScreenAxis.HORIZONTAL ? dist.x : dist.y;
            double positive = direction.isPositive() ? 1.0 : -1.0;
            return axis * positive > 0.0;
         })
         .filter(pair -> {
            SnapPoint snapPoint = (SnapPoint)pair.getFirst();
            Vector2d dist = (Vector2d)pair.getSecond();
            double distance = Math.abs(direction.getAxis() == ScreenAxis.HORIZONTAL ? dist.x : dist.y);
            double deviation = Math.abs(direction.getAxis() == ScreenAxis.HORIZONTAL ? dist.y : dist.x);
            ((Vector2d)pair.getSecond()).set(distance, deviation * 4.0);
            return distance >= snapPoint.range() && deviation < distance * 2.0;
         })
         .min(Comparator.comparingDouble(pair -> {
            Vector2d distDev = (Vector2d)pair.getSecond();
            return distDev.x + distDev.y;
         }))
         .map(Pair::getFirst);
   }

   public void snapToPoint(SnapPoint snapPoint, Vector2dc scaleFactor) {
      this.lastSnappedPoint = snapPoint;
      double newX = snapPoint.position().x() / scaleFactor.x();
      double newY = snapPoint.position().y() / scaleFactor.y();
      double relX = newX - this.currentX;
      double relY = newY - this.currentY;
      long windowHandle = this.minecraft.getWindow().handle();
      ((MouseHandlerAccessor)this.minecraft.mouseHandler).controlify$invokeOnMove(windowHandle, newX, newY);
      this.currentX = this.targetX = newX;
      this.currentY = this.targetY = newY;
   }

   public void onScreenChanged() {
      if (MinecraftUtil.getScreen() != null) {
         if (this.requiresVirtualMouse()) {
            this.enableVirtualMouse();
         } else {
            this.disableVirtualMouse();
         }

         if (Controlify.instance().currentInputMode().isController()) {
            Controlify.instance().hideMouse(true, !this.virtualMouseEnabled);
         }
      } else if (this.virtualMouseEnabled) {
         this.disableVirtualMouse();
         ((MouseHandlerAccessor)this.minecraft.mouseHandler).controlify$setMouseGrabbed(false);
         this.minecraft.mouseHandler.grabMouse();
      }
   }

   public void onInputModeChanged(InputMode mode) {
      if (mode.isController()) {
         if (this.requiresVirtualMouse()) {
            this.enableVirtualMouse();
         }
      } else if (this.virtualMouseEnabled) {
         this.disableVirtualMouse();
      }
   }

   public void renderVirtualMouse(GuiGraphicsExtractor graphics) {
      if (this.virtualMouseEnabled) {
         if (DebugProperties.DEBUG_SNAPPING) {
            for (SnapPoint snapPoint : this.snapPoints) {
               graphics.fill(
                  snapPoint.position().x() - snapPoint.range(),
                  snapPoint.position().y() - snapPoint.range(),
                  snapPoint.position().x() + snapPoint.range(),
                  snapPoint.position().y() + snapPoint.range(),
                  872415231
               );
               graphics.fill(
                  snapPoint.position().x() - 1,
                  snapPoint.position().y() - 1,
                  snapPoint.position().x() + 1,
                  snapPoint.position().y() + 1,
                  snapPoint.equals(this.lastSnappedPoint) ? -256 : -65536
               );
            }
         }

         double scaledX = this.currentX * this.minecraft.getWindow().getGuiScaledWidth() / this.minecraft.getWindow().getScreenWidth();
         double scaledY = this.currentY * this.minecraft.getWindow().getGuiScaledHeight() / this.minecraft.getWindow().getScreenHeight();
         Matrix3x2fStack pose = graphics.pose().pushMatrix();
         pose.translate((float)scaledX, (float)scaledY);
         graphics.nextStratum();
         pose.scale(0.5F, 0.5F);
         graphics.blit(RenderPipelines.GUI_TEXTURED, CURSOR_TEXTURE, -16, -16, 0.0F, 0.0F, 32, 32, 32, 32);
         pose.popMatrix();
      }
   }

   public void enableVirtualMouse() {
      if (!this.virtualMouseEnabled) {
         this.virtualMouseEnabled = true;
         if (this.minecraft.mouseHandler.xpos() == -50.0 && this.minecraft.mouseHandler.ypos() == -50.0) {
            this.targetX = this.currentX = this.minecraft.getWindow().getScreenWidth() / 2.0F;
            this.targetY = this.currentY = this.minecraft.getWindow().getScreenHeight() / 2.0F;
         } else {
            this.targetX = this.currentX = this.minecraft.mouseHandler.xpos();
            this.targetY = this.currentY = this.minecraft.mouseHandler.ypos();
         }

         ControlifyEvents.VIRTUAL_MOUSE_TOGGLED.invoke(new ControlifyEvents.VirtualMouseToggled(true));
         if (MinecraftUtil.getScreen() != null) {
            ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).onVirtualMouseToggled(true);
         }
      }
   }

   public void disableVirtualMouse() {
      if (this.virtualMouseEnabled) {
         this.virtualMouseEnabled = false;
         this.targetX = this.currentX = this.minecraft.mouseHandler.xpos();
         this.targetY = this.currentY = this.minecraft.mouseHandler.ypos();
         ControlifyEvents.VIRTUAL_MOUSE_TOGGLED.invoke(new ControlifyEvents.VirtualMouseToggled(false));
         if (MinecraftUtil.getScreen() != null) {
            ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).onVirtualMouseToggled(false);
         }
      }
   }

   public boolean requiresVirtualMouse() {
      boolean isController = Controlify.instance().currentInputMode().isController();
      boolean hasScreen = MinecraftUtil.getScreen() != null;
      if (isController && hasScreen) {
         return switch (ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).virtualMouseBehaviour()) {
            case DEFAULT -> Controlify.instance()
               .config()
               .getSettings()
               .globalSettings()
               .virtualMouseScreens
               .stream()
               .anyMatch(s -> s.isAssignableFrom(MinecraftUtil.getScreen().getClass()));
            case ENABLED, CURSOR_ONLY, CURSOR_SCROLL -> true;
            case DISABLED -> false;
         };
      } else {
         return false;
      }
   }

   public void toggleVirtualMouse() {
      if (MinecraftUtil.getScreen() != null) {
         if (ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).virtualMouseBehaviour() != VirtualMouseBehaviour.DEFAULT) {
            MinecraftUtil.sendToast(
               Component.translatable("controlify.toast.vmouse_unavailable.title"),
               Component.translatable("controlify.toast.vmouse_unavailable.description"),
               false
            );
         } else {
            Set<Class<?>> screens = Controlify.instance().config().getSettings().globalSettings().virtualMouseScreens;
            Class<? extends Screen> screenClass = (Class<? extends Screen>)MinecraftUtil.getScreen().getClass();
            if (screens.contains(screenClass)) {
               screens.remove(screenClass);
               this.disableVirtualMouse();
               Controlify.instance().hideMouse(true, true);
               MinecraftUtil.sendToast(
                  Component.translatable("controlify.toast.vmouse_disabled.title"),
                  Component.translatable("controlify.toast.vmouse_disabled.description"),
                  false
               );
            } else {
               screens.add(screenClass);
               this.enableVirtualMouse();
               MinecraftUtil.sendToast(
                  Component.translatable("controlify.toast.vmouse_enabled.title"), Component.translatable("controlify.toast.vmouse_enabled.description"), false
               );
            }

            Controlify.instance().config().saveSafely();
         }
      }
   }

   public boolean isVirtualMouseEnabled() {
      return this.virtualMouseEnabled;
   }

   public int getCurrentX(float deltaTime) {
      return (int)Mth.lerp(deltaTime, this.currentX, this.targetX);
   }

   public int getCurrentY(float deltaTime) {
      return (int)Mth.lerp(deltaTime, this.currentY, this.targetY);
   }

   public void preventScrollingThisTick() {
      this.scrollX = 0.0;
      this.scrollY = 0.0;
   }

   private Set<SnapPoint> collectSnapPoints() {
      if (MinecraftUtil.getScreen() instanceof ISnapBehaviour snapBehaviour) {
         Set<SnapPoint> points = new HashSet<>();
         snapBehaviour.controlify$collectSnapPoints(points::add);
         return points;
      } else {
         return Set.of();
      }
   }
}
