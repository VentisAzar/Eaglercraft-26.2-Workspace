package squeek.appleskin.shadowed.blue.endless.jankson;

import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import squeek.appleskin.shadowed.blue.endless.jankson.api.Marshaller;
import squeek.appleskin.shadowed.blue.endless.jankson.impl.MarshallerImpl;
import squeek.appleskin.shadowed.blue.endless.jankson.impl.serializer.CommentSerializer;

public class JsonArray extends JsonElement implements List<JsonElement>, Iterable<JsonElement> {
   private List<JsonArray.Entry> entries = new ArrayList<>();
   protected Marshaller marshaller = MarshallerImpl.getFallback();

   public JsonArray() {
   }

   public <T> JsonArray(T[] ts, Marshaller marshaller) {
      this.marshaller = marshaller;

      for (T t : ts) {
         this.add(marshaller.serialize(t));
      }
   }

   public JsonArray(Collection<?> ts, Marshaller marshaller) {
      this.marshaller = marshaller;

      for (Object t : ts) {
         this.add(marshaller.serialize(t));
      }
   }

   public JsonElement get(int i) {
      return this.entries.get(i).value;
   }

   public String getString(int index, String defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asString() : defaultValue;
   }

   public boolean getBoolean(int index, boolean defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asBoolean(defaultValue) : defaultValue;
   }

   public byte getByte(int index, byte defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asByte(defaultValue) : defaultValue;
   }

   public char getChar(int index, char defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asChar(defaultValue) : defaultValue;
   }

   public short getShort(int index, short defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asShort(defaultValue) : defaultValue;
   }

   public int getInt(int index, int defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asInt(defaultValue) : defaultValue;
   }

   public long getLong(int index, long defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asLong(defaultValue) : defaultValue;
   }

   public float getFloat(int index, float defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asFloat(defaultValue) : defaultValue;
   }

   public double getDouble(int index, double defaultValue) {
      JsonElement elem = this.get(index);
      return elem != null && elem instanceof JsonPrimitive ? ((JsonPrimitive)elem).asDouble(defaultValue) : defaultValue;
   }

   public String getComment(int i) {
      return this.entries.get(i).getComment();
   }

   public void setComment(int i, String comment) {
      this.entries.get(i).setComment(comment);
   }

   @Override
   public String toJson(boolean comments, boolean newlines, int depth) {
      JsonGrammar grammar = JsonGrammar.builder().withComments(comments).printWhitespace(newlines).build();
      return this.toJson(grammar, depth);
   }

   @Override
   public void toJson(Writer writer, JsonGrammar grammar, int depth) throws IOException {
      int effectiveDepth = grammar.bareRootObject ? depth - 1 : depth;
      writer.append("[");
      if (this.entries.size() > 0) {
         if (grammar.printWhitespace) {
            writer.append('\n');
         } else {
            writer.append(' ');
         }
      }

      for (int i = 0; i < this.entries.size(); i++) {
         JsonArray.Entry entry = this.entries.get(i);
         if (grammar.printWhitespace) {
            for (int j = 0; j < effectiveDepth + 1; j++) {
               writer.append("\t");
            }
         }

         CommentSerializer.print(writer, entry.getComment(), effectiveDepth, grammar);
         writer.append(entry.value.toJson(grammar, depth + 1));
         if (grammar.printCommas) {
            if (i < this.entries.size() - 1 || grammar.printTrailingCommas) {
               writer.append(",");
               if (i < this.entries.size() - 1 && !grammar.printWhitespace) {
                  writer.append(' ');
               }
            }
         } else {
            writer.append(" ");
         }

         if (grammar.printWhitespace) {
            writer.append('\n');
         }
      }

      if (this.entries.size() > 0 && grammar.printWhitespace && depth > 0) {
         for (int j = 0; j < effectiveDepth; j++) {
            writer.append("\t");
         }
      }

      if (this.entries.size() > 0 && !grammar.printWhitespace) {
         writer.append(' ');
      }

      writer.append(']');
   }

   @Override
   public String toString() {
      return this.toJson(true, false, 0);
   }

   public boolean add(@Nonnull JsonElement e, String comment) {
      JsonArray.Entry entry = new JsonArray.Entry();
      entry.value = e;
      entry.setComment(comment);
      this.entries.add(entry);
      return true;
   }

