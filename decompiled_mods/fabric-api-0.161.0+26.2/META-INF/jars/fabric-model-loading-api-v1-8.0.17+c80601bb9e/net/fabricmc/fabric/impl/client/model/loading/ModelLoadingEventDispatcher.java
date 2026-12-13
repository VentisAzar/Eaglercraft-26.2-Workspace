package net.fabricmc.fabric.impl.client.model.loading;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.model.loading.v1.BlockStateResolver;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModel.BakingContext;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.BlockStateModelLoader.LoadedModels;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4fc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModelLoadingEventDispatcher {
   private static final Logger LOGGER = LoggerFactory.getLogger(ModelLoadingEventDispatcher.class);
   public static final ThreadLocal<ModelLoadingEventDispatcher> CURRENT = new ThreadLocal<>();
   private final ModelLoadingPluginContextImpl pluginContext;
   private final ModelLoadingEventDispatcher.BlockStateResolverContext blockStateResolverContext = new ModelLoadingEventDispatcher.BlockStateResolverContext();
   private final ModelLoadingEventDispatcher.OnLoadModifierContext onLoadModifierContext = new ModelLoadingEventDispatcher.OnLoadModifierContext();
   private final ModelLoadingEventDispatcher.OnLoadBlockModifierContext onLoadBlockModifierContext = new ModelLoadingEventDispatcher.OnLoadBlockModifierContext();

   public ModelLoadingEventDispatcher(List<ModelLoadingPlugin> plugins) {
      this.pluginContext = new ModelLoadingPluginContextImpl();

      for (ModelLoadingPlugin plugin : plugins) {
         try {
            plugin.initialize(this.pluginContext);
         } catch (Exception exception) {
            LOGGER.error("Failed to initialize model loading plugin", exception);
         }
      }
   }

   public Map<ExtraModelKey<?>, UnbakedExtraModel<?>> getExtraModels() {
      return this.pluginContext.extraModels;
   }

   public Map<Identifier, UnbakedModel> modifyModelsOnLoad(Map<Identifier, UnbakedModel> models) {
      if (!(models instanceof HashMap)) {
         models = new HashMap<>(models);
      }

      models.replaceAll(this::modifyModelOnLoad);
      return models;
   }

   private UnbakedModel modifyModelOnLoad(Identifier id, UnbakedModel model) {
      this.onLoadModifierContext.prepare(id);
      return ((ModelModifier.OnLoad)this.pluginContext.modifyModelOnLoad().invoker()).modifyModelOnLoad(model, this.onLoadModifierContext);
   }

   public LoadedModels modifyBlockModelsOnLoad(LoadedModels models) {
      Map<BlockState, UnbakedRoot> map = models.models();
      if (!(map instanceof HashMap)) {
         map = new HashMap<>(map);
         models = new LoadedModels(map);
      }

      this.putResolvedBlockStates(map);
      map.replaceAll(this::modifyBlockModelOnLoad);
      return models;
   }

   private void putResolvedBlockStates(Map<BlockState, UnbakedRoot> map) {
      this.pluginContext.blockStateResolvers.forEach((block, resolver) -> this.resolveBlockStates(resolver, block, map::put));
   }

   private void resolveBlockStates(BlockStateResolver resolver, Block block, BiConsumer<BlockState, UnbakedRoot> output) {
      ModelLoadingEventDispatcher.BlockStateResolverContext context = this.blockStateResolverContext;
      context.prepare(block);
      Reference2ReferenceMap<BlockState, UnbakedRoot> resolvedModels = context.models;
      ImmutableList<BlockState> allStates = block.getStateDefinition().getPossibleStates();
      boolean thrown = false;

      try {
         resolver.resolveBlockStates(context);
      } catch (Exception e) {
         LOGGER.error("Failed to resolve block state models for block {}. Using missing model for all states.", block, e);
         thrown = true;
      }

      if (!thrown) {
         if (resolvedModels.size() == allStates.size()) {
            resolvedModels.forEach(output);
         } else {
            UnmodifiableIterator e = allStates.iterator();

            while (e.hasNext()) {
               BlockState state = (BlockState)e.next();
               UnbakedRoot model = (UnbakedRoot)resolvedModels.get(state);
               if (model == null) {
                  LOGGER.error("Block state resolver did not provide a model for state {} in block {}. Using missing model.", state, block);
               } else {
                  output.accept(state, model);
               }
            }
         }
      }

      resolvedModels.clear();
   }

   private UnbakedRoot modifyBlockModelOnLoad(BlockState state, UnbakedRoot model) {
      this.onLoadBlockModifierContext.prepare(state);
      return ((ModelModifier.OnLoadBlock)this.pluginContext.modifyBlockModelOnLoad().invoker()).modifyModelOnLoad(model, this.onLoadBlockModifierContext);
   }

   public BlockStateModel modifyBlockModel(UnbakedRoot unbakedModel, BlockState state, ModelBaker baker, Operation<BlockStateModel> bakeOperation) {
      ModelLoadingEventDispatcher.BakeBlockModifierContext modifierContext = new ModelLoadingEventDispatcher.BakeBlockModifierContext(state, baker);
      unbakedModel = ((ModelModifier.BeforeBakeBlock)this.pluginContext.modifyBlockModelBeforeBake().invoker())
         .modifyModelBeforeBake(unbakedModel, modifierContext);
      BlockStateModel model = (BlockStateModel)bakeOperation.call(new Object[]{unbakedModel, state, baker});
      modifierContext.prepareAfterBake(unbakedModel);
      return ((ModelModifier.AfterBakeBlock)this.pluginContext.modifyBlockModelAfterBake().invoker()).modifyModelAfterBake(model, modifierContext);
   }

   public ItemModel modifyItemModel(
      Unbaked unbakedModel, Identifier itemId, BakingContext bakeContext, Matrix4fc transformation, Operation<ItemModel> bakeOperation
   ) {
      ModelLoadingEventDispatcher.BakeItemModifierContext modifierContext = new ModelLoadingEventDispatcher.BakeItemModifierContext(
         itemId, bakeContext, transformation
      );
      unbakedModel = ((ModelModifier.BeforeBakeItem)this.pluginContext.modifyItemModelBeforeBake().invoker())
         .modifyModelBeforeBake(unbakedModel, modifierContext);
      ItemModel model = (ItemModel)bakeOperation.call(new Object[]{unbakedModel, bakeContext, transformation});
      modifierContext.prepareAfterBake(unbakedModel);
      return ((ModelModifier.AfterBakeItem)this.pluginContext.modifyItemModelAfterBake().invoker()).modifyModelAfterBake(model, modifierContext);
   }

   private static class BakeBlockModifierContext implements ModelModifier.BeforeBakeBlock.Context, ModelModifier.AfterBakeBlock.Context {
      private final BlockState state;
      private final ModelBaker baker;
      private UnbakedRoot sourceModel;

      private BakeBlockModifierContext(BlockState state, ModelBaker baker) {
         this.state = state;
         this.baker = baker;
      }

      private void prepareAfterBake(UnbakedRoot sourceModel) {
         this.sourceModel = sourceModel;
      }

      @Override
      public BlockState state() {
         return this.state;
      }

      @Override
      public ModelBaker baker() {
         return this.baker;
      }

      @Override
      public UnbakedRoot sourceModel() {
         return this.sourceModel;
      }
   }

   private static class BakeItemModifierContext implements ModelModifier.BeforeBakeItem.Context, ModelModifier.AfterBakeItem.Context {
      private final Identifier itemId;
      private final BakingContext bakeContext;
      private final Matrix4fc transformation;
      private Unbaked sourceModel;

      private BakeItemModifierContext(Identifier itemId, BakingContext bakeContext, Matrix4fc transformation) {
         this.itemId = itemId;
         this.bakeContext = bakeContext;
         this.transformation = transformation;
      }

      private void prepareAfterBake(Unbaked sourceModel) {
         this.sourceModel = sourceModel;
      }

      @Override
      public Identifier itemId() {
         return this.itemId;
      }

      @Override
      public BakingContext bakingContext() {
         return this.bakeContext;
      }

      @Override
      public Matrix4fc transformation() {
         return this.transformation;
      }

      @Override
      public Unbaked sourceModel() {
         return this.sourceModel;
      }
   }

   private static class BlockStateResolverContext implements BlockStateResolver.Context {
      private Block block;
      private final Reference2ReferenceMap<BlockState, UnbakedRoot> models = new Reference2ReferenceOpenHashMap();

      private void prepare(Block block) {
         this.block = block;
         this.models.clear();
      }

      @Override
      public Block block() {
         return this.block;
      }

      @Override
      public void setModel(BlockState state, UnbakedRoot model) {
         Objects.requireNonNull(state, "state cannot be null");
         Objects.requireNonNull(model, "model cannot be null");
         if (!state.is(this.block)) {
            throw new IllegalArgumentException("Attempted to set model for state " + state + " on block " + this.block);
         }

         if (this.models.putIfAbsent(state, model) != null) {
            throw new IllegalStateException("Duplicate model for state " + state + " on block " + this.block);
         }
      }
   }

   private static class OnLoadBlockModifierContext implements ModelModifier.OnLoadBlock.Context {
      private BlockState state;

      private void prepare(BlockState state) {
         this.state = state;
      }

      @Override
      public BlockState state() {
         return this.state;
      }
   }

   private static class OnLoadModifierContext implements ModelModifier.OnLoad.Context {
      private Identifier id;

      private void prepare(Identifier id) {
         this.id = id;
      }

      @Override
      public Identifier id() {
         return this.id;
      }
   }
}
