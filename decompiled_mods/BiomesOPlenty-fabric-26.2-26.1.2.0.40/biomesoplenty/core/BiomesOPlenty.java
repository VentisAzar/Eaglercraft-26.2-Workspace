package biomesoplenty.core;

import biomesoplenty.init.ModBiomes;
import biomesoplenty.init.ModBlockEntities;
import biomesoplenty.init.ModBlocks;
import biomesoplenty.init.ModClient;
import biomesoplenty.init.ModConfig;
import biomesoplenty.init.ModCreativeTab;
import biomesoplenty.init.ModEntities;
import biomesoplenty.init.ModFluids;
import biomesoplenty.init.ModItems;
import biomesoplenty.init.ModLegacy;
import biomesoplenty.init.ModParticles;
import biomesoplenty.init.ModSounds;
import biomesoplenty.init.ModTags;
import biomesoplenty.worldgen.carver.BOPWorldCarvers;
import biomesoplenty.worldgen.feature.BOPBaseFeatures;
import glitchcore.util.Environment;
import glitchcore.util.RegistryHelper;
import net.minecraft.core.registries.Registries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BiomesOPlenty {
   public static final String MOD_ID = "biomesoplenty";
   public static final Logger LOGGER = LogManager.getLogger("biomesoplenty");

   public static void init() {
      ModConfig.setup();
      ModBiomes.setup();
      ModTags.setup();
      addRegistrars();
      addHandlers();
      ModLegacy.setupBiomes();
   }

   private static void addRegistrars() {
      RegistryHelper regHelper = RegistryHelper.create();
      regHelper.addRegistrar(Registries.BLOCK, ModBlocks::setup);
      regHelper.addRegistrar(Registries.BLOCK_ENTITY_TYPE, ModBlockEntities::registerBlockEntities);
      regHelper.addRegistrar(Registries.FLUID, ModFluids::registerFluids);
      regHelper.addRegistrar(Registries.ITEM, ModItems::setup);
      regHelper.addRegistrar(Registries.FEATURE, BOPBaseFeatures::registerFeatures);
      regHelper.addRegistrar(Registries.CARVER, BOPWorldCarvers::registerCarvers);
      regHelper.addRegistrar(Registries.ENTITY_TYPE, ModEntities::registerEntities);
      regHelper.addRegistrar(Registries.CREATIVE_MODE_TAB, ModCreativeTab::registerCreativeTabs);
      regHelper.addRegistrar(Registries.PARTICLE_TYPE, ModParticles::registerParticles);
      regHelper.addRegistrar(Registries.SOUND_EVENT, ModSounds::registerSounds);
   }

   private static void addHandlers() {
      if (Environment.isClient()) {
         ModClient.addClientHandlers();
      }
   }

   public static void setupTerraBlender() {
      ModBiomes.setupTerraBlender();
   }
}
