package com.seibel.distanthorizons.common.wrappers.minecraft;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.seibel.distanthorizons.api.enums.config.EDhApiDepthDirection;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.common.wrappers.misc.LightMapWrapper;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.jar.EPlatform;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.math.DhVec3f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.ILightMapWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IAngelicaAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IImmersivePortalsAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IOptifineAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IDimensionTypeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

public class MinecraftRenderWrapper implements IMinecraftRenderWrapper {
   public static final MinecraftRenderWrapper INSTANCE = new MinecraftRenderWrapper();
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final IOptifineAccessor OPTIFINE_ACCESSOR = ModAccessorInjector.INSTANCE.get(IOptifineAccessor.class);
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final Minecraft MC = Minecraft.getInstance();
   public ConcurrentHashMap<IDimensionTypeWrapper, LightMapWrapper> lightmapByDimensionType = new ConcurrentHashMap<>();
   public int finalLevelFrameBufferId = -1;
   public boolean colorTextureCastFailLogged = false;
   public boolean depthTextureCastFailLogged = false;
   private final boolean useSingleIbo = EPlatform.get() != EPlatform.MACOS;
   private static FogRenderer mcFogRenderer = null;
   private EDhApiRenderingApi renderApi = null;

   @Override
   public DhVec3f getLookAtVector() {
      Camera camera = MC.gameRenderer.mainCamera();
      return new DhVec3f(camera.forwardVector().x(), camera.forwardVector().y(), camera.forwardVector().z());
   }

   @Override
   public boolean playerHasBlindingEffect() {
      if (MC.player == null) {
         return false;
      } else {
         return MC.player.getActiveEffectsMap() == null
            ? false
            : MC.player.getActiveEffectsMap().get(MobEffects.BLINDNESS) != null || MC.player.getActiveEffectsMap().get(MobEffects.DARKNESS) != null;
      }
   }

   @Override
   public DhVec3d getCameraExactPosition() {
      if (MinecraftRenderWrapper.DelayedAccessors.IMMERSIVE_PORTALS != null && !RenderThreadTaskHandler.INSTANCE.isCurrentThread()) {
         DhVec3d cameraPos = MinecraftRenderWrapper.DelayedAccessors.IMMERSIVE_PORTALS.getActualCameraPos();
         if (cameraPos != null) {
            return cameraPos;
         }
      }

      Camera camera = MC.gameRenderer.mainCamera();
      Vec3 projectedView = camera.position();
      return new DhVec3d(projectedView.x, projectedView.y, projectedView.z);
   }

   @Override
   public float getPartialTickTime() {
      return MC.getDeltaTracker().getRealtimeDeltaTicks();
   }

   @Override
   public Color getFogColor(float partialTicks) {
      if (mcFogRenderer == null) {
         mcFogRenderer = new FogRenderer();
      }

      if (MC.level == null) {
         return Color.white;
      }

      float darkenAmount = MC.gameRenderer.bossOverlayWorldDarkening(MC.deltaTracker.getGameTimeDeltaPartialTick(true));
      Camera camera = MC.gameRenderer.mainCamera();
      FogData fogData = mcFogRenderer.setupFog(camera, MC.options.getEffectiveRenderDistance(), MC.deltaTracker, darkenAmount, MC.level);
      Vector4f colorValues = fogData.color;
      return new Color(
         Math.max(0.0F, Math.min(colorValues.x, 1.0F)),
         Math.max(0.0F, Math.min(colorValues.y, 1.0F)),
         Math.max(0.0F, Math.min(colorValues.z, 1.0F)),
         Math.max(0.0F, Math.min(colorValues.w, 1.0F))
      );
   }

   @Override
   public Color getSkyColor() {
      if (MC.level.dimensionType().hasSkyLight()) {
         int argbColor = (Integer)MC.level.environmentAttributes().getValue(EnvironmentAttributes.SKY_COLOR, MC.gameRenderer.mainCamera().position());
         return new Color(ColorUtil.getRed(argbColor), ColorUtil.getGreen(argbColor), ColorUtil.getBlue(argbColor), 255);
      } else {
         return new Color(0, 0, 0);
      }
   }

   @Override
   public int getRenderDistance() {
      return MC.options.getEffectiveRenderDistance();
   }

   @Override
   public double getFovSetting() {
      return ((Integer)MC.options.fov().get()).intValue();
   }

   @Override
   public int getFrameLimit() {
      return (Integer)MC.options.framerateLimit().get();
   }

   public RenderTarget getRenderTarget() {
      return MC.gameRenderer.mainRenderTarget();
   }

   @Override
   public boolean mcRendersToFrameBuffer() {
      return false;
   }

   @Override
   public boolean runningLegacyOpenGL() {
      return false;
   }

   @Override
   public EDhApiRenderingApi getMcRenderingApi() {
      if (this.renderApi != null) {
         return this.renderApi;
      }

      String backendName = RenderSystem.getDevice().getDeviceInfo().backendName();
      boolean isOpenGl = backendName.equalsIgnoreCase("OpenGL");
      boolean isVulkan = backendName.equalsIgnoreCase("Vulkan");
      if (isOpenGl) {
         this.renderApi = EDhApiRenderingApi.OPEN_GL;
      } else if (isVulkan) {
         this.renderApi = EDhApiRenderingApi.VULKAN;
      } else {
         this.renderApi = EDhApiRenderingApi.UNKNOWN;
      }

      return this.renderApi;
   }

