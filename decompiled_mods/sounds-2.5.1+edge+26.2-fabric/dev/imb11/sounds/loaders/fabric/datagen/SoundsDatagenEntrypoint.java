package dev.imb11.sounds.loaders.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator.Pack;

public class SoundsDatagenEntrypoint implements DataGeneratorEntrypoint {
   public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
      Pack pack = fabricDataGenerator.createPack();
      pack.addProvider(DynamicItemSounds::new);
      pack.addProvider(DynamicScreenSounds::new);
      pack.addProvider(DynamicTagPairs::new);
   }
}
