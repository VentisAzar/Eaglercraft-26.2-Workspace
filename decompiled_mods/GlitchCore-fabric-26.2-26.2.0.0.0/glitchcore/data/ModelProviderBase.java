package glitchcore.data;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ClientItem.Properties;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public abstract class ModelProviderBase implements DataProvider {
   private final PathProvider blockStatePathProvider;
   private final PathProvider itemInfoPathProvider;
   private final PathProvider modelPathProvider;
   private final String modId;
   private final boolean autogenBlockItemInfos;

   public ModelProviderBase(PackOutput output, String modId, boolean autogenBlockItemInfos) {
      this.blockStatePathProvider = output.createPathProvider(Target.RESOURCE_PACK, "blockstates");
      this.itemInfoPathProvider = output.createPathProvider(Target.RESOURCE_PACK, "items");
      this.modelPathProvider = output.createPathProvider(Target.RESOURCE_PACK, "models");
      this.modId = modId;
      this.autogenBlockItemInfos = autogenBlockItemInfos;
   }

   public ModelProviderBase(PackOutput output, String modId) {
      this(output, modId, true);
   }

   protected abstract BlockModelGenerators createBlockModelGenerators(
      Consumer<BlockModelDefinitionGenerator> var1, ItemModelOutput var2, BiConsumer<Identifier, ModelInstance> var3
   );

   protected abstract ItemModelGenerators createItemModelGenerators(ItemModelOutput var1, BiConsumer<Identifier, ModelInstance> var2);

   public CompletableFuture<?> run(CachedOutput output) {
      ModelProviderBase.ItemInfoCollector itemInfoCollector = new ModelProviderBase.ItemInfoCollector();
      ModelProviderBase.BlockStateGeneratorCollector blockStateGeneratorCollector = new ModelProviderBase.BlockStateGeneratorCollector();
      ModelProviderBase.SimpleModelCollector simpleModelCollector = new ModelProviderBase.SimpleModelCollector();
      BlockModelGenerators blockModelGenerators = this.createBlockModelGenerators(blockStateGeneratorCollector, itemInfoCollector, simpleModelCollector);
      ItemModelGenerators itemModelGenerators = this.createItemModelGenerators(itemInfoCollector, simpleModelCollector);
      if (blockModelGenerators != null) {
         blockModelGenerators.run();
      }

      if (itemModelGenerators != null) {
         itemModelGenerators.run();
      }

      itemInfoCollector.finalizeAndValidate();
      return CompletableFuture.allOf(
         blockStateGeneratorCollector.save(output, this.blockStatePathProvider),
         simpleModelCollector.save(output, this.modelPathProvider),
         itemInfoCollector.save(output, this.itemInfoPathProvider)
      );
   }

   static <T> CompletableFuture<?> saveAll(CachedOutput output, Function<T, Path> p_386455_, Map<T, ? extends Supplier<JsonElement>> generators) {
      return DataProvider.saveAll(output, Supplier::get, p_386455_, generators);
   }

   public final String getName() {
      return "Model Definitions";
   }

   private boolean isModded(Reference<?> reference) {
      return reference.key().identifier().getNamespace().equals(this.modId);
   }

   static class BlockStateGeneratorCollector implements Consumer<BlockModelDefinitionGenerator> {
      private final Map<Block, BlockModelDefinitionGenerator> generators = new HashMap<>();

      public void accept(BlockModelDefinitionGenerator p_388748_) {
         Block block = p_388748_.block();
         BlockModelDefinitionGenerator blockstategenerator = this.generators.put(block, p_388748_);
         if (blockstategenerator != null) {
            throw new IllegalStateException("Duplicate blockstate definition for " + block);
         }
      }

      public CompletableFuture<?> save(CachedOutput cache, PathProvider pathProvider) {
         Map<Block, BlockStateModelDispatcher> definitions = Maps.transformValues(this.generators, BlockModelDefinitionGenerator::create);
         Function<Block, Path> pathGetter = block -> pathProvider.json(block.builtInRegistryHolder().key().identifier());
         return DataProvider.saveAll(cache, BlockStateModelDispatcher.CODEC, pathGetter, definitions);
      }
   }

   class ItemInfoCollector implements ItemModelOutput {
      private final Map<Item, ClientItem> itemInfos = new HashMap<>();
      private final Map<Item, Item> copies = new HashMap<>();

      public void accept(Item item, Unbaked unbaked, Properties properties) {
         this.register(item, new ClientItem(unbaked, properties));
      }

      public void register(Item p_388205_, ClientItem p_388233_) {
         ClientItem clientitem = this.itemInfos.put(p_388205_, p_388233_);
         if (clientitem != null) {
            throw new IllegalStateException("Duplicate item model definition for " + p_388205_);
         }
      }

      public void copy(Item p_386920_, Item p_386789_) {
         this.copies.put(p_386789_, p_386920_);
      }

      public void finalizeAndValidate() {
         if (ModelProviderBase.this.autogenBlockItemInfos) {
            BuiltInRegistries.ITEM.listElements().filter(ModelProviderBase.this::isModded).forEach(p_388426_ -> {
               if (!this.copies.containsKey(p_388426_) && p_388426_.value() instanceof BlockItem blockitem && !this.itemInfos.containsKey(blockitem)) {
                  Identifier Identifier = ModelLocationUtils.getModelLocation(blockitem.getBlock());
                  this.accept(blockitem, ItemModelUtils.plainModel(Identifier));
               }
            });
         }

         this.copies.forEach((p_386494_, p_386575_) -> {
            ClientItem clientitem = this.itemInfos.get(p_386575_);
            if (clientitem == null) {
               throw new IllegalStateException("Missing donor: " + p_386575_ + " -> " + p_386494_);
            }

            this.register(p_386494_, clientitem);
         });
      }

      public CompletableFuture<?> save(CachedOutput output, PathProvider pathProvider) {
         return DataProvider.saveAll(
            output, ClientItem.CODEC, p_388594_ -> pathProvider.json(p_388594_.builtInRegistryHolder().key().identifier()), this.itemInfos
         );
      }
   }

   static class SimpleModelCollector implements BiConsumer<Identifier, ModelInstance> {
      private final Map<Identifier, ModelInstance> models = new HashMap<>();

      public void accept(Identifier location, ModelInstance instance) {
         Supplier<JsonElement> supplier = (Supplier<JsonElement>)this.models.put(location, instance);
         if (supplier != null) {
            throw new IllegalStateException("Duplicate model definition for " + location);
         }
      }

      public CompletableFuture<?> save(CachedOutput output, PathProvider pathProvider) {
         return ModelProviderBase.saveAll(output, pathProvider::json, this.models);
      }
   }
}
