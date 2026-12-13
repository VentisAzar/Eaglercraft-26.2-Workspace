package mezz.jei.api.runtime.config;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@Deprecated(since = "30.33.0", forRemoval = true)
@NonExtendable
public interface IJeiConfigValue<T> {
   String getName();

   Component getLocalizedName();

   Component getLocalizedDescription();

   T getValue();

   T getDefaultValue();

   boolean set(T var1);

   default void addListener(Consumer<T> listener) {
   }

   IJeiConfigValueSerializer<T> getSerializer();
}
