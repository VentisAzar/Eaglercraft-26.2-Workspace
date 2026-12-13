package com.ibm.asyncutil.locks;

import java.lang.reflect.Field;
import java.security.AccessController;
import java.security.PrivilegedAction;
import sun.misc.Unsafe;

final class PlatformDependent {
   private PlatformDependent() {
   }

   public static boolean loadFence() {
      return PlatformDependent.AlternativeHolder.UNSAFE_PROVIDER.loadFence();
   }

   public static boolean storeFence() {
      return PlatformDependent.AlternativeHolder.UNSAFE_PROVIDER.storeFence();
   }

   public static boolean fullFence() {
      return PlatformDependent.AlternativeHolder.UNSAFE_PROVIDER.fullFence();
   }

   private static PlatformDependent.UnsafeProvider safeJavaImpl() {
      return PlatformDependent.AlternativeHolder.PureJavaAlternative.INSTANCE;
   }

   private static class AlternativeHolder {
      static final String UNSAFE_ALTERNATIVE_NAME = PlatformDependent.AlternativeHolder.class.getName() + "$UnsafeAlternative";
      static final PlatformDependent.UnsafeProvider UNSAFE_PROVIDER = getUnsafeProvider();

      static PlatformDependent.UnsafeProvider getUnsafeProvider() {
         try {
            Class<?> theClass = Class.forName(UNSAFE_ALTERNATIVE_NAME);
            return (PlatformDependent.UnsafeProvider)theClass.getEnumConstants()[0];
         } catch (Throwable t) {
            return PlatformDependent.safeJavaImpl();
         }
      }

      private enum PureJavaAlternative implements PlatformDependent.UnsafeProvider {
         INSTANCE;

         @Override
         public boolean loadFence() {
            return false;
         }

         @Override
         public boolean storeFence() {
            return false;
         }

         @Override
         public boolean fullFence() {
            return false;
         }
      }

      private enum UnsafeAlternative implements PlatformDependent.UnsafeProvider {
         INSTANCE;

         private static final Unsafe unsafe = (Unsafe)AccessController.doPrivileged(new PrivilegedAction<Object>() {
            @Override
            public Object run() {
               try {
                  Field f = Unsafe.class.getDeclaredField("theUnsafe");
                  f.setAccessible(true);
                  return f.get(null);
               } catch (NoSuchFieldException e) {
                  throw new Error(e);
               } catch (IllegalAccessException e) {
                  throw new Error(e);
               }
            }
         });

         @Override
         public boolean loadFence() {
            unsafe.loadFence();
            return true;
         }

         @Override
         public boolean storeFence() {
            unsafe.storeFence();
            return true;
         }

         @Override
         public boolean fullFence() {
            unsafe.fullFence();
            return true;
         }

         static {
            if (unsafe.arrayIndexScale(byte[].class) != 1) {
               throw new AssertionError();
            }
         }
      }
   }

   private interface UnsafeProvider {
      boolean loadFence();

      boolean storeFence();

      boolean fullFence();
   }
}
