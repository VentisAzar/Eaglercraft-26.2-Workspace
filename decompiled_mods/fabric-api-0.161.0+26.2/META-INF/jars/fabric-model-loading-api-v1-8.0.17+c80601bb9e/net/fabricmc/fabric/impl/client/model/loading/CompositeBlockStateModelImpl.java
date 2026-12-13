package net.fabricmc.fabric.impl.client.model.loading;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CompositeBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel.Resolver;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

public class CompositeBlockStateModelImpl implements CompositeBlockStateModel {
   private final BlockStateModel[] models;
   private final @UnmodifiableView List<BlockStateModel> modelsView;
   private final @MaterialFlags int materialFlags;

   public CompositeBlockStateModelImpl(BlockStateModel[] models) {
      this.models = models;
      this.modelsView = Arrays.asList(models);
      int materialFlags = 0;

      for (BlockStateModel model : this.models) {
         materialFlags |= model.materialFlags();
      }

      this.materialFlags = materialFlags;
   }

   public static CompositeBlockStateModelImpl of(List<BlockStateModel> models) {
      if (models.isEmpty()) {
         throw new IllegalArgumentException("Models list must not be empty");
      }

      for (BlockStateModel model : models) {
         Objects.requireNonNull(model, "Model cannot be null");
      }

      return new CompositeBlockStateModelImpl(models.toArray(BlockStateModel[]::new));
   }

   @Override
   public @Unmodifiable List<BlockStateModel> models() {
      return this.modelsView;
   }

   public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
      long seed = random.nextLong();

      for (BlockStateModel model : this.models) {
         random.setSeed(seed);
         model.collectParts(random, parts);
      }
   }

   public void emitQuads(
      QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest
   ) {
      long seed = random.nextLong();

      for (BlockStateModel model : this.models) {
         random.setSeed(seed);
         model.emitQuads(emitter, level, pos, state, random, cullTest);
      }
   }

   public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      int count = this.models.length;
      long seed = random.nextLong();
      if (count == 1) {
         random.setSeed(seed);
         return this.models[0].createGeometryKey(level, pos, state, random);
      }

      List<Object> subkeys = new ArrayList<>(count);

      for (BlockStateModel submodel : this.models) {
         random.setSeed(seed);
         Object subkey = submodel.createGeometryKey(level, pos, state, random);
         if (subkey == null) {
            return null;
         }

         subkeys.add(subkey);
      }

      record Key(List<Object> subkeys) {
      }

      return new Key(subkeys);
   }

   public Baked particleMaterial() {
      return this.models[0].particleMaterial();
   }

   public Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return this.models[0].particleMaterial(level, pos, state);
   }

   public @MaterialFlags int materialFlags() {
      return this.materialFlags;
   }

   public record Unbaked(@Unmodifiable List<Unbaked> models) implements CompositeBlockStateModel.Unbaked {
      public static final MapCodec<CompositeBlockStateModelImpl.Unbaked> CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               ExtraCodecs.nonEmptyList(net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked.CODEC.listOf())
                  .fieldOf("models")
                  .forGetter(CompositeBlockStateModelImpl.Unbaked::models)
            )
            .apply(instance, CompositeBlockStateModelImpl.Unbaked::new)
      );

      public static CompositeBlockStateModelImpl.Unbaked of(List<net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked> models) {
         if (models.isEmpty()) {
            throw new IllegalArgumentException("Models list must not be empty");
         }

         for (net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked model : models) {
            Objects.requireNonNull(model, "Model cannot be null");
         }

         return new CompositeBlockStateModelImpl.Unbaked(List.copyOf(models));
      }

      @Override
      public MapCodec<CompositeBlockStateModelImpl.Unbaked> codec() {
         return CODEC;
      }

      public BlockStateModel bake(ModelBaker baker) {
         BlockStateModel[] bakedModels = new BlockStateModel[this.models.size()];

         for (int i = 0; i < this.models.size(); i++) {
            bakedModels[i] = this.models.get(i).bake(baker);
         }

         return new CompositeBlockStateModelImpl(bakedModels);
      }

      public void resolveDependencies(Resolver resolver) {
         this.models.forEach(model -> model.resolveDependencies(resolver));
      }
   }
}
