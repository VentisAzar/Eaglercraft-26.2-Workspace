package team.creative.creativecore.common.config.converation;

import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.gui.IGuiConfigParent;
import team.creative.creativecore.common.config.gui.PermissionGuiLayer;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.premade.Permission;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.simple.GuiButton;
import team.creative.creativecore.common.gui.sync.GuiSyncGlobalLayer;
import team.creative.creativecore.common.gui.sync.GuiSyncHolder;

public class ConfigTypePermission extends ConfigTypeNamedList<Permission> {
   public static final GuiSyncGlobalLayer<PermissionGuiLayer> PERMISSION_DIALOG = GuiSyncHolder.GLOBAL
      .layer("permission_dialog", (c, p, t) -> new PermissionGuiLayer(c));

   protected Permission create(ConfigKey key, Side side) {
      ConfigKey listKey = ConfigKey.ofGenericType(key, side);
      return new Permission<>(listKey.get());
   }

   protected void addToList(Permission list, String name, Object object) {
      list.add(name, object);
   }

   public boolean shouldSave(Permission value, GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      return !this.areEqual(value, (Permission)key.get(), key, side);
   }

   public boolean areEqual(Permission one, Permission two, ConfigKey key, Side side) {
      ConfigKey listKey = ConfigKey.ofGenericType(key, side);
      ConfigTypeConveration converation = listKey.converation();
      if (one.size() != two.size()) {
         return false;
      }

      if (converation != null) {
         listKey.forceValue(one.getDefault(), side);
         if (!converation.areEqual(one.getDefault(), two.getDefault(), listKey, side)) {
            return false;
         }
      } else if (converation == null && !key.getRegistry().equals(one.getDefault(), two.getDefault(), side)) {
         return false;
      }

      for (Entry<String, ?> entry : one.entrySet()) {
         Object other = two.getDirect(entry.getKey());
         if (converation != null) {
            listKey.forceValue(entry.getValue(), side);
            if (!converation.areEqual(entry.getValue(), other, listKey, side)) {
               return false;
            }
         } else if (converation == null && !key.getRegistry().equals(entry.getValue(), other, side)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void createControls(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      parent.add(new ConfigTypePermission.GuiPermissionConfigButton(parent, "button", this, ConfigKey.ofGenericType(key, side), configParent, side));
   }

   public void loadValue(Permission value, Permission defaultValue, GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      ConfigTypePermission.GuiPermissionConfigButton button = parent.get("button");
      button.value = value;
      button.defaultValue = defaultValue;
   }

   protected Permission saveValue(GuiParent parent, IGuiConfigParent configParent, ConfigKey key, Side side) {
      return parent.get("button", ConfigTypePermission.GuiPermissionConfigButton.class).value;
   }

   public static class GuiPermissionConfigButton extends GuiButton {
      public Permission<?> value;
      public Permission<?> defaultValue;
      public ConfigKey key;
      public ConfigTypePermission configTypePerm;
      public IGuiConfigParent configParent;
      public final Side side;

      public GuiPermissionConfigButton(
         IGuiParent parent, String name, ConfigTypePermission configTypePerm, ConfigKey key, IGuiConfigParent configParent, Side side
      ) {
         super(parent, name, null);
         this.key = key;
         this.configTypePerm = configTypePerm;
         this.configParent = configParent;
         this.setPressed(x -> {
            PermissionGuiLayer layer = ConfigTypePermission.PERMISSION_DIALOG.open(this.getIntegratedParent(), new CompoundTag());
            layer.button = this;
            layer.init();
         });
         this.side = side;
         this.setTranslate("gui.perm.open");
      }

      public void setNewValue(Permission permission) {
         this.value = permission;
         this.configParent.changed();
      }
   }
}
