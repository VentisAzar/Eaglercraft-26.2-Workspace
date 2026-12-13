package fuzs.forgeconfigapiport.fabric.api.v5;

import fuzs.forgeconfigapiport.fabric.impl.core.ConfigRegistryImpl;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;

public interface ConfigRegistry {
   ConfigRegistry INSTANCE = new ConfigRegistryImpl();

   void register(String var1, ModConfig.Type var2, IConfigSpec var3);

   void register(String var1, ModConfig.Type var2, IConfigSpec var3, String var4);

   void register(String var1, ModConfig.Type var2, net.minecraftforge.fml.config.IConfigSpec<?> var3);

   void register(String var1, ModConfig.Type var2, net.minecraftforge.fml.config.IConfigSpec<?> var3, String var4);
}
