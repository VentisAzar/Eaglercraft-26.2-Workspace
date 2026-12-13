package org.jctools.maps;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import org.jctools.util.RangeUtil;
import org.jctools.util.UnsafeAccess;

public class NonBlockingHashMapLong<TypeV> extends AbstractMap<Long, TypeV> implements ConcurrentMap<Long, TypeV>, Cloneable, Serializable {
   private static final long serialVersionUID = 1234123412341234124L;
   private static final int REPROBE_LIMIT = 10;
   private static final int _Obase = UnsafeAccess.UNSAFE.arrayBaseOffset(Object[].class);
   private static final int _Oscale = UnsafeAccess.UNSAFE.arrayIndexScale(Object[].class);
   private static final int _Lbase = UnsafeAccess.UNSAFE.arrayBaseOffset(long[].class);
   private static final int _Lscale = UnsafeAccess.UNSAFE.arrayIndexScale(long[].class);
   private static final long _chm_offset = UnsafeAccess.fieldOffset(NonBlockingHashMapLong.class, "_chm");
   private static final long _val_1_offset = UnsafeAccess.fieldOffset(NonBlockingHashMapLong.class, "_val_1");
   private transient NonBlockingHashMapLong.CHM _chm;
   private transient Object _val_1;
   private transient long _last_resize_milli;
   private final boolean _opt_for_space;
   private static final int MIN_SIZE_LOG = 4;
   private static final int MIN_SIZE = 16;
   private static final Object NO_MATCH_OLD = new Object();
   private static final Object MATCH_ANY = new Object();
   private static final Object TOMBSTONE = new Object();
   private static final NonBlockingHashMapLong.Prime TOMBPRIME = new NonBlockingHashMapLong.Prime(TOMBSTONE);
   private static final long NO_KEY = 0L;
   private transient ConcurrentAutoTable _reprobes = new ConcurrentAutoTable();

   private static long rawIndex(Object[] ary, int idx) {
      assert idx >= 0 && idx < ary.length;
      return _Obase + (long)idx * _Oscale;
   }

   private static long rawIndex(long[] ary, int idx) {
      assert idx >= 0 && idx < ary.length;
      return _Lbase + (long)idx * _Lscale;
   }

   private final boolean CAS(long offset, Object old, Object nnn) {
      return UnsafeAccess.UNSAFE.compareAndSwapObject(this, offset, old, nnn);
   }

   public final void print() {
      System.out.println("=========");
      print_impl(-99, 0L, this._val_1);
      this._chm.print();
      System.out.println("=========");
   }

   private static void print_impl(int i, long K, Object V) {
      String p = V instanceof NonBlockingHashMapLong.Prime ? "prime_" : "";
      Object V2 = NonBlockingHashMapLong.Prime.unbox(V);
      String VS = V2 == TOMBSTONE ? "tombstone" : V2.toString();
      System.out.println("[" + i + "]=(" + K + "," + p + VS + ")");
   }

   private void print2() {
      System.out.println("=========");
      print2_impl(-99, 0L, this._val_1);
      this._chm.print();
      System.out.println("=========");
   }

   private static void print2_impl(int i, long K, Object V) {
      if (V != null && NonBlockingHashMapLong.Prime.unbox(V) != TOMBSTONE) {
         print_impl(i, K, V);
      }
   }

   public long reprobes() {
      long r = this._reprobes.get();
      this._reprobes = new ConcurrentAutoTable();
      return r;
   }

   private static int reprobe_limit(int len) {
      return 10 + (len >> 4);
   }

   public NonBlockingHashMapLong() {
      this(16, true);
   }

   public NonBlockingHashMapLong(int initial_sz) {
      this(initial_sz, true);
   }

   public NonBlockingHashMapLong(boolean opt_for_space) {
      this(1, opt_for_space);
   }

   public NonBlockingHashMapLong(int initial_sz, boolean opt_for_space) {
      this._opt_for_space = opt_for_space;
      this.initialize(initial_sz);
   }

   private void initialize(int initial_sz) {
      RangeUtil.checkPositiveOrZero(initial_sz, "initial_sz");
      int i = 4;

      while (1 << i < initial_sz) {
         i++;
      }

      this._chm = new NonBlockingHashMapLong.CHM(this, new ConcurrentAutoTable(), i);
      this._val_1 = TOMBSTONE;
      this._last_resize_milli = System.currentTimeMillis();
   }

