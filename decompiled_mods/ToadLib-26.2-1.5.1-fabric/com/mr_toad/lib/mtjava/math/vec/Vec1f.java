package com.mr_toad.lib.mtjava.math.vec;

import com.mr_toad.lib.mtjava.math.vec.base.FloatVec;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.floats.FloatLists;
import net.minecraft.util.Mth;

public class Vec1f implements FloatVec<Vec1f> {
   public static final Vec1f ZERO = new Vec1f();
   private float x;

   public Vec1f() {
      this(0.0F);
   }

   public Vec1f(float x) {
      this.x = x;
   }

   public float x() {
      return this.x;
   }

   public void setX(float x) {
      this.x = x;
   }

   public Vec1f set(int index, float value) {
      if (index == 0) {
         this.setX(value);
      }

      return this;
   }

   public Vec1f set(Vec1f other) {
      this.setX(other.x());
      return this;
   }

   public Vec1f set(float value) {
      this.setX(value);
      return this;
   }

   public Vec1f add(Vec1f other) {
      this.setX(this.x() + other.x());
      return this;
   }

   public Vec1f sub(Vec1f other) {
      this.setX(this.x() - other.x());
      return this;
   }

   public Vec1f mul(Vec1f other) {
      this.setX(this.x() * other.x());
      return this;
   }

   public Vec1f div(Vec1f other) {
      this.setX(this.x() / other.x());
      return this;
   }

   public Vec1f scale(float scalar) {
      this.setX(this.x() * scalar);
      return this;
   }

   public Vec1f min(Vec1f other) {
      this.setX(Math.min(this.x, other.x()));
      return this;
   }

   public Vec1f max(Vec1f other) {
      this.setX(Math.max(this.x, other.x()));
      return this;
   }

   public Vec1f abs() {
      this.setX(Mth.abs(this.x()));
      return this;
   }

   public Vec1f cross(Vec1f other) {
      return new Vec1f();
   }

   @Override
   public FloatList values() {
      return FloatLists.singleton(this.x());
   }

   @Override
   public float length() {
      return this.abs().x();
   }

   @Override
   public float lengthSqr() {
      return this.x() * this.x();
   }

   public float dist(Vec1f other) {
      return Mth.abs(this.x() - other.x());
   }

   public float distSqr(Vec1f other) {
      float i = this.dist(other);
      return i * i;
   }

   public float dot(Vec1f other) {
      return this.x() * other.x();
   }

   public Vec1f zero() {
      return ZERO;
   }

   public Vec1f create() {
      return new Vec1f();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof Vec1f other ? this.x() == other.x() : false;
      }
   }

   @Override
   public int hashCode() {
      return 31 + Mth.floor(this.x());
   }

   @Override
   public String toString() {
      return this.name();
   }
}
