package com.seibel.distanthorizons.core.render;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiRenderPass;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiCustomRenderRegister;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.api.internal.rendering.DhRenderState;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.level.IDhClientLevel;
import com.seibel.distanthorizons.core.util.RenderUtil;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.world.IDhClientWorld;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.ILightMapWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IOptifineAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.DependencyInjection.OverrideInjector;

public class RenderParam extends DhApiRenderParam {
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final IOptifineAccessor OPTIFINE_ACCESSOR = ModAccessorInjector.INSTANCE.get(IOptifineAccessor.class);
   public final DhApiRenderParam apiCopy = new DhApiRenderParam();
   public IDhClientWorld dhClientWorld;
   public IDhClientLevel dhClientLevel;
   public IClientLevelWrapper clientLevelWrapper;
   public ILightMapWrapper lightmap;
   public RenderBufferHandler renderBufferHandler;
   public IDhApiCustomRenderRegister genericRegister;
   public DhVec3d exactCameraPosition;
   public IProfilerWrapper profiler;
   public boolean hasBeenValidated = false;

   public void update(EDhApiRenderPass renderPass, DhRenderState renderState) {
      AbstractDhApiRenderDefinition renderDefinition = OverrideInjector.INSTANCE.get(AbstractDhApiRenderDefinition.class);
      RenderUtil.setDhProjectionMatrix(this.dhProjectionMatrix, renderState.mcProjectionMatrix, renderDefinition);
      this.dhModelViewMatrix.set(renderState.mcModelViewMatrix);
      super.update(
         renderPass,
         renderDefinition,
         renderState.partialTickTime,
         RenderUtil.getNearClipPlaneInBlocks(),
         RenderUtil.getFarClipPlaneDistanceInBlocks(),
         renderState.mcProjectionMatrix,
         renderState.mcModelViewMatrix,
         this.dhProjectionMatrix,
         this.dhModelViewMatrix,
         renderState.clientLevelWrapper.getMinHeight(),
         renderState.clientLevelWrapper,
         renderState.vanillaFogEnabled
      );
      this.clientLevelWrapper = renderState.clientLevelWrapper;
      this.dhClientWorld = SharedApi.tryGetDhClientWorld();
      if (this.dhClientWorld != null) {
         this.dhClientLevel = this.dhClientWorld.getOrLoadClientLevel(this.clientLevelWrapper);
         if (this.dhClientLevel != null) {
            this.renderBufferHandler = this.dhClientLevel.getRenderBufferHandler();
            this.genericRegister = this.dhClientLevel.getGenericRendererRegister();
         }
      }

      this.lightmap = MC_RENDER.getLightmapWrapper(this.clientLevelWrapper);
      if (MC_CLIENT.playerExists()) {
         this.exactCameraPosition = MC_RENDER.getCameraExactPosition();
      }

      this.profiler = MC_CLIENT.getProfiler();
      this.apiCopy.update(this);
   }

   @Override
   public void clearLevelReferences() {
      super.clearLevelReferences();
      this.apiCopy.clearLevelReferences();
      this.dhClientWorld = null;
      this.dhClientLevel = null;
      this.clientLevelWrapper = null;
      this.lightmap = null;
      this.renderBufferHandler = null;
      this.genericRegister = null;
   }

   public String getValidationErrorMessage() {
      this.hasBeenValidated = true;
      if (!MC_CLIENT.playerExists()) {
         return "No Player Exists";
      } else if (this.dhClientWorld == null) {
         return "No DH Client World Loaded";
      } else if (this.dhClientLevel == null) {
         return "No DH Client Level Loaded";
      } else if (this.clientLevelWrapper == null) {
         return "No Client Level Wrapper Loaded";
      } else if (this.lightmap == null) {
         return "No Lightmap Loaded";
      } else if (this.renderBufferHandler == null) {
         return "No RenderBufferHandler Present";
      } else if (this.genericRegister == null) {
         return "No Generic Render Register Present";
      } else if (this.renderDefinition == null) {
         return "No Render Definition Present";
      } else if (this.dhModelViewMatrix.equals(DhMat4f.EMPTY)) {
         return "No DH MVM Matrix Given";
      } else if (this.mcModelViewMatrix.equals(DhMat4f.EMPTY)) {
         return "No MC MVM Matrix Given";
      } else {
         return OPTIFINE_ACCESSOR != null && MC_RENDER.getTargetFramebuffer() == -1 ? "Optifine Target Frame Buffer not set" : null;
      }
   }
}
