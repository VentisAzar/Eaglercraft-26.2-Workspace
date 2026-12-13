package io.reactivex.rxjava3.exceptions;

public final class QueueOverflowException extends RuntimeException {
   private static final long serialVersionUID = 8517344746016032542L;
   private static final String DEFAULT_MESSAGE = "Queue overflow due to illegal concurrent onNext calls or a bug in an operator";

   public QueueOverflowException() {
      this("Queue overflow due to illegal concurrent onNext calls or a bug in an operator");
   }

   public QueueOverflowException(String message) {
      super(message);
   }
}
