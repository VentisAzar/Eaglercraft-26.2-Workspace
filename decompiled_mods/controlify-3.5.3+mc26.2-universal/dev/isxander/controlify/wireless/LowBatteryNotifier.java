package dev.isxander.controlify.wireless;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.battery.BatteryLevelComponent;
import dev.isxander.controlify.controller.battery.PowerState;
import dev.isxander.controlify.controllermanager.ControllerManager;
import dev.isxander.controlify.utils.MinecraftUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.chat.Component;

public class LowBatteryNotifier {
   private static final Set<String> notifiedControllers = new HashSet<>();
   private static int interval;

   public static void tick() {
      if (interval > 0) {
         interval--;
      } else {
         interval = 1200;
         if (Controlify.instance().config().getSettings().globalSettings().notifyLowBattery) {
            ControllerManager controllerManager = Controlify.instance().getControllerManager().orElse(null);
            if (controllerManager != null) {
               for (ControllerEntity controller : controllerManager.getConnectedControllers()) {
                  PowerState batteryLevel = controller.batteryLevel().map(BatteryLevelComponent::getBatteryLevel).orElse(new PowerState.Unknown());
                  String uid = controller.uid();
                  if (!(batteryLevel instanceof PowerState.Depleting depleting && depleting.percent() <= 10)) {
                     notifiedControllers.remove(uid);
                  } else if (!notifiedControllers.contains(uid)) {
                     MinecraftUtil.sendToast(
                        Component.translatable("controlify.toast.low_battery.title"),
                        Component.translatable("controlify.toast.low_battery.message", new Object[]{controller.name(), depleting.percent() + "%"}),
                        true
                     );
                     notifiedControllers.add(uid);
                  }
               }
            }
         }
      }
   }
}
