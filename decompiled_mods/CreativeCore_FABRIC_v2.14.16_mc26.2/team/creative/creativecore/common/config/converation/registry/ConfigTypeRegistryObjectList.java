package team.creative.creativecore.common.config.converation.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.converation.ConfigTypeConveration;
import team.creative.creativecore.common.config.gui.IGuiConfigParent;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.premade.registry.RegistryObjectListConfig;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.control.collection.GuiListBoxBase;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class ConfigTypeRegistryObjectList extends ConfigTypeConveration<RegistryObjectListConfig> {
   public RegistryObjectListConfig readElement(
      Provider provider, RegistryObjectListConfig defaultValue, boolean loadDefault, boolean ignoreRestart, JsonElement element, Side side, ConfigKey key
   ) {
      if (!element.isJsonArray()) {
         return defaultValue;
      }

      RegistryObjectListConfig list = new RegistryObjectListConfig(defaultValue.registry);
      JsonArray array = element.getAsJsonArray();

      for (int i = 0; i < array.size(); i++) {
         list.add(Identifier.parse(array.get(i).getAsString()));
      }

      return list;
   }

   public JsonElement writeElement(Provider provider, RegistryObjectListConfig value, boolean saveDefault, boolean ignoreRestart, Side side, ConfigKey key) {
      JsonArray array = new JsonArray(value.size());

      for (Identifier location : value.identifiers()) {
         array.add(location.toString());
      }

      return array;
   }

   @Override
   public void createControls(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      parent.setFlow(GuiFlow.STACK_Y);
      GuiListBoxBase listBox = new GuiListBoxBase(parent, "data", true, new ArrayList());
      parent.add(listBox.setDim(50, 130).setExpandable());
      listBox.setSpacing(-1);
      parent.add(new GuiButton(parent, "add", null).setTitle(Component.translatable("gui.add")));
   }

   public void loadValue(
      RegistryObjectListConfig value, RegistryObjectListConfig defaultValue, GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side
   ) {
      GuiListBoxBase listBox = parent.get("data");
      if (!listBox.isEmpty()) {
         listBox.clearItems();
      }

      configParent.setCustomData(value.registry);
      GuiButton add = parent.get("add");
      add.setPressed(x -> {
         GuiParent entryx = new GuiParent(parent).setAlign(Align.STRETCH);
         GuiRegistryObjectHandler.REGISTRY.get(value.registry).createControls(entryx, value.registry);
         listBox.addItem(entryx.setExpandableX());
      });

      for (Identifier location : value.identifiers()) {
         GuiParent entry = new GuiParent(parent).setAlign(Align.STRETCH);
         GuiRegistryObjectHandler.REGISTRY.get(value.registry).createControls(entry, value.registry);
         GuiRegistryObjectHandler.REGISTRY.get(value.registry).loadValue(entry, value.registry, location);
         listBox.addItem(entry.setExpandableX());
      }
   }

   protected RegistryObjectListConfig saveValue(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      RegistryObjectListConfig list = new RegistryObjectListConfig((Registry)configParent.getCustomData());
      GuiListBoxBase<GuiParent> listBox = parent.get("data");

      for (int i = 0; i < listBox.size(); i++) {
         list.add(GuiRegistryObjectHandler.REGISTRY.get(list.registry).saveValue(listBox.getItem(i), list.registry));
      }

      return list;
   }

   public RegistryObjectListConfig set(ConfigKey key, RegistryObjectListConfig value) {
      return value;
   }

   public boolean areEqual(RegistryObjectListConfig one, RegistryObjectListConfig two, ConfigKey key, Side side) {
      if (one.size() != two.size()) {
         return false;
      }

      if (one.registry != two.registry) {
         return false;
      }

      List<Identifier> copy = new ArrayList<>();

      for (Identifier location : two.identifiers()) {
         copy.add(location);
      }

      for (int i = 0; i < one.size(); i++) {
         if (!copy.remove(one.getLocation(i))) {
            return false;
         }
      }

      return copy.isEmpty();
   }
}
