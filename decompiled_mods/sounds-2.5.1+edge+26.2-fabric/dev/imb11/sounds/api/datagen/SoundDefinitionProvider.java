package dev.imb11.sounds.api.datagen;

import dev.imb11.sounds.api.SoundDefinition;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.NotNull;

public abstract class SoundDefinitionProvider<T> extends FabricCodecDataProvider<SoundDefinition<T>> {
   private final Registry<T> registry;

   protected SoundDefinitionProvider(FabricPackOutput dataOutput, CompletableFuture<Provider> registriesFuture, String outputFolder, Registry<T> registry) {
      super(dataOutput, registriesFuture, Target.RESOURCE_PACK, "sounds/" + outputFolder, SoundDefinition.getCodec(registry.key()));
      this.registry = registry;
   }

   public SoundDefinition.Builder<T> create(Identifier event) {
      return new SoundDefinition.Builder<>(event, this.registry);
   }

   public SoundDefinition.Builder<T> create(SoundEvent event) {
      return this.create(event.location());
   }

   public SoundDefinition.Builder<T> create(Holder<SoundEvent> event) {
      return this.create(((ResourceKey)event.unwrapKey().get()).identifier());
   }

   protected void configure(BiConsumer<Identifier, SoundDefinition<T>> provider, Provider lookup) {
      this.accept((s, tSoundDefinition) -> provider.accept(Identifier.parse(s), tSoundDefinition.build()));
   }

   public abstract void accept(BiConsumer<String, SoundDefinition.Builder<T>> var1);

   @NotNull
   public String getName() {
      return "SoundDefinition[" + this.registry.key().identifier() + "]Provider";
   }
}
