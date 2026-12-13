package net.fabricmc.fabric.api.datagen.v1;

import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.DataProvider;
import net.minecraft.data.DataGenerator.Cached;
import net.minecraft.data.DataGenerator.PackGenerator;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class FabricDataGenerator extends Cached {
   private final ModContainer modContainer;
   private final boolean strictValidation;
   private final FabricPackOutput fabricOutput;
   private final CompletableFuture<Provider> registriesFuture;

   @Internal
   public FabricDataGenerator(Path output, ModContainer mod, boolean strictValidation, CompletableFuture<Provider> registriesFuture) {
      super(output, SharedConstants.getCurrentVersion(), true);
      this.modContainer = Objects.requireNonNull(mod);
      this.strictValidation = strictValidation;
      this.fabricOutput = new FabricPackOutput(mod, output, strictValidation);
      this.registriesFuture = registriesFuture;
   }

   public FabricDataGenerator.Pack createPack() {
      return new FabricDataGenerator.Pack(true, this.modContainer.getMetadata().getName(), this.fabricOutput);
   }

   public FabricDataGenerator.Pack createBuiltinResourcePack(Identifier id) {
      Path path = this.vanillaPackOutput.getOutputFolder().resolve("resourcepacks").resolve(id.getPath());
      return new FabricDataGenerator.Pack(true, id.toString(), new FabricPackOutput(this.modContainer, path, this.strictValidation));
   }

   public ModContainer getModContainer() {
      return this.modContainer;
   }

   public String getModId() {
      return this.getModContainer().getMetadata().getId();
   }

   public boolean isStrictValidationEnabled() {
      return this.strictValidation;
   }

   public CompletableFuture<Provider> getRegistries() {
      return this.registriesFuture;
   }

   @Deprecated
   public PackGenerator getVanillaPack(boolean shouldRun) {
      throw new UnsupportedOperationException();
   }

   @Deprecated
   public PackGenerator getBuiltinDatapack(boolean shouldRun, String packName) {
      throw new UnsupportedOperationException();
   }

   public final class Pack extends PackGenerator {
      private Pack(boolean shouldRun, String name, FabricPackOutput output) {
         super(FabricDataGenerator.this, shouldRun, name, output);
      }

      public <T extends DataProvider> T addProvider(FabricDataGenerator.Pack.Factory<T> factory) {
         return (T)super.addProvider(output -> factory.create((FabricPackOutput)output));
      }

      public <T extends DataProvider> T addProvider(FabricDataGenerator.Pack.RegistryDependentFactory<T> factory) {
         return (T)super.addProvider(output -> factory.create((FabricPackOutput)output, FabricDataGenerator.this.registriesFuture));
      }

      @FunctionalInterface
      public interface Factory<T extends DataProvider> {
         T create(FabricPackOutput var1);
      }

      @FunctionalInterface
      public interface RegistryDependentFactory<T extends DataProvider> {
         T create(FabricPackOutput var1, CompletableFuture<Provider> var2);
      }
   }
}
