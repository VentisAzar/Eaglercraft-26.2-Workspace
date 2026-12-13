package dev.isxander.controlify.contextual;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.utils.codec.CExtraCodecs;
import dev.isxander.controlify.utils.predicates.ClientEntityPredicate;
import dev.isxander.controlify.utils.predicates.ClientPredicateUtils;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

public sealed interface ContextualPredicate
   permits ContextualPredicate.Compound,
   ContextualPredicate.Fact,
   ContextualPredicate.Item,
   ContextualPredicate.Block,
   ContextualPredicate.Entity,
   ContextualPredicate.Static {
   Codec<ContextualPredicate> CODEC = Codec.recursive(
      "ContextualPredicate",
      self -> {
         Codec<ContextualPredicate.Compound> compoundCodec = ContextualPredicate.Compound.createCodec(self);
         return CExtraCodecs.fuzzy(
            List.of(
               ContextualPredicate.Fact.CODEC,
               ContextualPredicate.Item.CODEC,
               ContextualPredicate.Block.CODEC,
               ContextualPredicate.Entity.CODEC,
               compoundCodec,
               ContextualPredicate.Static.CODEC
            ),
            predicate -> {
               return switch (predicate) {
                  case ContextualPredicate.Fact var4 -> ContextualPredicate.Fact.CODEC;
                  case ContextualPredicate.Item var5 -> ContextualPredicate.Item.CODEC;
                  case ContextualPredicate.Block var6 -> ContextualPredicate.Block.CODEC;
                  case ContextualPredicate.Entity var7 -> ContextualPredicate.Entity.CODEC;
                  case ContextualPredicate.Compound var8 -> compoundCodec;
                  case ContextualPredicate.Static var9 -> ContextualPredicate.Static.CODEC;
                  default -> throw new MatchException(null, null);
               };
            }
         );
      }
   );

   Set<Identifier> factDependencies();

   boolean matches(ContextualState state);

   record Block(Identifier slot, BlockPredicate block) implements ContextualPredicate {
      private static final Codec<ContextualPredicate.Block> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Identifier.CODEC.fieldOf("slot").forGetter(ContextualPredicate.Block::slot),
               BlockPredicate.CODEC.fieldOf("block").forGetter(ContextualPredicate.Block::block)
            )
            .apply(instance, ContextualPredicate.Block::new)
      );

      @Override
      public boolean matches(ContextualState state) {
         BlockInWorld blockInWorld = state.blocks().get(this.slot());
         return blockInWorld == null ? false : this.block().matches(blockInWorld);
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Set.of();
      }
   }

   record Compound(Optional<Set<ContextualPredicate>> allOf, Optional<Set<ContextualPredicate>> noneOf, Optional<Set<ContextualPredicate>> anyOf)
      implements ContextualPredicate {
      private static Codec<ContextualPredicate.Compound> createCodec(Codec<ContextualPredicate> childCodec) {
         Codec<ContextualPredicate.Compound> codec = RecordCodecBuilder.create(
            instance -> instance.group(
                  CExtraCodecs.set(childCodec).optionalFieldOf("all_of").forGetter(ContextualPredicate.Compound::allOf),
                  CExtraCodecs.set(childCodec).optionalFieldOf("none_of").forGetter(ContextualPredicate.Compound::noneOf),
                  CExtraCodecs.set(childCodec).optionalFieldOf("any_of").forGetter(ContextualPredicate.Compound::anyOf)
               )
               .apply(instance, ContextualPredicate.Compound::new)
         );
         return codec.validate(
            compound -> compound.allOf.isEmpty() && compound.noneOf.isEmpty() && compound.anyOf.isEmpty()
               ? DataResult.error(() -> "Compound predicate must define at least one selector: 'all_of', 'none_of', 'any_of'")
               : DataResult.success(compound)
         );
      }

      @Override
      public boolean matches(ContextualState state) {
         if (this.allOf.isPresent() && !this.allOf.get().stream().allMatch(predicate -> predicate.matches(state))) {
            return false;
         } else {
            return this.noneOf.isPresent() && this.noneOf.get().stream().anyMatch(predicate -> predicate.matches(state))
               ? false
               : !this.anyOf.isPresent() || !this.anyOf.get().stream().noneMatch(predicate -> predicate.matches(state));
         }
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Stream.concat(Stream.concat(this.allOf.stream(), this.noneOf.stream()), this.anyOf.stream())
            .flatMap(Collection::stream)
            .flatMap(predicate -> predicate.factDependencies().stream())
            .collect(Collectors.toUnmodifiableSet());
      }
   }

   record Entity(Identifier slot, ClientEntityPredicate entity) implements ContextualPredicate {
      private static final Codec<ContextualPredicate.Entity> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Identifier.CODEC.fieldOf("slot").forGetter(ContextualPredicate.Entity::slot),
               ClientEntityPredicate.CODEC.fieldOf("entity").forGetter(ContextualPredicate.Entity::entity)
            )
            .apply(instance, ContextualPredicate.Entity::new)
      );

      @Override
      public boolean matches(ContextualState state) {
         net.minecraft.world.entity.Entity entityInWorld = state.entities().get(this.slot());
         return entityInWorld == null ? false : this.entity().matches(Minecraft.getInstance().player, entityInWorld);
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Set.of();
      }
   }

   record Fact(Identifier fact) implements ContextualPredicate {
      private static final Codec<ContextualPredicate.Fact> FULL_CODEC = RecordCodecBuilder.create(
         instance -> instance.group(Identifier.CODEC.fieldOf("fact").forGetter(ContextualPredicate.Fact::fact)).apply(instance, ContextualPredicate.Fact::new)
      );
      private static final Codec<ContextualPredicate.Fact> COMPACT_CODEC = Identifier.CODEC.xmap(ContextualPredicate.Fact::new, ContextualPredicate.Fact::fact);
      private static final Codec<ContextualPredicate.Fact> CODEC = FULL_CODEC.withAlternative(COMPACT_CODEC);

      @Override
      public boolean matches(ContextualState state) {
         return state.facts().getOrDefault(this.fact(), false);
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Set.of(this.fact());
      }
   }

   record Item(Identifier slot, ItemPredicate item) implements ContextualPredicate {
      private static final Codec<ContextualPredicate.Item> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Identifier.CODEC.fieldOf("slot").forGetter(ContextualPredicate.Item::slot),
               ItemPredicate.CODEC.fieldOf("item").forGetter(ContextualPredicate.Item::item)
            )
            .apply(instance, ContextualPredicate.Item::new)
      );

      @Override
      public boolean matches(ContextualState state) {
         ItemInstance itemInstance = state.items().get(this.slot());
         return itemInstance == null ? false : ClientPredicateUtils.matches(this.item(), itemInstance);
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Set.of();
      }
   }

   record Static(boolean value) implements ContextualPredicate {
      private static final Codec<ContextualPredicate.Static> CODEC = Codec.BOOL.xmap(ContextualPredicate.Static::new, ContextualPredicate.Static::value);

      @Override
      public boolean matches(ContextualState state) {
         return this.value();
      }

      @Override
      public Set<Identifier> factDependencies() {
         return Set.of();
      }
   }
}