   @Override
   public int size() {
      return (this._val_1 == TOMBSTONE ? 0 : 1) + this._chm.size();
   }

   public boolean containsKey(long key) {
      return this.get(key) != null;
   }

   public boolean contains(Object val) {
      return this.containsValue(val);
   }

   public TypeV put(long key, TypeV val) {
      return this.putIfMatch(key, val, NO_MATCH_OLD);
   }

   public TypeV putIfAbsent(long key, TypeV val) {
      return this.putIfMatch(key, val, TOMBSTONE);
   }

   public TypeV remove(long key) {
      return this.putIfMatch(key, TOMBSTONE, NO_MATCH_OLD);
   }

   public boolean remove(long key, Object val) {
      return this.putIfMatch(key, TOMBSTONE, val) == val;
   }

   public TypeV replace(long key, TypeV val) {
      return this.putIfMatch(key, val, MATCH_ANY);
   }

   public boolean replace(long key, TypeV oldValue, TypeV newValue) {
      return this.putIfMatch(key, newValue, oldValue) == oldValue;
   }

   private TypeV putIfMatch(long key, Object newVal, Object oldVal) {
      if (oldVal == null || newVal == null) {
         throw new NullPointerException();
      }

      if (key != 0L) {
         Object res = this._chm.putIfMatch(key, newVal, oldVal);
         assert !(res instanceof NonBlockingHashMapLong.Prime);
         assert res != null;
         return (TypeV)(res == TOMBSTONE ? null : res);
      }

      Object curVal = this._val_1;
      if ((oldVal == NO_MATCH_OLD || curVal == oldVal || oldVal == MATCH_ANY && curVal != TOMBSTONE || oldVal.equals(curVal))
         && !this.CAS(_val_1_offset, curVal, newVal)) {
         curVal = this._val_1;
      }

      return (TypeV)(curVal == TOMBSTONE ? null : curVal);
   }

   @Override
   public void clear() {
      NonBlockingHashMapLong.CHM newchm = new NonBlockingHashMapLong.CHM(this, new ConcurrentAutoTable(), 4);

      while (!this.CAS(_chm_offset, this._chm, newchm)) {
      }

      this.CAS(_val_1_offset, this._val_1, TOMBSTONE);
   }

   public void clear(boolean large) {
      this._chm.clear();
      this.CAS(_val_1_offset, this._val_1, TOMBSTONE);
   }

   @Override
   public boolean containsValue(Object val) {
      if (val == null) {
         return false;
      }

      if (val == this._val_1) {
         return true;
      }

      for (TypeV V : this.values()) {
         if (V == val || V.equals(val)) {
            return true;
         }
      }

      return false;
   }

   public final TypeV get(long key) {
      if (key == 0L) {
         Object V = this._val_1;
         return (TypeV)(V == TOMBSTONE ? null : V);
      } else {
         Object V = this._chm.get_impl(key);
         assert !(V instanceof NonBlockingHashMapLong.Prime);
         assert V != TOMBSTONE;
         return (TypeV)V;
      }
   }

   @Override
   public TypeV get(Object key) {
      return key instanceof Long ? this.get(((Long)key).longValue()) : null;
   }

   @Override
   public TypeV remove(Object key) {
      return key instanceof Long ? this.remove(((Long)key).longValue()) : null;
   }

   @Override
   public boolean remove(Object key, Object Val) {
      return key instanceof Long && this.remove(((Long)key).longValue(), Val);
   }

   @Override
   public boolean containsKey(Object key) {
      return key instanceof Long && this.containsKey(((Long)key).longValue());
   }

   public TypeV putIfAbsent(Long key, TypeV val) {
      return this.putIfAbsent(key.longValue(), val);
   }

   public TypeV replace(Long key, TypeV Val) {
      return this.replace(key.longValue(), Val);
   }

   public TypeV put(Long key, TypeV val) {
      return this.put(key.longValue(), val);
   }

   public boolean replace(Long key, TypeV oldValue, TypeV newValue) {
      return this.replace(key.longValue(), oldValue, newValue);
   }

   private void help_copy() {
      NonBlockingHashMapLong.CHM topchm = this._chm;
      if (topchm._newchm != null) {
         topchm.help_copy_impl(false);
      }
   }

