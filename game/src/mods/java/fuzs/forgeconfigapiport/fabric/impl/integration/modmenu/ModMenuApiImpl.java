package fuzs.forgeconfigapiport.fabric.impl.integration.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.impl.client.core.ConfigScreenFactoryRegistryImpl;
import fuzs.forgeconfigapiport.impl.services.CommonAbstractions;
import java.util.Map;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public final class ModMenuApiImpl implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return CommonAbstractions.INSTANCE.isDevelopmentEnvironment("forgeconfigapiport")
         ? screen -> new ConfigurationScreen("forgeconfigapiport", screen)
         : ModMenuApi.super.getModConfigScreenFactory();
   }

   public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      return ((ConfigScreenFactoryRegistryImpl)ConfigScreenFactoryRegistry.INSTANCE).getConfigScreenFactories(operator -> operator::apply);
   }
}
