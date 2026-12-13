package net.fabricmc.fabric.api.client.model.loading.v1;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.client.model.loading.ModelLoadingPluginManager;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.UnmodifiableView;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@FunctionalInterface
public interface ModelLoadingPlugin {
   static void register(ModelLoadingPlugin plugin) {
      ModelLoadingPluginManager.registerPlugin(plugin);
   }

   static @UnmodifiableView List<ModelLoadingPlugin> getAll() {
      return ModelLoadingPluginManager.PLUGINS_VIEW;
   }

   void initialize(ModelLoadingPlugin.Context var1);

   @NonExtendable
   interface Context {
      void registerBlockStateResolver(Block var1, BlockStateResolver var2);

      <T> void addModel(ExtraModelKey<T> var1, UnbakedExtraModel<T> var2);

      Event<ModelModifier.OnLoad> modifyModelOnLoad();

      Event<ModelModifier.OnLoadBlock> modifyBlockModelOnLoad();

      Event<ModelModifier.BeforeBakeBlock> modifyBlockModelBeforeBake();

      Event<ModelModifier.AfterBakeBlock> modifyBlockModelAfterBake();

      Event<ModelModifier.BeforeBakeItem> modifyItemModelBeforeBake();

      Event<ModelModifier.AfterBakeItem> modifyItemModelAfterBake();
   }
}