   private static final int hash(long h) {
      h ^= h >>> 20 ^ h >>> 12;
      h ^= h >>> 7 ^ h >>> 4;
      h += h << 7;
      return (int)h;
   }

   public Enumeration<TypeV> elements() {
      return new NonBlockingHashMapLong.SnapshotV();
   }

   @Override
   public Collection<TypeV> values() {
      return new AbstractCollection<TypeV>() {
         @Override
         public void clear() {
            NonBlockingHashMapLong.this.clear();
         }

         @Override
         public int size() {
            return NonBlockingHashMapLong.this.size();
         }

         @Override
         public boolean contains(Object v) {
            return NonBlockingHashMapLong.this.containsValue(v);
         }

         @Override
         public Iterator<TypeV> iterator() {
            return NonBlockingHashMapLong.this.new SnapshotV();
         }
      };
   }

   public Enumeration<Long> keys() {
      return new NonBlockingHashMapLong.IteratorLong();
   }

   @Override
   public Set<Long> keySet() {
      return new AbstractSet<Long>() {
         @Override
         public void clear() {
            NonBlockingHashMapLong.this.clear();
         }

         @Override
         public int size() {
            return NonBlockingHashMapLong.this.size();
         }

         @Override
         public boolean contains(Object k) {
            return NonBlockingHashMapLong.this.containsKey(k);
         }

         @Override
         public boolean remove(Object k) {
            return NonBlockingHashMapLong.this.remove(k) != null;
         }

         public NonBlockingHashMapLong<TypeV>.IteratorLong iterator() {
            return NonBlockingHashMapLong.this.new IteratorLong();
         }
      };
   }

   public long[] keySetLong() {
      long[] dom = new long[this.size()];
      NonBlockingHashMapLong<TypeV>.IteratorLong i = (NonBlockingHashMapLong.IteratorLong)this.keySet().iterator();
      int j = 0;

      while (j < dom.length && i.hasNext()) {
         dom[j++] = i.nextLong();
      }

      return dom;
   }

   @Override
   public Set<Entry<Long, TypeV>> entrySet() {
      return new AbstractSet<Entry<Long, TypeV>>() {
         @Override
         public void clear() {
            NonBlockingHashMapLong.this.clear();
         }

         @Override
         public int size() {
            return NonBlockingHashMapLong.this.size();
         }

         @Override
         public boolean remove(Object o) {
            if (!(o instanceof Entry)) {
               return false;
            }

            Entry<?, ?> e = (Entry<?, ?>)o;
            return NonBlockingHashMapLong.this.remove(e.getKey(), e.getValue());
         }

         @Override
         public boolean contains(Object o) {
            if (!(o instanceof Entry)) {
               return false;
            }

            Entry<?, ?> e = (Entry<?, ?>)o;
            TypeV v = (TypeV)NonBlockingHashMapLong.this.get(e.getKey());
            return v != null && v.equals(e.getValue());
         }

         @Override
         public Iterator<Entry<Long, TypeV>> iterator() {
            return NonBlockingHashMapLong.this.new SnapshotE();
         }
      };
   }

   private void writeObject(ObjectOutputStream s) throws IOException {
      s.defaultWriteObject();

      for (long K : this.keySet()) {
         Object V = this.get(K);
         s.writeLong(K);
         s.writeObject(V);
      }

      s.writeLong(0L);
      s.writeObject(null);
   }

   private void readObject(ObjectInputStream s) throws IOException, ClassNotFoundException {
      s.defaultReadObject();
      this.initialize(16);

      while (true) {
         long K = s.readLong();
         TypeV V = (TypeV)s.readObject();
         if (K == 0L && V == null) {
            return;
         }

         this.put(K, V);
      }
   }

   public NonBlockingHashMapLong<TypeV> clone() {
      try {
         NonBlockingHashMapLong<TypeV> t = (NonBlockingHashMapLong<TypeV>)super.clone();
         t.clear();

         for (long K : this.keySetLong()) {
            t.put(K, this.get(K));
         }

         return t;
      } catch (CloneNotSupportedException e) {
         throw new InternalError();
      }
   }

