package com.seibel.distanthorizons.api.methods.events.abstractEvents;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiDirection;
import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEvent;
import com.seibel.distanthorizons.api.methods.events.interfaces.IDhApiEventParam;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiEventParam;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;

public abstract class DhApiBlockTextureOverrideEvent implements IDhApiEvent<DhApiBlockTextureOverrideEvent.EventParam> {
   public abstract void onBlockTextureOverridden(DhApiEventParam<DhApiBlockTextureOverrideEvent.EventParam> var1);

   @Override
   public final void fireEvent(DhApiEventParam<DhApiBlockTextureOverrideEvent.EventParam> event) {
      this.onBlockTextureOverridden(event);
   }

   public static class EventParam implements IDhApiEventParam {
      private IDhApiBlockStateWrapper blockStateWrapper = null;
      private EDhApiDirection faceDirection = null;
      private DhApiBlockTextureOverrideEvent.EventParam.ITextureRegenFunc textureRegenFunc = null;
      private final int[] argbPixels = new int[TextureUtil.TEXTURE_WIDTH_AND_HEIGHT * TextureUtil.TEXTURE_WIDTH_AND_HEIGHT];

      public void update(
         IDhApiBlockStateWrapper blockStateWrapper,
         EDhApiDirection faceDirection,
         int[] argbPixels,
         DhApiBlockTextureOverrideEvent.EventParam.ITextureRegenFunc textureRegenFunc
      ) {
         this.blockStateWrapper = blockStateWrapper;
         this.faceDirection = faceDirection;
         System.arraycopy(argbPixels, 0, this.argbPixels, 0, this.argbPixels.length);
         this.textureRegenFunc = textureRegenFunc;
      }

      public IDhApiBlockStateWrapper getBlockStateWrapper() {
         return this.blockStateWrapper;
      }

      public EDhApiDirection getFaceDirection() {
         return this.faceDirection;
      }

      public void generateNewTextureFromBlock(IDhApiBlockStateWrapper blockStateWrapper, EDhApiDirection faceDirection) {
         this.textureRegenFunc.regenTextureFromBlock(this, blockStateWrapper, faceDirection);
      }

      public int getWidth() {
         return TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      }

      public int getHeight() {
         return TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
      }

      public int getAlpha(int u, int v) throws ArrayIndexOutOfBoundsException {
         return ColorUtil.getAlpha(this.getColorAsInt(u, v));
      }

      public int getRed(int u, int v) throws ArrayIndexOutOfBoundsException {
         return ColorUtil.getRed(this.getColorAsInt(u, v));
      }

      public int getGreen(int u, int v) throws ArrayIndexOutOfBoundsException {
         return ColorUtil.getGreen(this.getColorAsInt(u, v));
      }

      public int getBlue(int u, int v) throws ArrayIndexOutOfBoundsException {
         return ColorUtil.getBlue(this.getColorAsInt(u, v));
      }

      public int getColorAsInt(int u, int v) throws ArrayIndexOutOfBoundsException {
         return this.argbPixels[TextureUtil.getPixelIndex(u, v)];
      }

      public void setColor(int u, int v, int red, int green, int blue) throws IllegalArgumentException, ArrayIndexOutOfBoundsException {
         this.setColor(u, v, this.getAlpha(u, v), red, green, blue);
      }

      public void setColor(int u, int v, int alpha, int red, int green, int blue) throws IllegalArgumentException, ArrayIndexOutOfBoundsException {
         ColorUtil.throwIfColorValueOutOfIntRange("alpha", alpha);
         ColorUtil.throwIfColorValueOutOfIntRange("red", red);
         ColorUtil.throwIfColorValueOutOfIntRange("green", green);
         ColorUtil.throwIfColorValueOutOfIntRange("blue", blue);
         this.argbPixels[TextureUtil.getPixelIndex(u, v)] = ColorUtil.argbToInt(alpha, red, green, blue);
      }

      public DhApiBlockTextureOverrideEvent.EventParam copy() {
         return this;
      }

      @Override
      public boolean getCopyBeforeFire() {
         return false;
      }

      @FunctionalInterface
      public interface ITextureRegenFunc {
         void regenTextureFromBlock(DhApiBlockTextureOverrideEvent.EventParam var1, IDhApiBlockStateWrapper var2, EDhApiDirection var3);
      }
   }
}
