package team.creative.creativecore.common.config.premade.registry;

import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.api.ICreativeConfig;

public class RegistryObjectConfig<T> implements ICreativeConfig {
   public final Registry<T> registry;
   public Identifier identifier;
   public T value;

   public RegistryObjectConfig(Registry<T> registry, Identifier identifier) {
      this.registry = registry;
      this.identifier = identifier;
      this.configured(null);
   }

   @Override
   public void configured(Side side) {
      this.value = (T)this.registry.getValue(this.identifier);
   }

   public Holder<T> getHolder() {
      return this.registry.wrapAsHolder(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof RegistryObjectConfig re) ? super.equals(obj) : re.registry == this.registry && Objects.equals(re.identifier, this.identifier);
   }
}