   private static final class CHM implements Serializable {
      final NonBlockingHashMapLong _nbhml;
      private ConcurrentAutoTable _size;
      private ConcurrentAutoTable _slots;
      volatile NonBlockingHashMapLong.CHM _newchm;
      private static final AtomicReferenceFieldUpdater<NonBlockingHashMapLong.CHM, NonBlockingHashMapLong.CHM> _newchmUpdater = AtomicReferenceFieldUpdater.newUpdater(
         NonBlockingHashMapLong.CHM.class, NonBlockingHashMapLong.CHM.class, "_newchm"
      );
      volatile long _resizers;
      private static final AtomicLongFieldUpdater<NonBlockingHashMapLong.CHM> _resizerUpdater = AtomicLongFieldUpdater.newUpdater(
         NonBlockingHashMapLong.CHM.class, "_resizers"
      );
      final long[] _keys;
      final Object[] _vals;
      volatile long _copyIdx = 0L;
      private static final AtomicLongFieldUpdater<NonBlockingHashMapLong.CHM> _copyIdxUpdater = AtomicLongFieldUpdater.newUpdater(
         NonBlockingHashMapLong.CHM.class, "_copyIdx"
      );
      volatile long _copyDone = 0L;
      private static final AtomicLongFieldUpdater<NonBlockingHashMapLong.CHM> _copyDoneUpdater = AtomicLongFieldUpdater.newUpdater(
         NonBlockingHashMapLong.CHM.class, "_copyDone"
      );

      public int size() {
         return (int)this._size.get();
      }

      public int slots() {
         return (int)this._slots.get();
      }

      boolean CAS_newchm(NonBlockingHashMapLong.CHM newchm) {
         return _newchmUpdater.compareAndSet(this, null, newchm);
      }

      private boolean CAS_key(int idx, long old, long key) {
         return UnsafeAccess.UNSAFE.compareAndSwapLong(this._keys, NonBlockingHashMapLong.rawIndex(this._keys, idx), old, key);
      }

      private boolean CAS_val(int idx, Object old, Object val) {
         return UnsafeAccess.UNSAFE.compareAndSwapObject(this._vals, NonBlockingHashMapLong.rawIndex(this._vals, idx), old, val);
      }

      CHM(NonBlockingHashMapLong nbhml, ConcurrentAutoTable size, int logsize) {
         this._nbhml = nbhml;
         this._size = size;
         this._slots = new ConcurrentAutoTable();
         this._keys = new long[1 << logsize];
         this._vals = new Object[1 << logsize];
      }

      void clear() {
         this._size = new ConcurrentAutoTable();
         this._slots = new ConcurrentAutoTable();
         Arrays.fill(this._keys, 0L);
         Arrays.fill(this._vals, null);
      }

      private void print() {
         for (int i = 0; i < this._keys.length; i++) {
            long K = this._keys[i];
            if (K != 0L) {
               NonBlockingHashMapLong.print_impl(i, K, this._vals[i]);
            }
         }

         NonBlockingHashMapLong.CHM newchm = this._newchm;
         if (newchm != null) {
            System.out.println("----");
            newchm.print();
         }
      }

      private void print2() {
         for (int i = 0; i < this._keys.length; i++) {
            long K = this._keys[i];
            if (K != 0L) {
               NonBlockingHashMapLong.print2_impl(i, K, this._vals[i]);
            }
         }

         NonBlockingHashMapLong.CHM newchm = this._newchm;
         if (newchm != null) {
            System.out.println("----");
            newchm.print2();
         }
      }

      private Object get_impl(long key) {
         int hash = NonBlockingHashMapLong.hash(key);
         int len = this._keys.length;
         int idx = hash & len - 1;
         int reprobe_cnt = 0;

         while (true) {
            long K = this._keys[idx];
            Object V = this._vals[idx];
            if (K == 0L) {
               return null;
            }

            if (key == K) {
               if (!(V instanceof NonBlockingHashMapLong.Prime)) {
                  if (V == NonBlockingHashMapLong.TOMBSTONE) {
                     return null;
                  }

                  NonBlockingHashMapLong.CHM newchm = this._newchm;
                  return V;
               }

               return this.copy_slot_and_check(idx, key).get_impl(key);
            }

            if (++reprobe_cnt >= NonBlockingHashMapLong.reprobe_limit(len)) {
               return this._newchm == null ? null : this.copy_slot_and_check(idx, key).get_impl(key);
            }

            idx = idx + 1 & len - 1;
         }
      }

