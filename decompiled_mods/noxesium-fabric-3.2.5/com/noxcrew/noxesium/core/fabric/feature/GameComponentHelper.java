package com.noxcrew.noxesium.core.fabric.feature;

import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.List;
import net.minecraft.resources.Identifier;

public class GameComponentHelper {
   public static boolean isDebugEntryAllowed(Identifier key, boolean fallback) {
      String string = key.toString();
      List<String> denied = (List<String>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.DEBUG_ENTRIES_DENIED);
      if (denied != null && denied.contains(string)) {
         return false;
      }

      List<String> allowed = (List<String>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.DEBUG_ENTRIES_ALLOWED);
      if (allowed != null && allowed.contains(string)) {
         return true;
      }

      List<String> override = (List<String>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.DEBUG_ENTRIES_OVERRIDE);
      return override != null ? override.contains(string) : fallback;
   }
}
