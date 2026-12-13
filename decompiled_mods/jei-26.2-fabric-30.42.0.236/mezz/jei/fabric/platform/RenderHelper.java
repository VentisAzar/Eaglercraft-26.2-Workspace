package mezz.jei.fabric.platform;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import mezz.jei.common.platform.IPlatformRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.NineSlice;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.Tile;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class RenderHelper implements IPlatformRenderHelper {
   @Override
   public Font getFontRenderer(Minecraft minecraft, ItemStack itemStack) {
      return minecraft.font;
   }

   @Override
   public boolean shouldRender(MobEffectInstance potionEffect) {
      return true;
   }

   @Override
   public @Nullable TextureAtlasSprite getTextureAtlasSprite(BlockState blockState) {
      Minecraft minecraft = Minecraft.getInstance();
      ModelManager modelManager = minecraft.getModelManager();
      BlockStateModelSet blockStateModelSet = modelManager.getBlockStateModelSet();
      Baked material = blockStateModelSet.getParticleMaterial(blockState);
      TextureAtlasSprite textureAtlasSprite = material.sprite();
      return textureAtlasSprite.atlasLocation().equals(MissingTextureAtlasSprite.getLocation()) ? null : textureAtlasSprite;
   }

   @Override
   public void blitSprite(
      GuiGraphicsExtractor guiGraphics,
      RenderPipeline renderPipeline,
      TextureAtlasSprite sprite,
      int textureWidth,
      int textureHeight,
      int uPosition,
      int vPosition,
      int x,
      int y,
      int uWidth,
      int vHeight
   ) {
      guiGraphics.blitSprite(renderPipeline, sprite, textureWidth, textureHeight, uPosition, vPosition, x, y, uWidth, vHeight, -1);
   }

   @Override
   public void blitNineSlicedSprite(
      GuiGraphicsExtractor guiGraphics,
      RenderPipeline renderPipeline,
      TextureAtlasSprite sprite,
      NineSlice scaling,
      int xOffset,
      int yOffset,
      int width,
      int height
   ) {
      guiGraphics.blitNineSlicedSprite(renderPipeline, sprite, scaling, xOffset, yOffset, width, height, -1);
   }

   @Override
   public void blitTiledSprite(
      GuiGraphicsExtractor guiGraphics,
      RenderPipeline renderPipeline,
      TextureAtlasSprite sprite,
      Tile scaling,
      int xOffset,
      int yOffset,
      int width,
      int height,
      int color
   ) {
      guiGraphics.blitTiledSprite(
         renderPipeline, sprite, xOffset, yOffset, width, height, 0, 0, scaling.width(), scaling.height(), scaling.width(), scaling.height(), color
      );
   }

   @Override
   public Optional<NativeImage> getMainImage(TextureAtlasSprite sprite) {
      SpriteContents contents = sprite.contents();
      NativeImage[] frames = contents.byMipLevel;
      if (frames.length == 0) {
         return Optional.empty();
      }

      NativeImage frame = frames[0];
      return Optional.ofNullable(frame);
   }

   @Override
   public void renderTooltip(GuiGraphicsExtractor guiGraphics, List<Either<FormattedText, TooltipComponent>> elements, int x, int y, Font font, ItemStack stack) {
      List<ClientTooltipComponent> components = this.createClientTooltipComponents(elements, font);
      guiGraphics.setTooltipForNextFrameInternal(
         font, components, x, y, DefaultTooltipPositioner.INSTANCE, (Identifier)stack.get(DataComponents.TOOLTIP_STYLE), true
      );
   }

   @Override
   public void renderTooltip(
      GuiGraphicsExtractor guiGraphics,
      List<Either<FormattedText, TooltipComponent>> elements,
      int x,
      int y,
      Font font,
      ItemStack stack,
      ClientTooltipPositioner positioner
   ) {
      List<ClientTooltipComponent> components = this.createClientTooltipComponents(elements, font);
      guiGraphics.tooltip(font, components, x, y, positioner, (Identifier)stack.get(DataComponents.TOOLTIP_STYLE));
   }

   private List<ClientTooltipComponent> createClientTooltipComponents(List<Either<FormattedText, TooltipComponent>> elements, Font font) {
      return elements.stream()
         .flatMap(
            e -> (Stream<? extends ClientTooltipComponent>)e.map(
               text -> font.split(text, 400).stream().map(ClientTooltipComponent::create),
               tooltipComponent -> Stream.of(this.createClientTooltipComponent(tooltipComponent))
            )
         )
         .collect(Collectors.toCollection(ArrayList::new));
   }

   @Override
   public Component getName(TagKey<?> tagKey) {
      return tagKey.getName();
   }

   private ClientTooltipComponent createClientTooltipComponent(TooltipComponent tooltipComponent) {
      return tooltipComponent instanceof ClientTooltipComponent clientTooltipComponent
         ? clientTooltipComponent
         : ClientTooltipComponent.create(tooltipComponent);
   }
}
