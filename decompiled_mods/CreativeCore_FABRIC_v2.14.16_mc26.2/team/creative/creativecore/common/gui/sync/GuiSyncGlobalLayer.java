package team.creative.creativecore.common.gui.sync;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import org.apache.commons.lang3.function.TriFunction;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.integration.IGuiIntegratedParent;
import team.creative.creativecore.common.gui.packet.SyncPacket;

public class GuiSyncGlobalLayer<T extends GuiLayer> extends GuiSync<CompoundTag> {
   private final TriFunction<Boolean, Provider, CompoundTag, T> creator;

   GuiSyncGlobalLayer(GuiSyncHolder holder, String name, TriFunction<Boolean, Provider, CompoundTag, T> creator) {
      super(holder, name);
      this.creator = creator;
   }

   public void receive(IGuiIntegratedParent parent, CompoundTag tag) {
      parent.openLayer((GuiLayer)this.creator.apply(parent.isClient(), parent.provider(), tag));
   }

   public T open(IGuiIntegratedParent parent, CompoundTag tag) {
      T layer = (T)this.creator.apply(parent.isClient(), parent.provider(), tag);
      parent.openLayer(layer);
      parent.send(new SyncPacket(this, tag));
      return layer;
   }
}
