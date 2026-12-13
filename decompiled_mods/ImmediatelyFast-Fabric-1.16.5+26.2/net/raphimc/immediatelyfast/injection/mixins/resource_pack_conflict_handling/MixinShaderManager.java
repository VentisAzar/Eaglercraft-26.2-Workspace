package net.raphimc.immediatelyfast.injection.mixins.resource_pack_conflict_handling;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.ShaderManager.Configs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.feature.core.ImmediatelyFastResourcePackMetadata;
import net.raphimc.immediatelyfast.feature.resource_pack_conflict_handling.CoreShaderBlacklist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderManager.class)
public abstract class MixinShaderManager {
   @Inject(
      method = "apply(Lnet/minecraft/client/renderer/ShaderManager$Configs;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
      at = @At("RETURN")
   )
   private void checkForCoreShaderModifications(Configs preparations, ResourceManager manager, ProfilerFiller profiler, CallbackInfo ci) {
      PackResources resourcePackWhichBreaksFontAtlasResizing = null;
      PackResources resourcePackWhichBreaksMapAtlasGeneration = null;

      try {
         Set<PackResources> breakingResourcePacks = new HashSet<>();

         for (Identifier shaderIdentifier : CoreShaderBlacklist.getBlacklist()) {
            Identifier vertexShaderIdentifier = ShaderType.VERTEX.idConverter().idToFile(shaderIdentifier);
            PackResources vertexShaderResourcePack = manager.getResource(vertexShaderIdentifier).<PackResources>map(Resource::source).orElse(null);
            if (vertexShaderResourcePack != null && !vertexShaderResourcePack.equals(Minecraft.getInstance().getVanillaPackResources())) {
               breakingResourcePacks.add(vertexShaderResourcePack);
            }

            Identifier fragmentShaderIdentifier = ShaderType.FRAGMENT.idConverter().idToFile(shaderIdentifier);
            PackResources fragmentShaderResourcePack = manager.getResource(fragmentShaderIdentifier).<PackResources>map(Resource::source).orElse(null);
            if (fragmentShaderResourcePack != null && !fragmentShaderResourcePack.equals(Minecraft.getInstance().getVanillaPackResources())) {
               breakingResourcePacks.add(fragmentShaderResourcePack);
            }
         }

         for (PackResources resourcePack : breakingResourcePacks) {
            ImmediatelyFastResourcePackMetadata metadata = (ImmediatelyFastResourcePackMetadata)resourcePack.getMetadataSection(
               ImmediatelyFastResourcePackMetadata.SERIALIZER
            );
            if (metadata == null) {
               metadata = ImmediatelyFastResourcePackMetadata.DEFAULT;
            }

            if (!metadata.compatibleFeatures().contains("font_atlas_resizing")) {
               resourcePackWhichBreaksFontAtlasResizing = resourcePack;
            }

            if (metadata.incompatibleFeatures().contains("map_atlas_generation")) {
               resourcePackWhichBreaksMapAtlasGeneration = resourcePack;
            }
         }
      } catch (IOException e) {
         ImmediatelyFast.LOGGER.error("Failed to check for core shader modifications", e);
      }

      if (ImmediatelyFast.config.font_atlas_resizing) {
         if (resourcePackWhichBreaksFontAtlasResizing != null) {
            ImmediatelyFast.LOGGER
               .warn(
                  "Resource pack "
                     + resourcePackWhichBreaksFontAtlasResizing.packId()
                     + " is not compatible with font atlas resizing. Temporarily disabling font atlas resizing."
               );
            if (ImmediatelyFast.runtimeConfig.font_atlas_resizing) {
               ImmediatelyFast.runtimeConfig.font_atlas_resizing = false;
               this.immediatelyFast$reloadFontStorages();
            }
         } else if (!ImmediatelyFast.runtimeConfig.font_atlas_resizing) {
            ImmediatelyFast.LOGGER.info("Re-enabling font atlas resizing because no incompatible resource packs are loaded.");
            ImmediatelyFast.runtimeConfig.font_atlas_resizing = true;
            this.immediatelyFast$reloadFontStorages();
         }
      }

      if (ImmediatelyFast.config.map_atlas_generation) {
         if (resourcePackWhichBreaksMapAtlasGeneration != null) {
            ImmediatelyFast.LOGGER
               .warn(
                  "Resource pack "
                     + resourcePackWhichBreaksMapAtlasGeneration.packId()
                     + " is not compatible with map atlas generation. Temporarily disabling map atlas generation."
               );
            if (ImmediatelyFast.runtimeConfig.map_atlas_generation) {
               ImmediatelyFast.runtimeConfig.map_atlas_generation = false;
               this.immediatelyFast$reloadMapTextures();
            }
         } else if (!ImmediatelyFast.runtimeConfig.map_atlas_generation) {
            ImmediatelyFast.LOGGER.info("Re-enabling map atlas generation because no incompatible resource packs are loaded.");
            ImmediatelyFast.runtimeConfig.map_atlas_generation = true;
            this.immediatelyFast$reloadMapTextures();
         }
      }
   }

   @Unique
   private void immediatelyFast$reloadFontStorages() {
      Minecraft.getInstance().fontManager.updateOptions(Minecraft.getInstance().options);
   }

   @Unique
   private void immediatelyFast$reloadMapTextures() {
      Minecraft.getInstance().getMapTextureManager().resetData();
   }
}
