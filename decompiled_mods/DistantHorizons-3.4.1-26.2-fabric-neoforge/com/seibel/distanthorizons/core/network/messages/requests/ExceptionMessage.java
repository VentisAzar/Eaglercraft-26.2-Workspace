package com.seibel.distanthorizons.core.network.messages.requests;

import com.seibel.distanthorizons.core.network.exceptions.RateLimitedException;
import com.seibel.distanthorizons.core.network.exceptions.RequestOutOfRangeException;
import com.seibel.distanthorizons.core.network.exceptions.RequestRejectedException;
import com.seibel.distanthorizons.core.network.exceptions.SectionRequiresSplittingException;
import com.seibel.distanthorizons.core.network.messages.AbstractTrackableMessage;
import com.seibel.distanthorizons.core.util.MoreObjects;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;

public class ExceptionMessage extends AbstractTrackableMessage {
   private static final List<Class<? extends Exception>> EXCEPTION_LIST = new ArrayList<Class<? extends Exception>>() {
      {
         this.add(RateLimitedException.class);
         this.add(RequestOutOfRangeException.class);
         this.add(RequestRejectedException.class);
         this.add(SectionRequiresSplittingException.class);
      }
   };
   public Exception exception;

   public ExceptionMessage() {
   }

   public ExceptionMessage(Exception exception) {
      this.exception = exception;
   }

   @Override
   protected void encodeInternal(ByteBuf out) {
      out.writeInt(EXCEPTION_LIST.indexOf(this.exception.getClass()));
      this.writeString(this.exception.getMessage(), out);
   }

   @Override
   protected void decodeInternal(ByteBuf in) throws Exception {
      int id = in.readInt();
      String message = this.readString(in);
      this.exception = EXCEPTION_LIST.get(id).getDeclaredConstructor(String.class).newInstance(message);
   }

   @Override
   public MoreObjects.ToStringHelper toStringHelper() {
      return super.toStringHelper().add("exception", this.exception);
   }
}
