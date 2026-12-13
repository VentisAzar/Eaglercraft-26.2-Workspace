package dev.worldgen.abridged.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.abridged.Abridged;
import dev.worldgen.lithostitched.api.util.WeightedList;
import dev.worldgen.lithostitched.api.worldgen.placementcondition.PlacementCondition;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public record BridgeConfig(
   PlacementCondition condition,
   InclusiveRange<Integer> height,
   InclusiveRange<Integer> segments,
   Integer maxHeightDifference,
   int width,
   WeightedList<Identifier> base,
   BridgeConfig.EdgeTemplates edge,
   Holder<StructureProcessorList> processors,
   List<BridgeConfig.Extension> extensions
) {
   public static final ResourceKey<Registry<BridgeConfig>> KEY = ResourceKey.createRegistryKey(Abridged.id("bridge_config"));
   private static final Codec<WeightedList<Identifier>> TEMPLATES_CODEC = WeightedList.nonEmptyCodec(Identifier.CODEC);
   public static final Codec<BridgeConfig> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            PlacementCondition.CODEC.fieldOf("condition").forGetter(BridgeConfig::condition),
            InclusiveRange.codec(Codec.INT).fieldOf("height").forGetter(BridgeConfig::height),
            InclusiveRange.codec(Codec.intRange(2, 12)).fieldOf("segments").forGetter(BridgeConfig::segments),
            Codec.INT.fieldOf("max_height_difference").forGetter(BridgeConfig::maxHeightDifference),
            ExtraCodecs.POSITIVE_INT.fieldOf("width").orElse(5).forGetter(BridgeConfig::width),
            TEMPLATES_CODEC.fieldOf("base_template").forGetter(BridgeConfig::base),
            BridgeConfig.EdgeTemplates.CODEC.fieldOf("edge_template").forGetter(BridgeConfig::edge),
            StructureProcessorType.LIST_CODEC.fieldOf("processors").forGetter(BridgeConfig::processors),
            BridgeConfig.Extension.CODEC.listOf().fieldOf("extensions").forGetter(BridgeConfig::extensions)
         )
         .apply(instance, BridgeConfig::new)
   );

   public Identifier getProcessorId() {
      Optional<ResourceKey<StructureProcessorList>> key = this.processors.unwrapKey();
      return key.<Identifier>map(k -> k.identifier()).orElseGet(() -> Identifier.tryParse("minecraft:empty"));
   }

   public record EdgeTemplates(WeightedList<Identifier> negative, WeightedList<Identifier> positive) {
      private static final Codec<BridgeConfig.EdgeTemplates> SIMPLE_CODEC = BridgeConfig.TEMPLATES_CODEC
         .xmap(templates -> new BridgeConfig.EdgeTemplates(templates, templates), BridgeConfig.EdgeTemplates::negative);
      private static final Codec<BridgeConfig.EdgeTemplates> CODEC = Codec.withAlternative(
         RecordCodecBuilder.create(
            i -> i.group(
                  BridgeConfig.TEMPLATES_CODEC.fieldOf("negative").forGetter(BridgeConfig.EdgeTemplates::negative),
                  BridgeConfig.TEMPLATES_CODEC.fieldOf("positive").forGetter(BridgeConfig.EdgeTemplates::positive)
               )
               .apply(i, BridgeConfig.EdgeTemplates::new)
         ),
         SIMPLE_CODEC
      );
   }

   public record Extension(HolderSet<Block> blocks, BlockStateProvider extendedState) {
      public static final Codec<BridgeConfig.Extension> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("blocks").forGetter(BridgeConfig.Extension::blocks),
               BlockStateProvider.CODEC.fieldOf("extended_state").forGetter(BridgeConfig.Extension::extendedState)
            )
            .apply(instance, BridgeConfig.Extension::new)
      );
   }
}
