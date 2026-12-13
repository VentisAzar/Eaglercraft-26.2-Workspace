package io.reactivex.rxjava3.operators;

public interface QueueFuseable<T> extends SimpleQueue<T> {
   int NONE = 0;
   int SYNC = 1;
   int ASYNC = 2;
   int ANY = 3;
   int BOUNDARY = 4;

   int requestFusion(int mode);
}
