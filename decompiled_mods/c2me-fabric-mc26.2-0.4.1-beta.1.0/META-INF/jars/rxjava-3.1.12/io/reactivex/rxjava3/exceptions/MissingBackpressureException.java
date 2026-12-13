package io.reactivex.rxjava3.exceptions;

public final class MissingBackpressureException extends RuntimeException {
   private static final long serialVersionUID = 8517344746016032542L;
   public static final String DEFAULT_MESSAGE = "Could not emit value due to lack of requests";

   public MissingBackpressureException() {
   }

   public MissingBackpressureException(String message) {
      super(message);
   }

   public static MissingBackpressureException createDefault() {
      return new MissingBackpressureException("Could not emit value due to lack of requests");
   }
}
