package dev.isxander.controlify.utils;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controllermanager.ControllerManager;
import dev.isxander.controlify.platform.Environment;
import dev.isxander.controlify.platform.main.PlatformMainUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;

public class DebugDump {
   public static String dumpDebug() {
      DebugDump.IndentedStringBuilder dump = new DebugDump.IndentedStringBuilder();
      LocalDateTime dateTime = LocalDateTime.now();
      String formattedDate = dateTime.format(DateTimeFormatter.ISO_DATE_TIME);
      dump.line("CONTROLIFY DEBUG DUMP - ", formattedDate, '\n');
      dump.line("Controlify version: ", PlatformMainUtil.getControlifyVersion());
      dump.line("Minecraft version: ", SharedConstants.getCurrentVersion().name());
      if (PlatformMainUtil.getEnv() == Environment.CLIENT) {
         dump.line("Client").pushIndent();
         dumpClientDebug(dump);
         dump.popIndent();
      }

      return dump.build();
   }

   private static void dumpClientDebug(DebugDump.IndentedStringBuilder dump) {
      dump.line("Platform: ", com.sun.jna.Platform.RESOURCE_PREFIX);
      dump.line();
      Optional<ControllerManager> controllerManagerOpt = Controlify.instance().getControllerManager();
      if (controllerManagerOpt.isPresent()) {
         ControllerManager controllerManager = controllerManagerOpt.get();
         dump.line("Controller-manager: ", controllerManager.getClass().getName());
         dump.line("Connected Controllers:").pushIndent();

         for (ControllerEntity controller : controllerManager.getConnectedControllers()) {
            dump.line("Name: ", controller.name());
            dump.line("Identified type: ", controller.info().type());
            dump.line("GUID: ", controller.guid());
            dump.line("UID: ", controller.uid());
            dump.line("UCID: ", controller.info().ucid());
            controller.info().hid().ifPresent(hid -> dump.line("HID: ", hid.hidid()));
            controller.input().ifPresentOrElse(input -> {
               dump.line("Input Component:").pushIndent();
               dump.line("Definitely gamepad: ", input.isDefinitelyGamepad());
               dump.line("Available inputs:").pushIndent();

               for (Identifier button : input.stateNow().getButtons()) {
                  dump.line("BTN ", button);
               }

               for (Identifier axis : input.stateNow().getAxes()) {
                  dump.line("AXS ", axis);
               }

               for (Identifier hat : input.stateNow().getHats()) {
                  dump.line("HAT ", hat);
               }

               dump.popIndent();
               dump.popIndent();
            }, () -> dump.line("Input Component: UNSUPPORTED"));
            dump.line("Rumble supported: ", controller.rumble().isPresent());
            dump.line("Trigger rumble supported: ", controller.triggerRumble().isPresent());
            dump.line("Battery level: ", controller.batteryLevel().map(b -> b.getBatteryLevel().toString()).orElse("UNSUPPORTED"));
            dump.line("Gyro supported: ", controller.gyro().isPresent());
            dump.line("Touchpads supported: ", controller.touchpad().map(touchpad -> touchpad.touchpads().length).orElse(0));
            dump.line("HD haptics supported: ", controller.hdHaptics().isPresent());
            dump.line("Log:").pushIndent().line(controller.getLogger().export()).popIndent();
            dump.line();
         }

         dump.popIndent();
      }
   }

   private static class IndentedStringBuilder {
      private final StringBuilder sb = new StringBuilder();
      private int indent;

      public DebugDump.IndentedStringBuilder line(Object... parts) {
         this.sb.append("  ".repeat(this.indent));

         for (Object part : parts) {
            String stringified = part.toString().replace("\n", "\n" + "  ".repeat(this.indent));
            this.sb.append(stringified);
         }

         this.sb.append('\n');
         return this;
      }

      public DebugDump.IndentedStringBuilder pushIndent() {
         this.indent++;
         return this;
      }

      public DebugDump.IndentedStringBuilder popIndent() {
         this.indent--;
         return this;
      }

      public String build() {
         return this.sb.toString();
      }
   }
}
