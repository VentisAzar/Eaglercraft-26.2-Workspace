package com.ishland.c2me.rewrites.chunksystem.common.async_chunkio;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import org.slf4j.Logger;

public class ChunkIoMainThreadTaskUtils {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ThreadLocal<ArrayDeque<ReferenceArrayList<Runnable>>> deserializeStack = ThreadLocal.withInitial(ArrayDeque::new);
   private static final LinkedBlockingQueue<Runnable> mainThreadQueue = new LinkedBlockingQueue<>();

   public static void push(ReferenceArrayList<Runnable> queue) {
      if (queue == null) {
         throw new IllegalArgumentException("Queue cannot be null");
      }

      deserializeStack.get().push(queue);
   }

   public static void pop(ReferenceArrayList<Runnable> queue) {
      if (queue == null) {
         throw new IllegalArgumentException("Queue cannot be null");
      }

      ArrayDeque<ReferenceArrayList<Runnable>> stack = deserializeStack.get();
      if (stack.peek() != queue) {
         throw new IllegalStateException("Unexpected queue");
      }

      stack.pop();
   }

   public static void executeMain(Runnable command) {
      ArrayDeque<ReferenceArrayList<Runnable>> stack = deserializeStack.get();
      if (stack.isEmpty()) {
         command.run();
      } else {
         stack.peek().add(command);
      }
   }

   public static void drainQueue(ReferenceArrayList<Runnable> queue) {
      List<Throwable> throwableList = new ReferenceArrayList();
      ObjectListIterator exception = queue.iterator();

      while (exception.hasNext()) {
         Runnable command = (Runnable)exception.next();

         try {
            command.run();
         } catch (Throwable t) {
            throwableList.add(t);
         }
      }

      queue.clear();
      if (!throwableList.isEmpty()) {
         RuntimeException exceptionx = new RuntimeException("Exception occurred while executing main thread tasks");
         throwableList.forEach(exceptionx::addSuppressed);
         throw exceptionx;
      }
   }
}
