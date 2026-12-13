package team.creative.creativecore.common.config.converation.registry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.converation.ConfigTypeConveration;
import team.creative.creativecore.common.config.gui.IGuiConfigParent;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.premade.registry.RegistryTagListConfig;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.control.collection.GuiListBoxBase;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.flow.GuiFlow;

public class ConfigTypeRegistryTagList extends ConfigTypeConveration<RegistryTagListConfig> {
   public RegistryTagListConfig readElement(
      Provider provider, RegistryTagListConfig defaultValue, boolean loadDefault, boolean ignoreRestart, JsonElement element, Side side, ConfigKey key
   ) {
      if (!element.isJsonArray()) {
         return defaultValue;
      }

      RegistryTagListConfig list = new RegistryTagListConfig(defaultValue.registry);
      JsonArray array = element.getAsJsonArray();

      for (int i = 0; i < array.size(); i++) {
         list.add(TagKey.create(defaultValue.registry.key(), Identifier.parse(array.get(i).getAsString())));
      }

      return list;
   }

   public JsonElement writeElement(Provider provider, RegistryTagListConfig value, boolean saveDefault, boolean ignoreRestart, Side side, ConfigKey key) {
      JsonArray array = new JsonArray(value.size());

      for (TagKey tag : value) {
         array.add(tag.location().toString());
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
      RegistryTagListConfig value, RegistryTagListConfig defaultValue, GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side
   ) {
      GuiListBoxBase listBox = parent.get("data");
      if (!listBox.isEmpty()) {
         listBox.clearItems();
      }

      configParent.setCustomData(value.registry);
      GuiButton add = parent.get("add");
      add.setPressed(x -> {
         GuiParent entryx = new GuiParent(parent).setAlign(Align.STRETCH);
         GuiRegistryTagHandler.REGISTRY.get(value.registry).createControls(entryx, value.registry);
         listBox.addItem(entryx.setExpandableX());
      });

      for (TagKey tag : value) {
         GuiParent entry = new GuiParent(parent).setAlign(Align.STRETCH);
         GuiRegistryTagHandler.REGISTRY.get(value.registry).createControls(entry, value.registry);
         GuiRegistryTagHandler.REGISTRY.get(value.registry).loadValue(entry, value.registry, tag);
         listBox.addItem(entry.setExpandableX());
      }
   }

   protected RegistryTagListConfig saveValue(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      RegistryTagListConfig list = new RegistryTagListConfig((Registry)configParent.getCustomData());
      GuiListBoxBase<GuiParent> listBox = parent.get("data");

      for (int i = 0; i < listBox.size(); i++) {
         list.add(GuiRegistryTagHandler.REGISTRY.get(list.registry).saveValue(listBox.getItem(i), list.registry));
      }

      return list;
   }

   public RegistryTagListConfig set(ConfigKey key, RegistryTagListConfig value) {
      return value;
   }

   public boolean areEqual(RegistryTagListConfig one, RegistryTagListConfig two, ConfigKey key, Side side) {
      if (one.size() != two.size()) {
         return false;
      }

      if (one.registry != two.registry) {
         return false;
      }

      List<TagKey> copy = new ArrayList<>();

      for (TagKey tag : two) {
         copy.add(tag);
      }

      for (int i = 0; i < one.size(); i++) {
         if (!copy.remove(one.get(i))) {
            return false;
         }
      }

      return copy.isEmpty();
   }
}
