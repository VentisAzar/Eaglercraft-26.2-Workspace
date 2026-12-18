package glitchcore.event;

import net.minecraft.core.HolderLookup.Provider;

public class TagsUpdatedEvent extends Event {
   private final Provider lookupProvider;
   private final TagsUpdatedEvent.UpdateCause updateCause;

   public TagsUpdatedEvent(Provider lookupProvider, TagsUpdatedEvent.UpdateCause cause) {
      this.lookupProvider = lookupProvider;
      this.updateCause = cause;
   }

   public net.minecraft.core.HolderGetter.Provider getLookupProvider() {
      return this.lookupProvider;
   }

   public TagsUpdatedEvent.UpdateCause getUpdateCause() {
      return this.updateCause;
   }

   public enum UpdateCause {
      SERVER_DATA_LOAD,
      CLIENT_PACKET_RECEIVED;
   }
}
