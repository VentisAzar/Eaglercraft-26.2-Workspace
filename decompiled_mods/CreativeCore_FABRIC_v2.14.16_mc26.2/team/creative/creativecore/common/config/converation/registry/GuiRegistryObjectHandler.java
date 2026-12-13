package team.creative.creativecore.common.config.converation.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.control.collection.GuiComboBox;
import team.creative.creativecore.common.gui.control.collection.GuiStackSelector;
import team.creative.creativecore.common.util.registry.FilteredHandlerRegistry;
import team.creative.creativecore.common.util.text.TextMapBuilder;

public abstract class GuiRegistryObjectHandler {
   public static final FilteredHandlerRegistry<Registry, GuiRegistryObjectHandler> REGISTRY = new FilteredHandlerRegistry<>(
      new GuiRegistryObjectHandler() {
         @Override
         public void createControls(GuiParent parent, Registry registry) {
            parent.add(
               new GuiComboBox<>(
                  parent,
                  "elements",
                  new TextMapBuilder<Identifier>()
                     .addComponent(
                        registry.keySet(), x -> x.getNamespace().equals("minecraft") ? Component.literal(x.getPath()) : Component.literal(x.toString())
                     )
               )
            );
         }

         @Override
         public void loadValue(GuiParent parent, Registry registry, Identifier location) {
            GuiComboBox<Identifier> box = parent.get("elements");
            box.select(location);
         }

         @Override
         public Identifier saveValue(GuiParent parent, Registry registry) {
            GuiComboBox<Identifier> box = parent.get("elements");
            return box.selected();
         }
      }
   );

   public abstract void createControls(GuiParent var1, Registry var2);

   public abstract void loadValue(GuiParent var1, Registry var2, Identifier var3);

   public abstract Identifier saveValue(GuiParent var1, Registry var2);

   static {
      REGISTRY.register(BuiltInRegistries.BLOCK, new GuiRegistryObjectHandler() {
         @Override
         public void createControls(GuiParent parent, Registry registry) {
            parent.add(new GuiStackSelector(parent, "content", new GuiStackSelector.CreativeCollector(new GuiStackSelector.GuiBlockSelector())));
         }

         @Override
         public void loadValue(GuiParent parent, Registry registry, Identifier location) {
            GuiStackSelector selector = parent.get("content");
            Block block = (Block)registry.getValue(location);
            selector.setSelectedForce(new ItemStack(block));
         }

         @Override
         public Identifier saveValue(GuiParent parent, Registry registry) {
            GuiStackSelector selector = parent.get("content");
            Block block = Block.byItem(selector.getSelected().getItem());
            return ((ResourceKey)block.builtInRegistryHolder().unwrapKey().get()).identifier();
         }
      });
   }
}
