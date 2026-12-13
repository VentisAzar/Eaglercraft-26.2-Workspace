package net.fabricmc.fabric.impl.resource.conditions.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.DefaultResourceConditionTypes;
import net.fabricmc.fabric.impl.resource.conditions.ResourceConditionsImpl;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.Nullable;

public record TagsPopulatedResourceCondition(Identifier registry, List<Identifier> tags) implements ResourceCondition {
   public static final MapCodec<TagsPopulatedResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Identifier.CODEC.fieldOf("registry").orElse(Registries.ITEM.identifier()).forGetter(TagsPopulatedResourceCondition::registry),
            Identifier.CODEC.listOf().fieldOf("values").forGetter(TagsPopulatedResourceCondition::tags)
         )
         .apply(instance, TagsPopulatedResourceCondition::new)
   );

   @SafeVarargs
   public <T> TagsPopulatedResourceCondition(Identifier registry, TagKey<T>... tags) {
      this(registry, Arrays.stream(tags).<Identifier>map(TagKey::location).toList());
   }

   @SafeVarargs
   public <T> TagsPopulatedResourceCondition(TagKey<T>... tags) {
      this(tags[0].registry().identifier(), Arrays.stream(tags).<Identifier>map(TagKey::location).toList());
   }

   @Override
   public ResourceConditionType<?> getType() {
      return DefaultResourceConditionTypes.TAGS_POPULATED;
   }

   @Override
   public boolean test(@Nullable RegistryInfoLookup registryInfo) {
      return ResourceConditionsImpl.tagsPopulated(registryInfo, this.registry(), this.tags());
   }
}