   @Override
   public boolean equals(Object other) {
      if (other != null && other instanceof JsonArray) {
         List<JsonArray.Entry> a = this.entries;
         List<JsonArray.Entry> b = ((JsonArray)other).entries;
         if (a.size() != b.size()) {
            return false;
         }

         for (int i = 0; i < a.size(); i++) {
            JsonArray.Entry ae = a.get(i);
            JsonArray.Entry be = b.get(i);
            if (!ae.value.equals(be.value)) {
               return false;
            }

            if (!Objects.equals(ae.getComment(), be.getComment())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.entries.hashCode();
   }

   @Nullable
   public <E> E get(@Nonnull Class<E> clazz, int index) {
      JsonElement elem = this.get(index);
      return this.marshaller.marshall(clazz, elem);
   }

   public void setMarshaller(Marshaller marshaller) {
      this.marshaller = marshaller;
   }

   public Marshaller getMarshaller() {
      return this.marshaller;
   }

   public JsonArray clone() {
      JsonArray result = new JsonArray();
      result.marshaller = this.marshaller;

      for (JsonArray.Entry entry : this.entries) {
         result.add(entry.value.clone(), entry.getComment());
      }

      return result;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   public boolean add(@Nonnull JsonElement e) {
      JsonArray.Entry entry = new JsonArray.Entry();
      entry.value = e;
      this.entries.add(entry);
      return true;
   }

   @Override
   public boolean addAll(Collection<? extends JsonElement> c) {
      boolean result = false;

      for (JsonElement elem : c) {
         result |= this.add(elem);
      }

      return result;
   }

   @Override
   public void clear() {
      this.entries.clear();
   }

   @Override
   public boolean contains(Object o) {
      if (o != null && o instanceof JsonElement) {
         for (JsonArray.Entry entry : this.entries) {
            if (entry.value.equals(o)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public boolean containsAll(Collection<?> c) {
      for (Object o : c) {
         if (!this.contains(o)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   @Override
   public boolean remove(Object o) {
      for (int i = 0; i < this.entries.size(); i++) {
         JsonArray.Entry cur = this.entries.get(i);
         if (cur.value.equals(o)) {
            this.entries.remove(i);
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean removeAll(Collection<?> c) {
      throw new UnsupportedOperationException("removeAll not supported");
   }

   @Override
   public boolean retainAll(Collection<?> c) {
      throw new UnsupportedOperationException("retainAll not supported");
   }

   public JsonElement[] toArray() {
      JsonElement[] result = new JsonElement[this.entries.size()];

      for (int i = 0; i < this.entries.size(); i++) {
         result[i] = this.entries.get(i).value;
      }

      return result;
   }

   @Override
   public <T> T[] toArray(T[] a) {
      if (a.length < this.entries.size()) {
         a = (T[])(new Object[this.entries.size()]);
      }

      for (int i = 0; i < this.entries.size(); i++) {
         a[i] = (T)this.entries.get(i).value;
      }

      if (a.length > this.entries.size()) {
         a[this.entries.size()] = null;
      }

      return a;
   }

   @Override
   public Iterator<JsonElement> iterator() {
      return new JsonArray.EntryIterator(this.entries);
   }

   public void add(int index, JsonElement element) {
      this.entries.add(index, new JsonArray.Entry(element));
   }

   @Override
   public boolean addAll(int index, Collection<? extends JsonElement> elements) {
      if (elements.isEmpty()) {
         return false;
      }

      int i = index;

      for (JsonElement element : elements) {
         this.entries.add(i, new JsonArray.Entry(element));
         i++;
      }

      return true;
   }

   @Override
   public int indexOf(Object obj) {
      if (obj == null) {
         return -1;
      }

      for (int i = 0; i < this.entries.size(); i++) {
         JsonElement val = this.entries.get(i).value;
         if (val != null && val.equals(obj)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public int lastIndexOf(Object obj) {
      if (obj == null) {
         return -1;
      }

      for (int i = this.entries.size() - 1; i >= 0; i--) {
         JsonElement val = this.entries.get(i).value;
         if (val != null && val.equals(obj)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public ListIterator<JsonElement> listIterator() {
      return new JsonArray.EntryIterator(this.entries);
   }

   @Override
   public ListIterator<JsonElement> listIterator(int index) {
      return new JsonArray.EntryIterator(this.entries, index);
   }

   public JsonElement remove(int index) {
      return this.entries.remove(index).value;
   }

   public JsonElement set(int index, JsonElement element) {
      JsonArray.Entry cur = new JsonArray.Entry(element);
      JsonArray.Entry old = this.entries.get(index);
      if (old != null) {
         cur.setComment(old.getComment());
      }

      this.entries.set(index, cur);
      return old == null ? null : old.value;
   }

   @Override
   public List<JsonElement> subList(int arg0, int arg1) {
      throw new UnsupportedOperationException();
   }

   private static class Entry {
      String comment;
      JsonElement value;

      public Entry() {
      }

      public Entry(JsonElement value) {
         this.value = value;
      }

      @Override
      public boolean equals(Object other) {
         if (!(other instanceof JsonArray.Entry)) {
            return false;
         }

         JsonArray.Entry o = (JsonArray.Entry)other;
         return Objects.equals(this.comment, o.comment) && Objects.equals(this.value, o.value);
      }

      public String getComment() {
         return this.comment;
      }

      public void setComment(String comment) {
         if (comment != null && !comment.trim().isEmpty()) {
            this.comment = comment;
         } else {
            this.comment = null;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.comment, this.value);
      }
   }

   private static class EntryIterator implements ListIterator<JsonElement> {
      private final ListIterator<JsonArray.Entry> delegate;

      public EntryIterator(List<JsonArray.Entry> list) {
         this.delegate = list.listIterator();
      }

      public EntryIterator(List<JsonArray.Entry> list, int index) {
         this.delegate = list.listIterator(index);
      }

      @Override
      public boolean hasNext() {
         return this.delegate.hasNext();
      }

      public JsonElement next() {
         return this.delegate.next().value;
      }

      @Override
      public void remove() {
         this.delegate.remove();
      }

      public void add(JsonElement elem) {
         this.delegate.add(new JsonArray.Entry(elem));
      }

      @Override
      public boolean hasPrevious() {
         return this.delegate.hasPrevious();
      }

      @Override
      public int nextIndex() {
         return this.delegate.nextIndex();
      }

      public JsonElement previous() {
         return this.delegate.previous().value;
      }

      @Override
      public int previousIndex() {
         return this.delegate.previousIndex();
      }

      public void set(JsonElement obj) {
         this.delegate.set(new JsonArray.Entry(obj));
      }
   }
}
