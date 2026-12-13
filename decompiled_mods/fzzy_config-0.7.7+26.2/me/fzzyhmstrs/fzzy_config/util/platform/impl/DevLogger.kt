package me.fzzyhmstrs.fzzy_config.util.platform.impl

import java.util.Arrays
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.Marker

internal class DevLogger(name: String) : Logger {
   private final val delegate: Logger

   init {
      this.delegate = LoggerFactory.getLogger(name)
   }

   public open fun getName(): String {
      val var10000: java.lang.String = this.delegate.getName()
      return var10000
   }

   public open fun isTraceEnabled(): Boolean {
      return this.delegate.isTraceEnabled()
   }

   public open fun isTraceEnabled(marker: Marker?): Boolean {
      return this.delegate.isTraceEnabled(marker)
   }

   public open fun trace(msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(msg)
      }
   }

   public open fun trace(format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(format, arg)
      }
   }

   public open fun trace(format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(format, arg1, arg2)
      }
   }

   public open fun trace(format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun trace(msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(msg, t)
      }
   }

   public open fun trace(marker: Marker?, msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(marker, msg)
      }
   }

   public open fun trace(marker: Marker?, format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(marker, format, arg)
      }
   }

   public open fun trace(marker: Marker?, format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(marker, format, arg1, arg2)
      }
   }

   public open fun trace(marker: Marker?, format: String?, vararg argArray: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(marker, format, Arrays.copyOf(argArray, argArray.length))
      }
   }

   public open fun trace(marker: Marker?, msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.trace(marker, msg, t)
      }
   }

   public open fun isDebugEnabled(): Boolean {
      return this.delegate.isDebugEnabled()
   }

   public open fun isDebugEnabled(marker: Marker?): Boolean {
      return this.delegate.isDebugEnabled(marker)
   }

   public open fun debug(msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(msg)
      }
   }

   public open fun debug(format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(format, arg)
      }
   }

   public open fun debug(format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(format, arg1, arg2)
      }
   }

   public open fun debug(format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun debug(msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(msg, t)
      }
   }

   public open fun debug(marker: Marker?, msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(marker, msg)
      }
   }

   public open fun debug(marker: Marker?, format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(marker, format, arg)
      }
   }

   public open fun debug(marker: Marker?, format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(marker, format, arg1, arg2)
      }
   }

   public open fun debug(marker: Marker?, format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(marker, format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun debug(marker: Marker?, msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.debug(marker, msg, t)
      }
   }

   public open fun isInfoEnabled(): Boolean {
      return this.delegate.isInfoEnabled()
   }

   public open fun isInfoEnabled(marker: Marker?): Boolean {
      return this.delegate.isInfoEnabled(marker)
   }

   public open fun info(msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(msg)
      }
   }

   public open fun info(format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(format, arg)
      }
   }

   public open fun info(format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(format, arg1, arg2)
      }
   }

   public open fun info(format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun info(msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(msg, t)
      }
   }

   public open fun info(marker: Marker?, msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(marker, msg)
      }
   }

   public open fun info(marker: Marker?, format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(marker, format, arg)
      }
   }

   public open fun info(marker: Marker?, format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(marker, format, arg1, arg2)
      }
   }

   public open fun info(marker: Marker?, format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(marker, format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun info(marker: Marker?, msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.info(marker, msg, t)
      }
   }

   public open fun isWarnEnabled(): Boolean {
      return this.delegate.isWarnEnabled()
   }

   public open fun isWarnEnabled(marker: Marker?): Boolean {
      return this.delegate.isWarnEnabled(marker)
   }

   public open fun warn(msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(msg)
      }
   }

   public open fun warn(format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(format, arg)
      }
   }

   public open fun warn(format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun warn(format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(format, arg1, arg2)
      }
   }

   public open fun warn(msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(msg, t)
      }
   }

   public open fun warn(marker: Marker?, msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(marker, msg)
      }
   }

   public open fun warn(marker: Marker?, format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(marker, format, arg)
      }
   }

   public open fun warn(marker: Marker?, format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(marker, format, arg1, arg2)
      }
   }

   public open fun warn(marker: Marker?, format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(marker, format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun warn(marker: Marker?, msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.warn(marker, msg, t)
      }
   }

   public open fun isErrorEnabled(): Boolean {
      return this.delegate.isErrorEnabled()
   }

   public open fun isErrorEnabled(marker: Marker?): Boolean {
      return this.delegate.isErrorEnabled(marker)
   }

   public open fun error(msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(msg)
      }
   }

   public open fun error(format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(format, arg)
      }
   }

   public open fun error(format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(format, arg1, arg2)
      }
   }

   public open fun error(format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun error(msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(msg, t)
      }
   }

   public open fun error(marker: Marker?, msg: String?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(marker, msg)
      }
   }

   public open fun error(marker: Marker?, format: String?, arg: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(marker, format, arg)
      }
   }

   public open fun error(marker: Marker?, format: String?, arg1: Any?, arg2: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(marker, format, arg1, arg2)
      }
   }

   public open fun error(marker: Marker?, format: String?, vararg arguments: Any?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(marker, format, Arrays.copyOf(arguments, arguments.length))
      }
   }

   public open fun error(marker: Marker?, msg: String?, t: Throwable?) {
      if (PlatformUtils.INSTANCE.isDev()) {
         this.delegate.error(marker, msg, t)
      }
   }
}
