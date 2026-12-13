module org.jctools.core {
   requires java.base;
   requires transitive static jdk.unsupported;

   exports org.jctools.maps;
   exports org.jctools.util;
   exports org.jctools.queues;
   exports org.jctools.queues.atomic;
   exports org.jctools.queues.atomic.unpadded;
   exports org.jctools.queues.unpadded;
   exports org.jctools.counters;
}
