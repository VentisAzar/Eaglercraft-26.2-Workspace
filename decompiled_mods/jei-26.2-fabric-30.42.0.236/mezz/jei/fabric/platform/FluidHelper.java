package mezz.jei.fabric.platform;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.common.platform.IPlatformFluidHelperInternal;
import mezz.jei.fabric.ingredients.fluid.JeiFluidIngredient;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public class FluidHelper implements IPlatformFluidHelperInternal<IJeiFluidIngredient> {
   private static final Codec<IJeiFluidIngredient> NORMALIZED_CODEC = Codec.lazyInitialized(
      () -> FluidVariant.CODEC.xmap(fluidVariant -> new JeiFluidIngredient(fluidVariant, 81000L), IJeiFluidIngredient::getFluidVariant)
   );

   @Override
   public IIngredientTypeWithSubtypes<Fluid, IJeiFluidIngredient> getFluidIngredientType() {
      return FabricTypes.FLUID_STACK;
   }

   public Optional<TextureAtlasSprite> getStillFluidSprite(IJeiFluidIngredient ingredient) {
      FluidVariant fluidVariant = ingredient.getFluidVariant();
      Fluid fluid = fluidVariant.getFluid();
      Minecraft minecraft = Minecraft.getInstance();
      ModelManager modelManager = minecraft.getModelManager();
      FluidStateModelSet fluidStateModelSet = modelManager.getFluidStateModelSet();
      FluidModel fluidModel = fluidStateModelSet.get(fluid.defaultFluidState());
      Baked stillMaterial = fluidModel.stillMaterial();
      TextureAtlasSprite sprite = stillMaterial.sprite();
      return Optional.of(sprite);
   }

   public Component getDisplayName(IJeiFluidIngredient ingredient) {
      FluidVariant fluidVariant = ingredient.getFluidVariant();
      Component displayName = FluidVariantAttributes.getName(fluidVariant);
      Fluid fluid = ingredient.getFluidVariant().getFluid();
      return (Component)(!fluid.isSource(fluid.defaultFluidState())
         ? Component.translatable("jei.tooltip.liquid.flowing", new Object[]{displayName})
         : displayName);
   }

   public int getColorTint(IJeiFluidIngredient ingredient) {
      FluidVariant fluidVariant = ingredient.getFluidVariant();
      int fluidColor = FluidVariantRendering.getColor(fluidVariant);
      return fluidColor | 0xFF000000;
   }

   public List<Component> getTooltip(IJeiFluidIngredient ingredient, @Nullable Player player, TooltipContext tooltipContext, TooltipFlag tooltipFlag) {
      FluidVariant fluidVariant = ingredient.getFluidVariant();
      return FluidVariantRendering.getTooltip(fluidVariant, tooltipFlag);
   }

   public long getAmount(IJeiFluidIngredient ingredient) {
      return ingredient.getAmount();
   }

   public boolean isEmpty(IJeiFluidIngredient ingredient) {
      return ingredient.getAmount() <= 0L || ingredient.getFluidVariant().isBlank();
   }

   public DataComponentPatch getComponentsPatch(IJeiFluidIngredient ingredient) {
      FluidVariant fluid = ingredient.getFluidVariant();
      return fluid.getComponentsPatch();
   }

   @Override
   public long bucketVolume() {
      return 81000L;
   }

   public IJeiFluidIngredient create(Holder<Fluid> fluid, long amount, DataComponentPatch patch) {
      FluidVariant fluidVariant = FluidVariant.of((Fluid)fluid.value(), patch);
      return new JeiFluidIngredient(fluidVariant, amount);
   }

   public IJeiFluidIngredient create(Holder<Fluid> fluid, long amount) {
      FluidVariant fluidVariant = FluidVariant.of((Fluid)fluid.value());
      return new JeiFluidIngredient(fluidVariant, amount);
   }

   public IJeiFluidIngredient copy(IJeiFluidIngredient ingredient) {
      return new JeiFluidIngredient(ingredient.getFluidVariant(), ingredient.getAmount());
   }

   public IJeiFluidIngredient normalize(IJeiFluidIngredient ingredient) {
      return ingredient.getAmount() == this.bucketVolume() ? ingredient : new JeiFluidIngredient(ingredient.getFluidVariant(), this.bucketVolume());
   }

   @Override
   public Optional<IJeiFluidIngredient> getContainedFluid(ITypedIngredient<?> ingredient) {
      return ingredient.getItemStack()
         .<ContainerItemContext>map(ContainerItemContext::withConstant)
         .map(c -> (Storage)c.find(FluidStorage.ITEM))
         .<Iterator>map(Storage::iterator)
         .filter(Iterator::hasNext)
         .map(Iterator::next)
         .map(view -> {
            FluidVariant resource = (FluidVariant)view.getResource();
            return new JeiFluidIngredient(resource, view.getAmount());
         });
   }

   public IJeiFluidIngredient copyWithAmount(IJeiFluidIngredient ingredient, long amount) {
      return this.isEmpty(ingredient) ? new JeiFluidIngredient(FluidVariant.blank(), 0L) : new JeiFluidIngredient(ingredient.getFluidVariant(), amount);
   }

   @Override
   public Codec<IJeiFluidIngredient> getCodec() {
      return NORMALIZED_CODEC;
   }

   @Override
   public Optional<DisplayContentsFactory<IJeiFluidIngredient>> getDisplayContentsFactoryForStacks() {
      return Optional.empty();
   }
}
