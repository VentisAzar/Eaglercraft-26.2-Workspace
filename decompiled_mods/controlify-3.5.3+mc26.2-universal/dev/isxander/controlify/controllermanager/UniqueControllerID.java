package dev.isxander.controlify.controllermanager;

public interface UniqueControllerID {
   @Override
   boolean equals(Object obj);

   @Override
   String toString();

   @Override
   int hashCode();
}
