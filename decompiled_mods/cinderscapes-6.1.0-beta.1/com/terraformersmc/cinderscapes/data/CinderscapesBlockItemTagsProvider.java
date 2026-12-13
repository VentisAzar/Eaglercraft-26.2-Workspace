package com.terraformersmc.cinderscapes.data;

import com.terraformersmc.cinderscapes.init.CinderscapesBlockItemIds;
import com.terraformersmc.cinderscapes.tag.CinderscapesBlockItemTags;
import java.util.function.Function;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.data.tags.BlockItemTagsProvider.CombinedAppender;
import net.minecraft.references.BlockItemId;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesBlockItemTagsProvider extends BlockItemTagsProvider {
   protected CinderscapesBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
      super(tagSupplier);
   }

   protected void run() {
      this.tag(BlockItemTags.FENCE_GATES)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_FENCE_GATE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_FENCE_GATE});
      this.tag(BlockItemTags.LOGS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_STEM});
      this.tag(BlockItemTags.PLANKS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_PLANKS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_PLANKS});
      this.tag(BlockItemTags.SLABS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.ROSE_QUARTZ_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOKY_QUARTZ_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_ROSE_QUARTZ_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_SMOKY_QUARTZ_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_SULFUR_QUARTZ_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_QUARTZ_SLAB});
      this.tag(BlockItemTags.SMALL_FLOWERS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.CRYSTINIUM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.PYRACINTH})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_TENDRILS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.TWILIGHT_TENDRILS});
      this.tag(BlockItemTags.STAIRS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.ROSE_QUARTZ_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOKY_QUARTZ_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_ROSE_QUARTZ_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_SMOKY_QUARTZ_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOOTH_SULFUR_QUARTZ_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_QUARTZ_STAIRS});
      this.tag(BlockItemTags.WART_BLOCKS).add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_WART_BLOCK});
      this.tag(BlockItemTags.WOODEN_BUTTONS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_BUTTON})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_BUTTON});
      this.tag(BlockItemTags.WOODEN_DOORS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_DOOR})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_DOOR});
      this.tag(BlockItemTags.WOODEN_FENCES)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_FENCE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_FENCE});
      this.tag(BlockItemTags.WOODEN_PRESSURE_PLATES)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_PRESSURE_PLATE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_PRESSURE_PLATE});
      this.tag(BlockItemTags.WOODEN_SHELVES)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_SHELF})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_SHELF});
      this.tag(BlockItemTags.WOODEN_SLABS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_SLAB})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_SLAB});
      this.tag(BlockItemTags.WOODEN_STAIRS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_STAIRS})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_STAIRS});
      this.tag(BlockItemTags.WOODEN_TRAPDOORS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_TRAPDOOR})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_TRAPDOOR});
      this.tag(CinderscapesBlockItemTags.ORES).add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_ORE});
      this.tag(CinderscapesBlockItemTags.ORES_IN_GROUND_NETHERRACK)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.ROSE_QUARTZ_ORE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOKY_QUARTZ_ORE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_QUARTZ_ORE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_ORE});
      this.tag(CinderscapesBlockItemTags.QUARTZ_ORES)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.ROSE_QUARTZ_ORE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SMOKY_QUARTZ_ORE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_QUARTZ_ORE});
      this.tag(CinderscapesBlockItemTags.STRIPPED_LOGS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_STEM});
      this.tag(CinderscapesBlockItemTags.STRIPPED_WOODS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_HYPHAE});
      this.tag(CinderscapesBlockItemTags.SULFURS_ORES).add(new BlockItemId[]{CinderscapesBlockItemIds.SULFUR_ORE});
      this.tag(CinderscapesBlockItemTags.SCORCHED_STEMS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.SCORCHED_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_SCORCHED_STEM});
      this.tag(CinderscapesBlockItemTags.UMBRAL_STEMS)
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.UMBRAL_STEM})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_HYPHAE})
         .add(new BlockItemId[]{CinderscapesBlockItemIds.STRIPPED_UMBRAL_STEM});
   }
}