      private Object putIfMatch(long key, Object putval, Object expVal) {
         int hash = NonBlockingHashMapLong.hash(key);
         assert putval != null;
         assert !(putval instanceof NonBlockingHashMapLong.Prime);
         assert !(expVal instanceof NonBlockingHashMapLong.Prime);
         int len = this._keys.length;
         int idx = hash & len - 1;
         int reprobe_cnt = 0;

         Object V;
         while (true) {
            V = this._vals[idx];
            long K = this._keys[idx];
            if (K == 0L) {
               if (putval == NonBlockingHashMapLong.TOMBSTONE) {
                  return NonBlockingHashMapLong.TOMBSTONE;
               }

               if (expVal == NonBlockingHashMapLong.MATCH_ANY) {
                  return NonBlockingHashMapLong.TOMBSTONE;
               }

               if (this.CAS_key(idx, 0L, key)) {
                  this._slots.add(1L);
                  break;
               }

               K = this._keys[idx];
               assert K != 0L;
            }

            if (K == key) {
               break;
            }

            if (++reprobe_cnt >= NonBlockingHashMapLong.reprobe_limit(len)) {
               NonBlockingHashMapLong.CHM newchm = this.resize();
               if (expVal != null) {
                  this._nbhml.help_copy();
               }

               return newchm.putIfMatch(key, putval, expVal);
            }

            idx = idx + 1 & len - 1;
         }

         while (putval != V) {
            if ((V != null || !this.tableFull(reprobe_cnt, len)) && !(V instanceof NonBlockingHashMapLong.Prime)) {
               if (expVal == NonBlockingHashMapLong.NO_MATCH_OLD
                  || V == expVal
                  || expVal == NonBlockingHashMapLong.MATCH_ANY && V != NonBlockingHashMapLong.TOMBSTONE && V != null
                  || V == null && expVal == NonBlockingHashMapLong.TOMBSTONE
                  || expVal != null && expVal.equals(V)) {
                  if (this.CAS_val(idx, V, putval)) {
                     if (expVal != null) {
                        if ((V == null || V == NonBlockingHashMapLong.TOMBSTONE) && putval != NonBlockingHashMapLong.TOMBSTONE) {
                           this._size.add(1L);
                        }

                        if (V != null && V != NonBlockingHashMapLong.TOMBSTONE && putval == NonBlockingHashMapLong.TOMBSTONE) {
                           this._size.add(-1L);
                        }
                     }

                     return V == null && expVal != null ? NonBlockingHashMapLong.TOMBSTONE : V;
                  }

                  V = this._vals[idx];
                  if (V instanceof NonBlockingHashMapLong.Prime) {
                     return this.copy_slot_and_check(idx, expVal).putIfMatch(key, putval, expVal);
                  }

                  int var13 = NonBlockingHashMap.DUMMY_VOLATILE;
                  continue;
               }

               return V == null ? NonBlockingHashMapLong.TOMBSTONE : V;
            }

            this.resize();
            return this.copy_slot_and_check(idx, expVal).putIfMatch(key, putval, expVal);
         }

         return V;
      }

      private boolean tableFull(int reprobe_cnt, int len) {
         return reprobe_cnt >= 10 && (reprobe_cnt >= NonBlockingHashMapLong.reprobe_limit(len) || this._slots.estimate_get() >= len >> 1);
      }

      private NonBlockingHashMapLong.CHM resize() {
         NonBlockingHashMapLong.CHM newchm = this._newchm;
         if (newchm != null) {
            return newchm;
         }

         int oldlen = this._keys.length;
         int sz = this.size();
         int newsz = sz;
         if (this._nbhml._opt_for_space) {
            if (sz >= oldlen >> 1) {
               newsz = oldlen << 1;
            }
         } else if (sz >= oldlen >> 2) {
            newsz = oldlen << 1;
            if (sz >= oldlen >> 1) {
               newsz = oldlen << 2;
            }
         }

         long tm = System.currentTimeMillis();
         if (newsz <= oldlen && tm <= this._nbhml._last_resize_milli + 10000L) {
            newsz = oldlen << 1;
         }

         if (newsz < oldlen) {
            newsz = oldlen;
         }

         int log2 = 4;

         while (1 << log2 < newsz) {
            log2++;
         }

         long len = (1L << log2 << 1) + 2L;
         if ((int)len != len) {
            log2 = 30;
            len = (1L << log2) + 2L;
            if (sz > (len >> 2) + (len >> 1)) {
               throw new RuntimeException("Table is full.");
            }
         }

         long r = this._resizers;

         while (!_resizerUpdater.compareAndSet(this, r, r + 1L)) {
            r = this._resizers;
         }

         long megs = (1L << log2 << 1) + 8L << 3 >> 20;
         if (r >= 2L && megs > 0L) {
            newchm = this._newchm;
            if (newchm != null) {
               return newchm;
            }

            try {
               Thread.sleep(megs);
            } catch (Exception var15) {
            }
         }

         newchm = this._newchm;
         if (newchm != null) {
            return newchm;
         }

         newchm = new NonBlockingHashMapLong.CHM(this._nbhml, this._size, log2);
         if (this._newchm != null) {
            return this._newchm;
         }

         if (!this.CAS_newchm(newchm)) {
            newchm = this._newchm;
         }

         return newchm;
      }

