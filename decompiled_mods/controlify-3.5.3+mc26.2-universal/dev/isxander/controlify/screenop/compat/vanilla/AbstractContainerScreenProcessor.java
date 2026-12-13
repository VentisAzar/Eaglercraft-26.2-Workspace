package dev.isxander.controlify.screenop.compat.vanilla;

import dev.isxander.controlify.InputMode;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.contextual.ContainerContext;
import dev.isxander.controlify.api.contextual.GuideInstance;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.contextual.ContextualDomains;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.haptic.HapticEffects;
import dev.isxander.controlify.gui.guide.GuideRenderer;
import dev.isxander.controlify.mixins.feature.guide.screen.AbstractContainerScreenAccessor;
import dev.isxander.controlify.mixins.feature.screenop.ScreenAccessor;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.virtualmouse.VirtualMouseBehaviour;
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class AbstractContainerScreenProcessor<T extends AbstractContainerScreen<?>> extends ScreenProcessor<T> {
   private final GuideInstance<ContainerContext> guideInstance;
   private GuideRenderer.Renderable guideRenderable;
   private final Supplier<Slot> hoveredSlot;
   private final AbstractContainerScreenProcessor.ClickSlotFunction clickSlotFunction;
   private final Predicate<ControllerEntity> doItemSlotActions;

   public AbstractContainerScreenProcessor(
      T screen, Supplier<Slot> hoveredSlot, AbstractContainerScreenProcessor.ClickSlotFunction clickSlotFunction, Predicate<ControllerEntity> doItemSlotActions
   ) {
      super(screen);
      this.hoveredSlot = hoveredSlot;
      this.clickSlotFunction = clickSlotFunction;
      this.doItemSlotActions = doItemSlotActions;
      this.guideInstance = ContextualDomains.INSTANCE.container().createGuideInstance(minecraft.font);
   }

   @Override
   protected void handleScreenVMouse(ControllerEntity controller, VirtualMouseHandler vmouse) {
      AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor)this.screen;
      ContainerContext ctx = new ContainerContext(
         minecraft.player,
         this.hoveredSlot.get(),
         this.screen.getMenu().getCarried(),
         accessor.controlify$invokeHasClickedOutside(
            vmouse.getCurrentX(1.0F), vmouse.getCurrentY(1.0F), accessor.controlify$getLeftPos(), accessor.controlify$getTopPos()
         ),
         controller,
         controller.settings().generic.guide.verbosity
      );
      this.guideInstance.update(ctx);
      Slot hoveredSlot = this.hoveredSlot.get();
      if (hoveredSlot != null) {
         if (hoveredSlot.hasItem() && this.doItemSlotActions.test(controller)) {
            return;
         }

         if (ControlifyBindings.INV_SELECT.on(controller).justPressed()) {
            this.clickSlotFunction.clickSlot(hoveredSlot, hoveredSlot.index, 0, ContainerInput.PICKUP);
            this.hapticNavigate();
         }

         if (ControlifyBindings.INV_QUICK_MOVE.on(controller).justPressed()) {
            this.clickSlotFunction.clickSlot(hoveredSlot, hoveredSlot.index, 0, ContainerInput.QUICK_MOVE);
            this.hapticNavigate();
         }

         if (ControlifyBindings.INV_TAKE_HALF.on(controller).justPressed()) {
            this.clickSlotFunction.clickSlot(hoveredSlot, hoveredSlot.index, 1, ContainerInput.PICKUP);
            this.hapticNavigate();
         }
      } else {
         vmouse.handleCompatibilityBinds(controller);
      }

      if (!this.screen.getMenu().getCarried().isEmpty() && ControlifyBindings.DROP_INVENTORY.on(controller).justPressed()) {
         this.clickSlotFunction.clickSlot(null, -999, 0, ContainerInput.PICKUP);
         this.hapticNavigate();
      }
   }

   @Override
   public void onWidgetRebuild() {
      this.guideRenderable = (GuideRenderer.Renderable)this.guideInstance.renderable(true, false);
      if (ControlifyApi.get().currentInputMode().isController()) {
         this.setRenderGuide(true);
      }
   }

   @Override
   public void onInputModeChanged(InputMode mode) {
      this.setRenderGuide(mode.isController());
   }

   private void setRenderGuide(boolean render) {
      ControlifyApi.get().getCurrentController().ifPresent(c -> this.guideRenderable.setGuiScale(c.settings().generic.guide.screenGuiScale));
      render &= ControlifyApi.get().getCurrentController().map(c -> c.settings().generic.guide.showScreenGuides).orElse(false);
      List<Renderable> renderables = ((ScreenAccessor)this.screen).controlify$getRenderables();
      if (render) {
         renderables.add(this.guideRenderable);
      } else if (this.guideRenderable != null) {
         renderables.remove(this.guideRenderable);
      }
   }

   public void onHoveredSlotChanged(Slot newSlot, Slot oldSlot) {
      if (ControlifyApi.get().currentInputMode().isController()) {
         this.hapticNavigate();
      }
   }

   private void hapticNavigate() {
      ControlifyApi.get().getCurrentController().flatMap(ControllerEntity::hdHaptics).ifPresent(hh -> hh.playHaptic(HapticEffects.NAVIGATE));
   }

   @Override
   public VirtualMouseBehaviour virtualMouseBehaviour() {
      return VirtualMouseBehaviour.CURSOR_SCROLL;
   }

   @FunctionalInterface
   public interface ClickSlotFunction {
      void clickSlot(Slot slot, int slotId, int button, ContainerInput containerInput);
   }
}
