package mezz.jei.common.platform;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface IPlatformFluidHelperInternal<T> extends IPlatformFluidHelper<T> {
   Optional<TextureAtlasSprite> getStillFluidSprite(T var1);

   Component getDisplayName(T var1);

   int getColorTint(T var1);

   long getAmount(T var1);

   boolean isEmpty(T var1);

   DataComponentPatch getComponentsPatch(T var1);

   @Unmodifiable List<Component> getTooltip(T var1, @Nullable Player var2, TooltipContext var3, TooltipFlag var4);

   T copy(T var1);

   T copyWithAmount(T var1, long var2);

   T normalize(T var1);

   Optional<T> getContainedFluid(ITypedIngredient<?> var1);

   Codec<T> getCodec();

   Optional<DisplayContentsFactory<T>> getDisplayContentsFactoryForStacks();
}