      private void help_copy_impl(boolean copy_all) {
         NonBlockingHashMapLong.CHM newchm = this._newchm;
         assert newchm != null;
         int oldlen = this._keys.length;
         int MIN_COPY_WORK = Math.min(oldlen, 1024);
         int panic_start = -1;
         int copyidx = -9999;

         while (this._copyDone < oldlen) {
            if (panic_start == -1) {
               copyidx = (int)this._copyIdx;

               while (copyidx < oldlen << 1 && !_copyIdxUpdater.compareAndSet(this, copyidx, copyidx + MIN_COPY_WORK)) {
                  copyidx = (int)this._copyIdx;
               }

               if (copyidx >= oldlen << 1) {
                  panic_start = copyidx;
               }
            }

            int workdone = 0;

            for (int i = 0; i < MIN_COPY_WORK; i++) {
               if (this.copy_slot(copyidx + i & oldlen - 1)) {
                  workdone++;
               }
            }

            if (workdone > 0) {
               this.copy_check_and_promote(workdone);
            }

            copyidx += MIN_COPY_WORK;
            if (!copy_all && panic_start == -1) {
               return;
            }
         }

         this.copy_check_and_promote(0);
      }

      private NonBlockingHashMapLong.CHM copy_slot_and_check(int idx, Object should_help) {
         assert this._newchm != null;
         if (this.copy_slot(idx)) {
            this.copy_check_and_promote(1);
         }

         if (should_help != null) {
            this._nbhml.help_copy();
         }

         return this._newchm;
      }

      private void copy_check_and_promote(int workdone) {
         int oldlen = this._keys.length;
         long copyDone = this._copyDone;
         long nowDone = copyDone + workdone;
         assert nowDone <= oldlen;
         if (workdone > 0) {
            while (!_copyDoneUpdater.compareAndSet(this, copyDone, nowDone)) {
               copyDone = this._copyDone;
               nowDone = copyDone + workdone;
               assert nowDone <= oldlen;
            }
         }

         if (nowDone == oldlen && this._nbhml._chm == this && this._nbhml.CAS(NonBlockingHashMapLong._chm_offset, this, this._newchm)) {
            this._nbhml._last_resize_milli = System.currentTimeMillis();
         }
      }

      private boolean copy_slot(int idx) {
         long key;
         while ((key = this._keys[idx]) == 0L) {
            this.CAS_key(idx, 0L, idx + this._keys.length);
         }

         Object oldval;
         for (oldval = this._vals[idx]; !(oldval instanceof NonBlockingHashMapLong.Prime); oldval = this._vals[idx]) {
            NonBlockingHashMapLong.Prime box = oldval != null && oldval != NonBlockingHashMapLong.TOMBSTONE
               ? new NonBlockingHashMapLong.Prime(oldval)
               : NonBlockingHashMapLong.TOMBPRIME;
            if (this.CAS_val(idx, oldval, box)) {
               if (box == NonBlockingHashMapLong.TOMBPRIME) {
                  return true;
               }

               oldval = box;
               break;
            }
         }

         if (oldval == NonBlockingHashMapLong.TOMBPRIME) {
            return false;
         }

         Object old_unboxed = ((NonBlockingHashMapLong.Prime)oldval)._V;
         assert old_unboxed != NonBlockingHashMapLong.TOMBSTONE;
         boolean copied_into_new = this._newchm.putIfMatch(key, old_unboxed, null) == null;

         while (oldval != NonBlockingHashMapLong.TOMBPRIME && !this.CAS_val(idx, oldval, NonBlockingHashMapLong.TOMBPRIME)) {
            oldval = this._vals[idx];
         }

         return copied_into_new;
      }
   }

