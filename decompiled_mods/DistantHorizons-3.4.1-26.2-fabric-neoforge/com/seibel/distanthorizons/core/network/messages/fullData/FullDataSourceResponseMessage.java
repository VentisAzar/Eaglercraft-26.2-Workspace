package com.seibel.distanthorizons.core.network.messages.fullData;

import com.seibel.distanthorizons.core.multiplayer.fullData.FullDataPayload;
import com.seibel.distanthorizons.core.network.INetworkObject;
import com.seibel.distanthorizons.core.network.messages.AbstractTrackableMessage;
import com.seibel.distanthorizons.core.util.MoreObjects;
import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.Nullable;

public class FullDataSourceResponseMessage extends AbstractTrackableMessage {
   @Nullable
   public FullDataPayload payload;

   public FullDataSourceResponseMessage() {
   }

   public FullDataSourceResponseMessage(@Nullable FullDataPayload payload) {
      if (payload != null) {
         this.payload = payload;
      }
   }

   @Override
   public void encodeInternal(ByteBuf out) {
      if (this.writeOptional(out, this.payload)) {
         this.payload.encode(out);
      }
   }

   @Override
   public void decodeInternal(ByteBuf in) {
      this.payload = this.readOptional(in, () -> INetworkObject.decodeToInstance(new FullDataPayload(), in));
   }

   @Override
   public MoreObjects.ToStringHelper toStringHelper() {
      return super.toStringHelper().add("payload", this.payload);
   }
}
