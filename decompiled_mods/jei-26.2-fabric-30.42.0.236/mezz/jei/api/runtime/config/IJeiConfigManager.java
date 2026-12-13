package mezz.jei.api.runtime.config;

import java.util.Collection;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@Deprecated(since = "30.33.0", forRemoval = true)
@NonExtendable
public interface IJeiConfigManager {
   @Unmodifiable Collection<IJeiConfigFile> getConfigFiles();
}
