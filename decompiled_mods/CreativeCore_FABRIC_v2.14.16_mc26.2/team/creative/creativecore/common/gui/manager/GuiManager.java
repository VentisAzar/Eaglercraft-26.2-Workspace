package team.creative.creativecore.common.gui.manager;

import java.util.function.Function;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.util.registry.NamedHandlerRegistry;

public abstract class GuiManager<T extends GuiManagerDist> {
   public static final NamedHandlerRegistry<GuiManager.GuiManagerType> REGISTRY = new NamedHandlerRegistry<>(null);
   public static final GuiManager.GuiManagerType<GuiManagerItem> ITEM = register("item", GuiManagerItem.class, GuiManagerItem::new);
   public final GuiLayer layer;
   public final T dist;

   public static <T extends GuiManager> GuiManager.GuiManagerType<T> register(String name, Class<T> managerClass, Function<GuiLayer, T> factory) {
      GuiManager.GuiManagerType<T> type = new GuiManager.GuiManagerType<>(name, managerClass, factory);
      REGISTRY.register(name, type);
      return type;
   }

   public GuiManager(GuiLayer layer) {
      this.layer = layer;
      this.dist = layer.createDist(this);
   }

   public void tick() {
   }

   public void closed() {
   }

   public record GuiManagerType<T extends GuiManager>(String name, Class<T> managerClass, Function<GuiLayer, T> factory) {
   }
}
