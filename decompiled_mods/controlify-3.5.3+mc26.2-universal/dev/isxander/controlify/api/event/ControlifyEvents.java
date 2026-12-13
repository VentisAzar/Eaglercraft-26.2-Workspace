package dev.isxander.controlify.api.event;

import dev.isxander.controlify.InputMode;
import dev.isxander.controlify.api.ingameinput.LookInputModifier;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.platform.EventHandler;

public final class ControlifyEvents {
   public static final EventHandler<ControlifyEvents.ControllerConnected> CONTROLLER_CONNECTED = EventHandler.createPlatformBackedEvent();
   public static final EventHandler<ControlifyEvents.ControllerDisconnected> CONTROLLER_DISCONNECTED = EventHandler.createPlatformBackedEvent();
   public static final EventHandler<ControlifyEvents.InputModeChanged> INPUT_MODE_CHANGED = EventHandler.createPlatformBackedEvent();
   public static final EventHandler<ControlifyEvents.ControllerStateUpdate> ACTIVE_CONTROLLER_TICKED = EventHandler.createPlatformBackedEvent();
   @Deprecated
   public static final EventHandler<ControlifyEvents.ControllerStateUpdate> CONTROLLER_STATE_UPDATED = ACTIVE_CONTROLLER_TICKED;
   public static final EventHandler<ControlifyEvents.ControllerStateUpdate> CONTROLLER_STATE_UPDATE = EventHandler.createPlatformBackedEvent();
   public static final EventHandler<ControlifyEvents.VirtualMouseToggled> VIRTUAL_MOUSE_TOGGLED = EventHandler.createPlatformBackedEvent();
   public static final EventHandler<LookInputModifier> LOOK_INPUT_MODIFIER = EventHandler.createPlatformBackedEvent();

   public record ControllerConnected(ControllerEntity controller, boolean hotplugged, @Deprecated boolean newController) {
   }

   public record ControllerDisconnected(ControllerEntity controller) {
   }

   public record ControllerStateUpdate(ControllerEntity controller) {
   }

   public record InputModeChanged(InputMode mode) {
   }

   public record VirtualMouseToggled(boolean enabled) {
   }
}
