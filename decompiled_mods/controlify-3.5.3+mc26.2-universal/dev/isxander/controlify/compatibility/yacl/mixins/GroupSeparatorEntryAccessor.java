package dev.isxander.controlify.compatibility.yacl.mixins;

import dev.isxander.yacl3.gui.OptionListWidget.Entry;
import dev.isxander.yacl3.gui.OptionListWidget.GroupSeparatorEntry;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GroupSeparatorEntry.class)
public interface GroupSeparatorEntryAccessor {
   @Accessor
   List<Entry> getChildEntries();
}
