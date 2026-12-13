package net.fabricmc.fabric.api.client.model.loading.v1;

import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModel.BakingContext;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.joml.Matrix4fc;

public final class ModelModifier {
   public static final Identifier OVERRIDE_PHASE = Identifier.fromNamespaceAndPath("fabric", "override");
   public static final Identifier DEFAULT_PHASE = Event.DEFAULT_PHASE;
   public static final Identifier WRAP_PHASE = Identifier.fromNamespaceAndPath("fabric", "wrap");
   public static final Identifier WRAP_LAST_PHASE = Identifier.fromNamespaceAndPath("fabric", "wrap_last");

   private ModelModifier() {
   }

   @FunctionalInterface
   public interface AfterBakeBlock {
      BlockStateModel modifyModelAfterBake(BlockStateModel var1, ModelModifier.AfterBakeBlock.Context var2);

      @NonExtendable
      interface Context {
         BlockState state();

         UnbakedRoot sourceModel();

         ModelBaker baker();
      }
   }

   @FunctionalInterface
   public interface AfterBakeItem {
      ItemModel modifyModelAfterBake(ItemModel var1, ModelModifier.AfterBakeItem.Context var2);

      @NonExtendable
      interface Context {
         Identifier itemId();

         Unbaked sourceModel();

         BakingContext bakingContext();

         Matrix4fc transformation();
      }
   }

   @FunctionalInterface
   public interface BeforeBakeBlock {
      UnbakedRoot modifyModelBeforeBake(UnbakedRoot var1, ModelModifier.BeforeBakeBlock.Context var2);

      @NonExtendable
      interface Context {
         BlockState state();

         ModelBaker baker();
      }
   }

   @FunctionalInterface
   public interface BeforeBakeItem {
      Unbaked modifyModelBeforeBake(Unbaked var1, ModelModifier.BeforeBakeItem.Context var2);

      @NonExtendable
      interface Context {
         Identifier itemId();

         BakingContext bakingContext();

         Matrix4fc transformation();
      }
   }

   @FunctionalInterface
   public interface OnLoad {
      UnbakedModel modifyModelOnLoad(UnbakedModel var1, ModelModifier.OnLoad.Context var2);

      @NonExtendable
      interface Context {
         Identifier id();
      }
   }

   @FunctionalInterface
   public interface OnLoadBlock {
      UnbakedRoot modifyModelOnLoad(UnbakedRoot var1, ModelModifier.OnLoadBlock.Context var2);

      @NonExtendable
      interface Context {
         BlockState state();
      }
   }
}
