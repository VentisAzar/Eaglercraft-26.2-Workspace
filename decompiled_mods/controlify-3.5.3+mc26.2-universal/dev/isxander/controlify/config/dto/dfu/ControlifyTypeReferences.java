package dev.isxander.controlify.config.dto.dfu;

import com.mojang.datafixers.DSL.TypeReference;

public final class ControlifyTypeReferences {
   public static final TypeReference USER_STATE = () -> "controlify:user_state";
   public static final TypeReference SHARED_CONFIG = () -> "controlify:shared_config";
   public static final TypeReference PROFILE_CONFIG = () -> "controlify:profile_config";

   private ControlifyTypeReferences() {
   }
}
