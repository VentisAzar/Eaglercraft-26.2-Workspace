package io.reactivex.rxjava3.exceptions;

import io.reactivex.rxjava3.annotations.NonNull;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CompositeException extends RuntimeException {
   private static final long serialVersionUID = 3026362227162912146L;
   private final List<Throwable> exceptions;
   private final String message;
   private Throwable cause;

   public CompositeException(@NonNull Throwable... exceptions) {
      this(exceptions == null ? Collections.singletonList(new NullPointerException("exceptions was null")) : Arrays.asList(exceptions));
   }

   public CompositeException(@NonNull Iterable<? extends Throwable> errors) {
      Set<Throwable> deDupedExceptions = new LinkedHashSet<>();
      if (errors != null) {
         for (Throwable ex : errors) {
            if (ex instanceof CompositeException) {
               deDupedExceptions.addAll(((CompositeException)ex).getExceptions());
            } else if (ex != null) {
               deDupedExceptions.add(ex);
            } else {
               deDupedExceptions.add(new NullPointerException("Throwable was null!"));
            }
         }
      } else {
         deDupedExceptions.add(new NullPointerException("errors was null"));
      }

      if (deDupedExceptions.isEmpty()) {
         throw new IllegalArgumentException("errors is empty");
      }

      List<Throwable> localExceptions = new ArrayList<>(deDupedExceptions);
      this.exceptions = Collections.unmodifiableList(localExceptions);
      this.message = this.exceptions.size() + " exceptions occurred. ";
   }

   @NonNull
   public List<Throwable> getExceptions() {
      return this.exceptions;
   }

   @NonNull
   @Override
   public String getMessage() {
      return this.message;
   }

   @NonNull
   @Override
   public synchronized Throwable getCause() {
      if (this.cause == null) {
         String separator = System.getProperty("line.separator");
         if (this.exceptions.size() > 1) {
            Map<Throwable, Boolean> seenCauses = new IdentityHashMap<>();
            StringBuilder aggregateMessage = new StringBuilder();
            aggregateMessage.append("Multiple exceptions (").append(this.exceptions.size()).append(")").append(separator);

            for (Throwable inner : this.exceptions) {
               for (int depth = 0; inner != null; depth++) {
                  for (int i = 0; i < depth; i++) {
                     aggregateMessage.append("  ");
                  }

                  aggregateMessage.append("|-- ");
                  aggregateMessage.append(inner.getClass().getCanonicalName()).append(": ");
                  String innerMessage = inner.getMessage();
                  if (innerMessage != null && innerMessage.contains(separator)) {
                     aggregateMessage.append(separator);

                     for (String line : innerMessage.split(separator)) {
                        for (int i = 0; i < depth + 2; i++) {
                           aggregateMessage.append("  ");
                        }

                        aggregateMessage.append(line).append(separator);
                     }
                  } else {
                     aggregateMessage.append(innerMessage);
                     aggregateMessage.append(separator);
                  }

                  for (int i = 0; i < depth + 2; i++) {
                     aggregateMessage.append("  ");
                  }

                  StackTraceElement[] st = inner.getStackTrace();
                  if (st.length > 0) {
                     aggregateMessage.append("at ").append(st[0]).append(separator);
                  }

                  if (seenCauses.containsKey(inner)) {
                     inner = inner.getCause();
                     if (inner != null) {
                        for (int i = 0; i < depth + 2; i++) {
                           aggregateMessage.append("  ");
                        }

                        aggregateMessage.append("|-- ");
                        aggregateMessage.append("(cause not expanded again) ");
                        aggregateMessage.append(inner.getClass().getCanonicalName()).append(": ");
                        aggregateMessage.append(inner.getMessage());
                        aggregateMessage.append(separator);
                     }
                     break;
                  }

                  seenCauses.put(inner, true);
                  inner = inner.getCause();
               }
            }

            this.cause = new CompositeException.ExceptionOverview(aggregateMessage.toString().trim());
         } else {
            this.cause = this.exceptions.get(0);
         }
      }

      return this.cause;
   }

   @Override
   public void printStackTrace() {
      this.printStackTrace(System.err);
   }

   @Override
   public void printStackTrace(PrintStream s) {
      this.printStackTrace(new CompositeException.WrappedPrintStream(s));
   }

   @Override
   public void printStackTrace(PrintWriter s) {
      this.printStackTrace(new CompositeException.WrappedPrintWriter(s));
   }

   private void printStackTrace(CompositeException.PrintStreamOrWriter output) {
      output.append(this).append("\n");

      for (StackTraceElement myStackElement : this.getStackTrace()) {
         output.append("\tat ").append(myStackElement).append("\n");
      }

      int i = 1;

      for (Throwable ex : this.exceptions) {
         output.append("  ComposedException ").append(i).append(" :\n");
         this.appendStackTrace(output, ex, "\t");
         i++;
      }

      output.append("\n");
   }

   private void appendStackTrace(CompositeException.PrintStreamOrWriter output, Throwable ex, String prefix) {
      output.append(prefix).append(ex).append('\n');

      for (StackTraceElement stackElement : ex.getStackTrace()) {
         output.append("\t\tat ").append(stackElement).append('\n');
      }

      if (ex.getCause() != null) {
         output.append("\tCaused by: ");
         this.appendStackTrace(output, ex.getCause(), "");
      }
   }

   public int size() {
      return this.exceptions.size();
   }

   static final class ExceptionOverview extends RuntimeException {
      private static final long serialVersionUID = 3875212506787802066L;

      ExceptionOverview(String message) {
         super(message);
      }

      @Override
      public synchronized Throwable fillInStackTrace() {
         return this;
      }
   }

   abstract static class PrintStreamOrWriter {
      abstract CompositeException.PrintStreamOrWriter append(Object o);
   }

   static final class WrappedPrintStream extends CompositeException.PrintStreamOrWriter {
      private final PrintStream printStream;

      WrappedPrintStream(PrintStream printStream) {
         this.printStream = printStream;
      }

      CompositeException.WrappedPrintStream append(Object o) {
         this.printStream.print(o);
         return this;
      }
   }

   static final class WrappedPrintWriter extends CompositeException.PrintStreamOrWriter {
      private final PrintWriter printWriter;

      WrappedPrintWriter(PrintWriter printWriter) {
         this.printWriter = printWriter;
      }

      CompositeException.WrappedPrintWriter append(Object o) {
         this.printWriter.print(o);
         return this;
      }
   }
}