   public class IteratorLong implements Iterator<Long>, Enumeration<Long> {
      private final NonBlockingHashMapLong<TypeV>.SnapshotV _ss = NonBlockingHashMapLong.this.new SnapshotV();

      @Override
      public void remove() {
         this._ss.removeKey();
      }

      public Long next() {
         this._ss.next();
         return this._ss._prevK;
      }

      public long nextLong() {
         this._ss.next();
         return this._ss._prevK;
      }

      @Override
      public boolean hasNext() {
         return this._ss.hasNext();
      }

      public Long nextElement() {
         return this.next();
      }

      @Override
      public boolean hasMoreElements() {
         return this.hasNext();
      }
   }

   private class NBHMLEntry extends AbstractEntry<Long, TypeV> {
      NBHMLEntry(Long k, TypeV v) {
         super(k, v);
      }

      @Override
      public TypeV setValue(TypeV val) {
         if (val == null) {
            throw new NullPointerException();
         }

         this._val = val;
         return NonBlockingHashMapLong.this.put(this._key, val);
      }
   }

   private static final class Prime {
      final Object _V;

      Prime(Object V) {
         this._V = V;
      }

      static Object unbox(Object V) {
         return V instanceof NonBlockingHashMapLong.Prime ? ((NonBlockingHashMapLong.Prime)V)._V : V;
      }
   }

   private class SnapshotE implements Iterator<Entry<Long, TypeV>> {
      final NonBlockingHashMapLong<TypeV>.SnapshotV _ss = NonBlockingHashMapLong.this.new SnapshotV();

      public SnapshotE() {
      }

      @Override
      public void remove() {
         this._ss.removeKey();
      }

      public Entry<Long, TypeV> next() {
         this._ss.next();
         return NonBlockingHashMapLong.this.new NBHMLEntry(this._ss._prevK, this._ss._prevV);
      }

      @Override
      public boolean hasNext() {
         return this._ss.hasNext();
      }
   }

   private class SnapshotV implements Iterator<TypeV>, Enumeration<TypeV> {
      final NonBlockingHashMapLong.CHM _sschm;
      private int _idx;
      private long _nextK;
      private long _prevK;
      private Object _nextV;
      private Object _prevV;

      public SnapshotV() {
         while (true) {
            NonBlockingHashMapLong.CHM topchm = NonBlockingHashMapLong.this._chm;
            if (topchm._newchm == null) {
               this._sschm = topchm;
               this._idx = -1;
               this.next();
               return;
            }

            topchm.help_copy_impl(true);
         }
      }

      int length() {
         return this._sschm._keys.length;
      }

      long key(int idx) {
         return this._sschm._keys[idx];
      }

      @Override
      public boolean hasNext() {
         return this._nextV != null;
      }

      @Override
      public TypeV next() {
         if (this._idx != -1 && this._nextV == null) {
            throw new NoSuchElementException();
         }

         this._prevK = this._nextK;
         this._prevV = this._nextV;
         this._nextV = null;
         if (this._idx == -1) {
            this._idx = 0;
            this._nextK = 0L;
            if ((this._nextV = NonBlockingHashMapLong.this.get(this._nextK)) != null) {
               return (TypeV)this._prevV;
            }
         }

         while (this._idx < this.length()) {
            this._nextK = this.key(this._idx++);
            if (this._nextK != 0L && (this._nextV = NonBlockingHashMapLong.this.get(this._nextK)) != null) {
               break;
            }
         }

         return (TypeV)this._prevV;
      }

      public void removeKey() {
         if (this._prevV == null) {
            throw new IllegalStateException();
         }

         NonBlockingHashMapLong.this.putIfMatch(this._prevK, NonBlockingHashMapLong.TOMBSTONE, NonBlockingHashMapLong.NO_MATCH_OLD);
         this._prevV = null;
      }

      @Override
      public void remove() {
         this.removeKey();
      }

      @Override
      public TypeV nextElement() {
         return (TypeV)this.next();
      }

      @Override
      public boolean hasMoreElements() {
         return this.hasNext();
      }
   }
}
