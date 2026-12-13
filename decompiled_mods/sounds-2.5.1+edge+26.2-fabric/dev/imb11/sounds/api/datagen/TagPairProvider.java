package dev.imb11.sounds.api.datagen;

import dev.imb11.sounds.api.config.TagPair;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.Identifier;

public abstract class TagPairProvider extends FabricCodecDataProvider<TagPair> {
   protected TagPairProvider(FabricPackOutput dataOutput, CompletableFuture<Provider> registriesFuture) {
      super(dataOutput, registriesFuture, Target.RESOURCE_PACK, "sounds/blocks", TagPair.CODEC);
   }

   protected void configure(BiConsumer<Identifier, TagPair> provider, Provider lookup) {
      this.accept((s, tTagPair) -> provider.accept(Identifier.parse(s), tTagPair.build()));
   }

   public abstract void accept(BiConsumer<String, TagPair.Builder> var1);

   public String getName() {
      return "TagPairProvider";
   }
}
