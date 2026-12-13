package fuzs.forgeconfigapiport.impl.services;

public interface CommonAbstractions {
   CommonAbstractions INSTANCE = ServiceProviderLoader.load(CommonAbstractions.class);

   boolean isDevelopmentEnvironment();

   default boolean isDevelopmentEnvironment(String modId) {
      return !this.isDevelopmentEnvironment() ? false : Boolean.getBoolean(modId + ".isDevelopmentEnvironment");
   }
}
