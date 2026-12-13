package net.caffeinemc.mods.sodium.client.services;

public interface FRAPIRegistrar {
   FRAPIRegistrar INSTANCE = Services.loadConditionalOr(FRAPIRegistrarProvider.class, () -> () -> {});

   static FRAPIRegistrar getInstance() {
      return INSTANCE;
   }

   void register();
}
