package mezz.jei.api.helpers;

import java.util.Optional;
import java.util.Set;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IModIdHelper {
   String getModNameForModId(String var1);

   boolean isDisplayingModNameEnabled();

   @Deprecated(since = "30.4.0", forRemoval = true)
   String getFormattedModNameForModId(String var1);

   default Component getFormattedModNameComponentForModId(String modId) {
      return Component.literal(this.getFormattedModNameForModId(modId));
   }

   Set<String> getModAliases(String var1);

   <T> Optional<Component> getModNameForTooltip(ITypedIngredient<T> var1);
}
