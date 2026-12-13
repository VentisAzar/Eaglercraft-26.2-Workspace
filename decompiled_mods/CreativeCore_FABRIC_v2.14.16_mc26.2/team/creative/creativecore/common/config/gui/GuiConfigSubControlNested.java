package team.creative.creativecore.common.config.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.holder.ICreativeConfigHolder;
import team.creative.creativecore.common.config.key.ConfigKey;
import team.creative.creativecore.common.config.key.ConfigKeyType;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.parent.GuiPanel;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiConfigSubControlNested extends GuiConfigSubControl {
   public ICreativeConfigHolder holder;
   public Object value;
   private final Runnable updateListener;
   private final Side side;
   private final GuiParent panel;

   public GuiConfigSubControlNested(
      IGuiParent parent, String name, ICreativeConfigHolder holder, Object value, Side side, @Nullable Runnable updateListener, boolean invisiblePanel
   ) {
      super(parent, name);
      this.setExpandable();
      this.panel = invisiblePanel ? new GuiParent(this, GuiFlow.STACK_Y) : new GuiPanel(this, GuiFlow.STACK_Y);
      this.add(this.panel);
      this.holder = holder;
      this.value = value;
      this.side = side;
      this.updateListener = updateListener;
      this.setFlow(GuiFlow.STACK_Y);
      this.createControls();
      this.setFormatting(ControlFormatting.TRANSPARENT);
   }

   public void load(ICreativeConfigHolder holder, Object value) {
      this.holder = holder;
      this.value = value;
   }

   @Override
   public void addNameUnmodifieable(String name) {
      this.nameLabel = new GuiLabel(this, "title").setTitle(Component.literal(name));
      this.panel.add(this.nameLabel);
   }

   @Override
   public void addNameTextfield(String name) {
      this.panel.add(this.nameField = new GuiTextfield(this, "title", name).setDim(50, 8));
   }

   public void createControls() {
      for (ConfigKey key : this.holder.fields()) {
         if (!key.hideFromGUI) {
            String path = "config." + String.join(".", this.holder.path());
            if (!path.endsWith(".")) {
               path = path + ".";
            }

            String caption = translateOrDefault(path + key.name + ".name", key.name);
            String comment = path + key.name + ".comment";
            if (key.isFolder()) {
               GuiConfigSubControlNested config = new GuiConfigSubControlNested(
                  this, key.name, key.holder(), key.field().get(), this.side, this.updateListener, false
               );
               this.panel.add(config);
               config.addNameUnmodifieable(caption);
               config.createControls();
            } else {
               GuiConfigControl config = new GuiConfigControl(this, (ConfigKeyType)key, this.side, caption, comment) {
                  @Override
                  public void updateButton() {
                     super.updateButton();
                     if (GuiConfigSubControlNested.this.updateListener != null) {
                        GuiConfigSubControlNested.this.updateListener.run();
                     }
                  }
               };
               this.panel.add(config);
               config.init(null);
            }
         }
      }
   }

   public JsonObject save() {
      JsonObject json = new JsonObject();

      for (GuiControl control : this.panel) {
         if (control instanceof GuiConfigControl c) {
            JsonElement element = c.save();
            if (element != null) {
               json.add(c.field.name, element);
            }
         } else if (control instanceof GuiConfigSubControlNested n) {
            json.add(n.name, n.save());
         }
      }

      this.holder.load(this.provider(), false, true, json, this.side);
      return this.holder.save(this.provider(), false, true, this.side);
   }
}
