package net.raphimc.immediatelyfast.util;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import java.nio.file.Path;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.Dumpable;
import net.minecraft.resources.Identifier;

public class GpuOnlyTexture extends AbstractTexture implements Dumpable {
   public GpuOnlyTexture(String label, int width, int height) {
      this.texture = RenderSystem.getDevice().createTexture(label, 5, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
      this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
      this.sampler = RenderSystem.getSamplerCache()
         .getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.NEAREST, FilterMode.NEAREST, false);
   }

   public void dumpContents(Identifier selfId, Path dir) {
      TextureUtil.writeAsPNG(dir, selfId.toDebugFileName(), this.getTexture(), 0, argb -> argb);
   }
}
