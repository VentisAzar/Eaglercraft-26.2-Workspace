package dev.isxander.controlify.config.dto.profile.defaults;

import dev.isxander.controlify.config.dto.profile.ProfileConfig;

public interface DefaultConfigProvider {
   boolean isReady();

   ProfileConfig getDefault();
}
