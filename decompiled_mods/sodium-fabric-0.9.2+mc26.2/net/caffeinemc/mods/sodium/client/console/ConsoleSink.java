package net.caffeinemc.mods.sodium.client.console;

import net.caffeinemc.mods.sodium.client.console.message.MessageLevel;
import org.jspecify.annotations.NonNull;

public interface ConsoleSink {
   void logMessage(@NonNull MessageLevel var1, @NonNull String var2, boolean var3, double var4);
}
