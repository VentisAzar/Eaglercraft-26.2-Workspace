package biomesoplenty.worldgen.feature.configurations;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

public class BOPTreeConfiguration extends TreeConfiguration {
   public static final Codec<BOPTreeConfiguration> CODEC = RecordCodecBuilder.create(
      builder -> builder.group(
            BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(instance -> instance.trunkProvider),
            BlockStateProvider.CODEC.fieldOf("foliage_provider").forGetter(instance -> instance.foliageProvider),
            BlockStateProvider.CODEC.fieldOf("vine_provider").forGetter(instance -> instance.vineProvider),
            BlockStateProvider.CODEC.fieldOf("hanging_provider").forGetter(instance -> instance.hangingProvider),
            BlockStateProvider.CODEC.fieldOf("trunk_fruit_provider").forGetter(instance -> instance.trunkFruitProvider),
            BlockStateProvider.CODEC.fieldOf("alt_foliage_provider").forGetter(instance -> instance.altFoliageProvider),
            Codec.INT.fieldOf("min_height").forGetter(instance -> instance.minHeight),
            Codec.INT.fieldOf("max_height").forGetter(instance -> instance.maxHeight),
            TreeDecorator.CODEC.listOf().fieldOf("decorators").forGetter(instance -> instance.decorators)
         )
         .apply(builder, BOPTreeConfiguration::new)
   );
   public final BlockStateProvider vineProvider;
   public final BlockStateProvider hangingProvider;
   public final BlockStateProvider trunkFruitProvider;
   public final BlockStateProvider altFoliageProvider;
   public final int minHeight;
   public final int maxHeight;

   protected BOPTreeConfiguration(
      BlockStateProvider trunkProvider,
      BlockStateProvider foliageProvider,
      BlockStateProvider vineProvider,
      BlockStateProvider hangingProvider,
      BlockStateProvider trunkFruitProvider,
      BlockStateProvider altFoliageProvider,
      int minHeight,
      int maxHeight,
      List<TreeDecorator> decorators
   ) {
      super(trunkProvider, null, foliageProvider, null, null, null, decorators, false, null);
      this.vineProvider = vineProvider;
      this.hangingProvider = hangingProvider;
      this.trunkFruitProvider = trunkFruitProvider;
      this.altFoliageProvider = altFoliageProvider;
      this.minHeight = minHeight;
      this.maxHeight = maxHeight;
   }

   public static class Builder<T extends BOPTreeConfiguration.Builder> {
      protected BlockStateProvider trunkProvider = BlockStateProvider.simple(Blocks.OAK_LOG.defaultBlockState());
      protected BlockStateProvider foliageProvider = BlockStateProvider.simple(Blocks.OAK_LEAVES.defaultBlockState());
      protected BlockStateProvider vineProvider = BlockStateProvider.simple(Blocks.AIR.defaultBlockState());
      protected BlockStateProvider hangingProvider = BlockStateProvider.simple(Blocks.AIR.defaultBlockState());
      protected BlockStateProvider trunkFruitProvider = BlockStateProvider.simple(Blocks.AIR.defaultBlockState());
      protected BlockStateProvider altFoliageProvider = BlockStateProvider.simple(Blocks.AIR.defaultBlockState());
      protected List<TreeDecorator> decorators;
      protected int minHeight = 4;
      protected int maxHeight = 7;

      public Builder() {
         this.decorators = Lists.newArrayList();
      }

      public T trunk(BlockStateProvider provider) {
         this.trunkProvider = provider;
         return (T)this;
      }

      public T foliage(BlockStateProvider provider) {
         this.foliageProvider = provider;
         return (T)this;
      }

      public T vine(BlockStateProvider provider) {
         this.vineProvider = provider;
         return (T)this;
      }

      public T hanging(BlockStateProvider provider) {
         this.hangingProvider = provider;
         return (T)this;
      }

      public T trunkFruit(BlockStateProvider provider) {
         this.trunkFruitProvider = provider;
         return (T)this;
      }

      public T altFoliage(BlockStateProvider a) {
         this.altFoliageProvider = a;
         return (T)this;
      }

      public T minHeight(int a) {
         this.minHeight = a;
         return (T)this;
      }

      public T maxHeight(int a) {
         this.maxHeight = a;
         return (T)this;
      }

      public T decorator(TreeDecorator decorator) {
         this.decorators.add(decorator);
         return (T)this;
      }

      public BOPTreeConfiguration build() {
         return new BOPTreeConfiguration(
            this.trunkProvider,
            this.foliageProvider,
            this.vineProvider,
            this.hangingProvider,
            this.trunkFruitProvider,
            this.altFoliageProvider,
            this.minHeight,
            this.maxHeight,
            this.decorators
         );
      }
   }
}
