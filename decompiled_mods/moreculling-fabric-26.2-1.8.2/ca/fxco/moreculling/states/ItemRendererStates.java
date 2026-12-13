package ca.fxco.moreculling.states;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public class ItemRendererStates {
   @Nullable
   public static ItemFrameRenderState ITEM_FRAME;
   public static Camera CAMERA;
   public static Direction[] DIRECTIONS;
}