   @Override
   public EDhApiDepthDirection getMcDepthDirection() {
      if (MinecraftRenderWrapper.DelayedAccessors.IRIS == null || !MinecraftRenderWrapper.DelayedAccessors.IRIS.isShaderPackInUse()) {
         return EDhApiDepthDirection.REVERSE_Z;
      } else {
         return MinecraftRenderWrapper.DelayedAccessors.IRIS.isReverseZDuringShaders() ? EDhApiDepthDirection.REVERSE_Z : EDhApiDepthDirection.FORWARD_Z;
      }
   }

   @Override
   public int getTargetFramebuffer() {
      return OPTIFINE_ACCESSOR != null ? this.finalLevelFrameBufferId : 0;
   }

   @Override
   public void clearTargetFrameBuffer() {
      this.finalLevelFrameBufferId = -1;
   }

   @Override
   public int getGlDepthTextureId() {
      try {
         GlTexture glTexture = (GlTexture)this.getRenderTarget().getDepthTexture();
         return glTexture == null ? -1 : glTexture.glId();
      } catch (Exception e) {
         if (!this.depthTextureCastFailLogged) {
            this.depthTextureCastFailLogged = true;
            LOGGER.error("Unable to cast render Target depth texture to GlTexture. MC or a rendering mod may have changed the object type.", e);
         }

         return -1;
      }
   }

   @Override
   public int getGlColorTextureId() {
      try {
         GlTexture glTexture = (GlTexture)this.getRenderTarget().getColorTexture();
         return glTexture == null ? -1 : glTexture.glId();
      } catch (Exception e) {
         if (!this.colorTextureCastFailLogged) {
            this.colorTextureCastFailLogged = true;
            LOGGER.error("Unable to cast render Target color texture to GlTexture. MC or a rendering mod may have changed the object type.", e);
         }

         return -1;
      }
   }

   @Override
   public int getTargetFramebufferViewportWidth() {
      return this.getRenderTarget().width;
   }

   @Override
   public int getTargetFramebufferViewportHeight() {
      return this.getRenderTarget().height;
   }

   @Override
   public boolean isFogStateSpecial() {
      boolean cameraNotInFluid = MC.gameRenderer.mainCamera().getFluidInCamera() == FogType.NONE;
      if (cameraNotInFluid) {
         String fluidAtCamera = BuiltInRegistries.FLUID.getKey(MC.level.getFluidState(MC.gameRenderer.mainCamera().blockPosition()).getType()).toString();
         boolean isNotAtVanillaFluid = !fluidAtCamera.equals("minecraft:water")
            && !fluidAtCamera.equals("minecraft:lava")
            && !fluidAtCamera.equals("minecraft:empty");
         cameraNotInFluid = !cameraNotInFluid || !isNotAtVanillaFluid;
      }

      boolean isBlind = this.playerHasBlindingEffect();
      return !cameraNotInFluid || isBlind;
   }

   @Override
   public boolean useSingleIbo() {
      return this.useSingleIbo;
   }

   @Override
   public ILightMapWrapper getLightmapWrapper(@NotNull ILevelWrapper level) {
      return this.lightmapByDimensionType.get(level.getDimensionType());
   }

   public void updateLightmap(NativeImage lightPixels) {
      IClientLevelWrapper clientLevel = getLightmapClientLevelWrapper();
      if (clientLevel != null) {
         IDimensionTypeWrapper dimensionType = clientLevel.getDimensionType();
         LightMapWrapper wrapper = this.lightmapByDimensionType.computeIfAbsent(dimensionType, dimType -> new LightMapWrapper());
         wrapper.uploadLightmap(lightPixels);
      }
   }

   public void setLightmapId(int textureId) {
      IClientLevelWrapper clientLevel = getLightmapClientLevelWrapper();
      if (clientLevel != null) {
         IDimensionTypeWrapper dimensionType = clientLevel.getDimensionType();
         LightMapWrapper wrapper = this.lightmapByDimensionType.computeIfAbsent(dimensionType, dimType -> new LightMapWrapper());
         wrapper.setLightmapId(textureId);
      }
   }

   public void setLightmapGpuTexture(GpuTexture gpuTexture) {
      IClientLevelWrapper clientLevel = getLightmapClientLevelWrapper();
      if (clientLevel != null) {
         IDimensionTypeWrapper dimensionType = clientLevel.getDimensionType();
         LightMapWrapper wrapper = this.lightmapByDimensionType.computeIfAbsent(dimensionType, dimType -> new LightMapWrapper());
         wrapper.setLightmapGpuTexture(gpuTexture);
      }
   }

   @Nullable
   private static IClientLevelWrapper getLightmapClientLevelWrapper() {
      IClientLevelWrapper clientLevel = ClientApi.RENDER_STATE.clientLevelWrapper;
      if (clientLevel == null) {
         clientLevel = MC_CLIENT.getWrappedClientLevel();
      }

      return clientLevel;
   }

   private static class DelayedAccessors {
      public static final IImmersivePortalsAccessor IMMERSIVE_PORTALS = ModAccessorInjector.INSTANCE.get(IImmersivePortalsAccessor.class);
      private static final IIrisAccessor IRIS = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
      private static final IAngelicaAccessor ANGELICA = ModAccessorInjector.INSTANCE.get(IAngelicaAccessor.class);
   }
}
