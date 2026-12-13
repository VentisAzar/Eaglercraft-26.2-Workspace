package com.lion.nyctophobia;

import com.lion.nyctophobia.config.NyctophobiaConfig;
import com.lion.nyctophobia.config.OmegaConfig;
import com.lion.nyctophobia.init.NBiomes;
import com.lion.nyctophobia.init.NConfiguredFeatures;
import com.lion.nyctophobia.init.NFeatures;
import com.lion.nyctophobia.init.NPlacedFeatures;
import com.lion.nyctophobia.init.NStructures;
import com.lion.nyctophobia.init.NTrunkPlacer;
import com.lion.nyctophobia.util.NTags;
import com.lion.nyctophobia.world.biomes.NBiomeProvider;
import com.lion.nyctophobia.world.surfacerules.NSurfaceRules;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.SurfaceRuleManager.RuleCategory;

public class Nyctophobia {
   public static final String MOD_ID = "nyctophobia";
   public static final Logger LOGGER = LogManager.getLogger();
   public static final NyctophobiaConfig config = OmegaConfig.register(NyctophobiaConfig.class);

   public static void init() {
      NTrunkPlacer.init();
      NFeatures.init();
      NTags.init();
      NConfiguredFeatures.init();
      NPlacedFeatures.init();
      NBiomes.init();
      NStructures.registerStructureFeatures();
   }

   public static void onTerraBlenderInit() {
      Regions.register(
         new NBiomeProvider(Identifier.fromNamespaceAndPath("nyctophobia", "biome_provider"), config.biomeGeneration.get("nyctophobiaBiomeWeight"))
      );
      SurfaceRuleManager.addSurfaceRules(RuleCategory.OVERWORLD, "nyctophobia", NSurfaceRules::makeRules);
   }
}
