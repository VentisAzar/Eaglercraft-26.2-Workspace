package dev.architectury.core.fluid.fabric;

import dev.architectury.core.fluid.ArchitecturyFluidAttributes;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel.Unbaked;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

public class ArchitecturyFlowingFluidImpl {
   private static final Map<Fluid, ArchitecturyFluidAttributes> ATTRIBUTES = new ConcurrentHashMap<>();

   public static void addFabricFluidAttributes(FlowingFluid fluid, ArchitecturyFluidAttributes attributes) {
      ATTRIBUTES.put(fluid, attributes);
      FluidVariantAttributes.register(fluid, new ArchitecturyFluidAttributesFabric(attributes));
      EnvExecutor.runInEnv(Env.CLIENT, () -> () -> ArchitecturyFlowingFluidImpl.Client.run(fluid, attributes));
   }

   public static ArchitecturyFluidAttributes getAttributes(Fluid fluid) {
      return ATTRIBUTES.get(fluid);
   }

   private static class Client {
      private static void run(FlowingFluid fluid, ArchitecturyFluidAttributes attributes) {
         FluidVariantRendering.register(fluid, new ArchitecturyFluidRenderingFabric(attributes));
         FluidRenderingRegistry.register(fluid, createModel(attributes), new ArchitecturyFluidRenderingFabric(attributes));
      }

      private static Unbaked createModel(ArchitecturyFluidAttributes attributes) {
         Identifier overlayTexture = attributes.getOverlayTexture();
         BlockTintSource tintSource = state -> attributes.getColor();
         return new Unbaked(
            new Material(attributes.getSourceTexture()),
            new Material(attributes.getFlowingTexture()),
            new Material(overlayTexture != null ? overlayTexture : attributes.getFlowingTexture()),
            tintSource
         );
      }
   }
}
