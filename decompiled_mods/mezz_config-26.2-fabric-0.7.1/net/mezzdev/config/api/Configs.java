package net.mezzdev.config.api;

import java.util.Collection;
import java.util.Iterator;
import java.util.ServiceLoader;
import net.mezzdev.config.api.schema.IConfigSchema;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class Configs {
   private Configs() {
   }

   public static IConfigRegistration forMod(String modId) {
      return Configs.ProviderHolder.PROVIDER.createRegistration(modId);
   }

   public static @Unmodifiable Collection<? extends IConfigSchema> getSchemas() {
      return Configs.ProviderHolder.PROVIDER.getSchemas();
   }

   @Internal
   public interface IConfigProvider {
      IConfigRegistration createRegistration(String var1);

      Collection<? extends IConfigSchema> getSchemas();
   }

   @Internal
   private static final class ProviderHolder {
      private static final Configs.IConfigProvider PROVIDER = loadProvider();

      private static Configs.IConfigProvider loadProvider() {
         Iterator<Configs.IConfigProvider> providers = ServiceLoader.load(Configs.IConfigProvider.class, Configs.class.getClassLoader()).iterator();
         if (!providers.hasNext()) {
            throw new IllegalStateException("MezzConfig runtime is not present.");
         } else {
            Configs.IConfigProvider provider = providers.next();
            if (providers.hasNext()) {
               throw new IllegalStateException("More than one MezzConfig runtime is present.");
            } else {
               return provider;
            }
         }
      }
   }
}
