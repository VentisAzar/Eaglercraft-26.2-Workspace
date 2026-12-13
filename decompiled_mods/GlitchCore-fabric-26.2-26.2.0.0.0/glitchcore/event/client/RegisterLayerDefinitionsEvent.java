package glitchcore.event.client;

import glitchcore.event.Event;
import glitchcore.util.RenderHelper;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public class RegisterLayerDefinitionsEvent extends Event {
   public static void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
      RenderHelper.registerLayerDefinition(layerLocation, supplier);
   }
}
