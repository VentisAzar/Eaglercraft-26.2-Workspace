package terrablender.api.data.condition;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;

public class BiomeMappingConditionTypes {
   public static final BiomeMappingConditionType<AlwaysTrueCondition> ALWAYS_TRUE = () -> MapCodec.unit(new AlwaysTrueCondition());

   public static void initialize(BiConsumer<Identifier, BiomeMappingConditionType<?>> registrar) {
      registrar.accept(Identifier.fromNamespaceAndPath("terrablender", "always_true"), ALWAYS_TRUE);
   }
}
