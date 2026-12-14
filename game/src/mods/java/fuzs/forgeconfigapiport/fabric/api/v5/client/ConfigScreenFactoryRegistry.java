package fuzs.forgeconfigapiport.fabric.api.v5.client;

import fuzs.forgeconfigapiport.fabric.impl.client.core.ConfigScreenFactoryRegistryImpl;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.Screen;

public interface ConfigScreenFactoryRegistry {
   ConfigScreenFactoryRegistry INSTANCE = new ConfigScreenFactoryRegistryImpl();

   void register(String var1, BiFunction<String, Screen, Screen> var2);
}
