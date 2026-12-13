package team.creative.creativecore.common.util.math.geo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import team.creative.creativecore.client.render.box.QuadGeneratorContext;
import team.creative.creativecore.common.util.math.Maths;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.utils.BooleanUtils;
import team.creative.creativecore.common.util.math.vec.Vec3d;
import team.creative.creativecore.common.util.math.vec.Vec3f;

public class VectorFan {
   public static final float EPSILON = 1.0E-4F;
   protected Vec3f[] coords;

   public static boolean isInside(List<NormalPlaneF> shape, Vec3f before, Vec3f vec, Boolean beforeOutside, Boolean outside, int currentPlane) {
      if (BooleanUtils.isFalse(beforeOutside)) {
         if (outside == null) {
            return isInside(shape, vec, currentPlane);
         }

         if (outside) {
            Vec3f intersection = shape.get(currentPlane).intersect(before, vec);
            return intersection != null && isInside(shape, intersection, currentPlane);
         }
      } else if (BooleanUtils.isFalse(outside)) {
         if (beforeOutside == null) {
            return isInside(shape, before, currentPlane);
         }

         if (beforeOutside) {
            Vec3f intersection = shape.get(currentPlane).intersect(before, vec);
            return intersection != null && isInside(shape, intersection, currentPlane);
         }
      }

      return false;
   }

   public static boolean isInside(List<NormalPlaneF> shape, Vec3f vec, int toSkip) {
      for (int i = 0; i < shape.size(); i++) {
         if (i != toSkip && !BooleanUtils.isFalse(shape.get(i).isInFront(vec, 1.0E-4F))) {
            return false;
         }
      }

      return true;
   }

   private static boolean isPointBetween(Vec3f start, Vec3f end, Vec3f between) {
      float x = (end.y - start.y) * (between.z - start.z) - (end.z - start.z) * (between.y - start.y);
      float y = (between.x - start.x) * (end.z - start.z) - (between.z - start.z) * (end.x - start.x);
      float z = (end.x - start.x) * (between.y - start.y) - (end.y - start.y) * (between.x - start.x);
      float test = Math.abs(x) + Math.abs(y) + Math.abs(z);
      return Math.abs(test) < 1.0E-4F;
   }

   public VectorFan(Vec3f[] coords) {
      this.coords = coords;
   }

   public Vec3f[] getCoords() {
      return this.coords;
   }

   public Vec3f get(int index) {
      return this.coords[index];
   }

   public int count() {
      return this.coords.length;
   }

   public Vec3f[] cutMinMax(Axis one, Axis two, Axis axis, float minOne, float minTwo, float maxOne, float maxTwo) {
      NormalPlaneF[] planes = new NormalPlaneF[]{
         new NormalPlaneF(one, minOne, one.facing(false)),
         new NormalPlaneF(one, maxOne, one.facing(true)),
         new NormalPlaneF(two, minTwo, two.facing(false)),
         new NormalPlaneF(two, maxTwo, two.facing(true))
      };
      VectorFan result = this.copy();
      return result.cutWithoutCopy(planes) ? result.coords : null;
   }

   public boolean doMinMaxLate() {
      return false;
   }

   public boolean doSimpleRendering() {
      return false;
   }

   public void add(List<Vec3f> list, Vec3f toAdd) {
      if (list.isEmpty() || !list.get(list.size() - 1).equals(toAdd)) {
         if (list.size() > 1 && isPointBetween(list.get(list.size() - 2), toAdd, list.get(list.size() - 1))) {
            list.set(list.size() - 1, toAdd);
         } else {
            list.add(toAdd);
         }
      }
   }

   public void set(VectorFan fan) {
      this.set(fan.coords);
   }

   public void set(Vec3f[] coords) {
      this.coords = new Vec3f[coords.length];
      System.arraycopy(coords, 0, this.coords, 0, coords.length);
   }

   public boolean cutWithoutCopy(NormalPlaneF[] planes) {
      for (int i = 0; i < planes.length; i++) {
         this.cutWithoutCopy(planes[i]);
         if (this.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public boolean cutWithoutCopy(NormalPlaneD[] planes) {
      for (int i = 0; i < planes.length; i++) {
         this.cutWithoutCopy(planes[i]);
         if (this.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void cutWithoutCopy(NormalPlaneF plane) {
      this.cutInternal(plane, false);
   }

   public void cutWithoutCopy(NormalPlaneD plane) {
      this.cutInternal(plane.toFloat(), false);
   }

   public boolean isEmpty() {
      return this.coords == null;
   }

   protected VectorFan cutInternal(NormalPlaneF plane, boolean copy) {
      boolean allTheSame = true;
      Boolean allValue = null;
      Boolean[] cutted = new Boolean[this.coords.length];

      for (int i = 0; i < cutted.length; i++) {
         cutted[i] = plane.isInFront(this.coords[i]);
         if (cutted[i] != null) {
            cutted[i] = !cutted[i];
         }

         if (allTheSame) {
            if (i == 0) {
               allValue = cutted[i];
            } else if (allValue == null) {
               allValue = cutted[i];
            } else if (allValue != cutted[i] && cutted[i] != null) {
               allTheSame = false;
            }
         }
      }

      if (!allTheSame) {
         List<Vec3f> right = new ArrayList<>();
         Boolean beforeCutted = cutted[cutted.length - 1];
         Vec3f beforeVec = this.coords[this.coords.length - 1];

         for (int i = 0; i < this.coords.length; i++) {
            Vec3f vec = this.coords[i];
            if (BooleanUtils.isTrue(cutted[i])) {
               if (BooleanUtils.isFalse(beforeCutted)) {
                  Vec3f intersection = plane.intersect(vec, beforeVec);
                  if (intersection != null) {
                     right.add(intersection);
                  }
               }

               right.add(vec.copy());
            } else if (BooleanUtils.isFalse(cutted[i])) {
               if (BooleanUtils.isTrue(beforeCutted)) {
                  Vec3f intersection = plane.intersect(vec, beforeVec);
                  if (intersection != null) {
                     right.add(intersection);
                  }
               }
            } else {
               right.add(vec.copy());
            }

            beforeCutted = cutted[i];
            beforeVec = vec;
         }

         if (isPointBetween(right.get(right.size() - 2), right.get(0), right.get(right.size() - 1))) {
            right.remove(right.size() - 1);
         }

         if (right.size() >= 3 && isPointBetween(right.get(right.size() - 1), right.get(1), right.get(0))) {
            right.remove(0);
         }

         if (right.size() < 3) {
            if (!copy) {
               this.coords = null;
            }

            return null;
         } else {
            if (copy) {
               return new VectorFan(right.toArray(new Vec3f[0]));
            }

            this.coords = right.toArray(new Vec3f[0]);
            return null;
         }
      } else if (allValue == null) {
         if (!copy) {
            this.coords = null;
         }

         return null;
      } else {
         if (allValue) {
            return this;
         }

         if (!copy) {
            this.coords = null;
         }

         return null;
      }
   }

   public VectorFan cut(NormalPlaneF plane) {
      return this.cutInternal(plane, true);
   }

   public void move(float x, float y, float z) {
      for (int i = 0; i < this.coords.length; i++) {
         this.coords[i].x += x;
         this.coords[i].y += y;
         this.coords[i].z += z;
      }
   }

   public void scale(float ratio) {
      for (int i = 0; i < this.coords.length; i++) {
         this.coords[i].scale(ratio);
      }
   }

   public void divide(float ratio) {
      this.scale(1.0F / ratio);
   }

   public boolean intersects(NormalPlaneF plane1, NormalPlaneF plane2) {
      Boolean beforeOne = null;
      Boolean beforeTwo = null;
      Vec3f before = null;

      for (int i = 0; i <= this.coords.length; i++) {
         Vec3f vec = i == this.coords.length ? this.coords[0] : this.coords[i];
         Boolean one = plane1.isInFront(vec);
         Boolean two = plane2.isInFront(vec);
         if (BooleanUtils.isTrue(one) && BooleanUtils.isTrue(two)) {
            return true;
         }

         if (i > 0 && BooleanUtils.isTrue(one) != BooleanUtils.isTrue(beforeOne) && BooleanUtils.isTrue(two) != BooleanUtils.isTrue(beforeTwo)) {
            Vec3f intersection = plane1.intersect(before, vec);
            if (intersection != null && BooleanUtils.isTrue(plane2.isInFront(intersection))) {
               return true;
            }
         }

         before = vec;
         beforeOne = one;
         beforeTwo = two;
      }

      return false;
   }

   public VectorFan copy() {
      Vec3f[] coordsCopy = new Vec3f[this.coords.length];

      for (int i = 0; i < coordsCopy.length; i++) {
         coordsCopy[i] = new Vec3f(this.coords[i]);
      }

      return new VectorFan(coordsCopy);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof VectorFan other) {
         if (this.coords.length != other.coords.length) {
            return false;
         }

         int start = 0;

         while (start < this.coords.length && !this.coords[start].equals(other.coords[0])) {
            start++;
         }

         if (start < this.coords.length) {
            for (int i = 1; i < other.coords.length; i++) {
               start = (start + 1) % this.coords.length;
               if (!this.coords[start].equals(other.coords[i])) {
                  return false;
               }
            }

            return true;
         }
      }

      return false;
   }

   private static boolean equals(Vec3f vec, Vec3f other, Axis one, Axis two) {
      float diff = vec.get(one) - other.get(one);
      if (Float.isNaN(diff)) {
         return false;
      }

      if ((diff < 0.0F ? -diff : diff) > 1.0E-4F) {
         return false;
      }

      diff = vec.get(two) - other.get(two);
      return Float.isNaN(diff) ? false : !((diff < 0.0F ? -diff : diff) > 1.0E-4F);
   }

   public boolean equalsIgnoreOrder(VectorFan other, Axis toIgnore) {
      if (this.coords.length != other.coords.length) {
         return false;
      }

      Axis one = toIgnore.one();
      Axis two = toIgnore.two();

      for (int i = 0; i < this.coords.length; i++) {
         boolean found = false;

         for (int j = 0; j < other.coords.length; j++) {
            if (equals(this.coords[i], other.coords[j], one, two)) {
               found = true;
               break;
            }
         }

         if (!found) {
            return false;
         }
      }

      return true;
   }

   protected static Vec3d calculateIntercept(Ray3f ray, Vec3f triangle0, Vec3f triangle1, Vec3f triangle2) throws VectorFan.ParallelException {
      Vec3f edge1 = new Vec3f();
      Vec3f edge2 = new Vec3f();
      Vec3f h = new Vec3f();
      Vec3f s = new Vec3f();
      Vec3f q = new Vec3f();
      edge1.sub(triangle1, triangle0);
      edge2.sub(triangle2, triangle0);
      h.cross(ray.direction, edge2);
      double a = edge1.dot(h);
      if (a > -1.0E-4F && a < 1.0E-4F) {
         throw new VectorFan.ParallelException();
      }

      double f = 1.0 / a;
      s.sub(ray.origin, triangle0);
      double u = f * s.dot(h);
      if (!(u < 0.0) && !(u > 1.0)) {
         q.cross(s, edge1);
         double v = f * ray.direction.dot(q);
         if (!(v < 0.0) && !(u + v > 1.0)) {
            double t = f * edge2.dot(q);
            return new Vec3d(ray.direction.x * t + ray.origin.x, ray.direction.y * t + ray.origin.y, ray.direction.z * t + ray.origin.z);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public Vec3d calculateIntercept(Ray3f ray) {
      try {
         for (int i = 0; i < this.coords.length - 2; i++) {
            Vec3d result = calculateIntercept(ray, this.coords[0], this.coords[i + 1], this.coords[i + 2]);
            if (result != null) {
               return result;
            }
         }
      } catch (VectorFan.ParallelException var4) {
      }

      return null;
   }

   public Vec3f createNormal() {
      Vec3f a = new Vec3f(this.coords[1]);
      a.sub(this.coords[0]);
      Vec3f b = new Vec3f(this.coords[2]);
      b.sub(this.coords[0]);
      Vec3f normal = new Vec3f();
      normal.cross(a, b);
      return normal;
   }

   public NormalPlaneF createPlane() {
      return new NormalPlaneF(this.coords[0], this.createNormal());
   }

   public NormalPlaneF createPlane(QuadGeneratorContext holder) {
      Vec3f a = new Vec3f(this.coords[1]);
      a.sub(this.coords[0]);
      if (holder.scaleAndOffset) {
         a.x = a.x * holder.scaleX;
         a.y = a.y * holder.scaleY;
         a.z = a.z * holder.scaleZ;
      }

      Vec3f b = new Vec3f(this.coords[2]);
      b.sub(this.coords[0]);
      if (holder.scaleAndOffset) {
         b.x = b.x * holder.scaleX;
         b.y = b.y * holder.scaleY;
         b.z = b.z * holder.scaleZ;
      }

      Vec3f normal = new Vec3f();
      normal.cross(a, b);
      Vec3f origin = new Vec3f();
      if (holder.scaleAndOffset) {
         origin.x = origin.x * holder.scaleX;
         origin.x = origin.x + holder.offsetX;
         origin.y = origin.y * holder.scaleY;
         origin.y = origin.y + holder.offsetY;
         origin.z = origin.z * holder.scaleZ;
         origin.z = origin.z + holder.offsetZ;
      }

      return new NormalPlaneF(origin, normal);
   }

   public void forAllEdges(BiConsumer<Vec3f, Vec3f> consumer) {
      int index;
      for (index = 0; index < this.coords.length - 3; index += 2) {
         consumer.accept(this.coords[this.coords.length - 1], this.coords[0]);

         for (int i = index + 1; i < index + 4; i++) {
            consumer.accept(this.coords[i - 1], this.coords[i]);
         }
      }

      if (index < this.coords.length - 2) {
         consumer.accept(this.coords[this.coords.length - 1], this.coords[0]);

         for (int i = index + 1; i < index + 3; i++) {
            consumer.accept(this.coords[i - 1], this.coords[i]);
         }
      }
   }

   public boolean isInside(List<List<NormalPlaneF>> shapes) {
      for (int j = 0; j < shapes.size(); j++) {
         List<NormalPlaneF> shape = shapes.get(j);
         Boolean[] firstOutside = null;
         Boolean[] beforeOutside = null;
         Vec3f before = null;

         for (int i = 0; i <= this.coords.length; i++) {
            Vec3f vec = i == this.coords.length ? this.coords[0] : this.coords[i];
            Boolean[] outside = new Boolean[shape.size()];
            boolean inside = true;

            for (int k = 0; k < shape.size(); k++) {
               Boolean front = shape.get(k).isInFront(vec);
               if (!BooleanUtils.isFalse(front)) {
                  inside = false;
               }

               outside[k] = front;
            }

            if (inside) {
               return true;
            }

            if (i <= 0) {
               firstOutside = outside;
            } else {
               for (int k = 0; k < shape.size(); k++) {
                  if (isInside(shape, before, vec, beforeOutside[k], outside[k], k)) {
                     return true;
                  }
               }

               if (i < this.coords.length - 1 && i % 2 == 0) {
                  for (int k = 0; k < shape.size(); k++) {
                     if (isInside(shape, this.coords[0], vec, firstOutside[k], outside[k], k)) {
                        return true;
                     }
                  }
               }
            }

            before = vec;
            beforeOutside = outside;
         }
      }

      return false;
   }

   public boolean intersect2d(VectorFan other, Axis one, Axis two, boolean inverse, float episilon) {
      if (this.equals(other)) {
         return true;
      }

      int parrallel = 0;
      Vec3f before1 = this.coords[0];
      Ray2d ray1 = new Ray2d(one, two, 0.0, 0.0, 0.0, 0.0);

      for (int i = 1; i <= this.coords.length; i++) {
         Vec3f vec1 = i == this.coords.length ? this.coords[0] : this.coords[i];
         ray1.originOne = before1.get(one);
         ray1.originTwo = before1.get(two);
         ray1.directionOne = vec1.get(one) - before1.get(one);
         ray1.directionTwo = vec1.get(two) - before1.get(two);
         boolean onEdgeLow = false;
         boolean onEdgeHigh = false;
         boolean doSideCheck = false;
         Vec3f before2 = other.coords[0];
         Ray2d ray2 = new Ray2d(one, two, 0.0, 0.0, 0.0, 0.0);

         for (int i2 = 1; i2 <= other.coords.length; i2++) {
            Vec3f vec2 = i2 == other.coords.length ? other.coords[0] : other.coords[i2];
            ray2.originOne = before2.get(one);
            ray2.originTwo = before2.get(two);
            ray2.directionOne = vec2.get(one) - before2.get(one);
            ray2.directionTwo = vec2.get(two) - before2.get(two);

            try {
               double t = ray1.intersectWhen(ray2);
               double otherT = ray2.intersectWhen(ray1);
               if (t > episilon && t < 1.0F - episilon && otherT > episilon && otherT < 1.0F - episilon) {
                  return true;
               }

               if (Maths.within(otherT, 0.0, 1.0, episilon)) {
                  if (Maths.equals(t, 0.0, episilon)) {
                     onEdgeLow = true;
                  }

                  if (Maths.equals(t, 1.0, episilon)) {
                     onEdgeHigh = true;
                  }
               }

               if (onEdgeLow && onEdgeHigh) {
                  doSideCheck = true;
               }
            } catch (VectorFan.ParallelException e) {
               double startT;
               double endT;
               if (ray1.directionOne == 0.0) {
                  startT = ray1.getT(two, ray2.originTwo);
                  endT = ray1.getT(two, ray2.originTwo + ray2.directionTwo);
               } else {
                  startT = ray1.getT(one, ray2.originOne);
                  endT = ray1.getT(one, ray2.originOne + ray2.directionOne);
               }

               if (startT > episilon && startT < 1.0F - episilon || endT > episilon && endT < 1.0F - episilon) {
                  if (++parrallel > 1) {
                     return true;
                  }
               }
            }

            before2 = vec2;
         }

         Boolean side = null;
         if (doSideCheck) {
            for (int i2 = 0; i2 < other.coords.length; i2++) {
               Vec3f vec = other.coords[i2];
               Boolean result = ray1.isCoordinateToTheRight(vec.get(one), vec.get(two));
               if (result != null) {
                  if (side == null) {
                     side = result;
                  } else if (side != result) {
                     return true;
                  }
               }
            }
         }

         before1 = vec1;
      }

      return this.isInside2d(one, two, other, inverse) || other.isInside2d(one, two, this, inverse);
   }

   private boolean isInside2d(Axis one, Axis two, VectorFan other, boolean inverse) {
      Ray2d temp = new Ray2d(one, two, 0.0, 0.0, 0.0, 0.0);

      for (int i = 0; i < other.coords.length; i++) {
         float pointOne = other.coords[i].get(one);
         float pointTwo = other.coords[i].get(two);
         boolean inside = false;

         for (int index = 0; index < this.coords.length - 2; index++) {
            float firstOne = this.coords[0].get(one);
            float firstTwo = this.coords[0].get(two);
            float secondOne = this.coords[index + 1].get(one);
            float secondTwo = this.coords[index + 1].get(two);
            float thirdOne = this.coords[index + 2].get(one);
            float thirdTwo = this.coords[index + 2].get(two);
            temp.set(one, two, firstOne, firstTwo, secondOne, secondTwo);
            Boolean result = temp.isCoordinateToTheRight(pointOne, pointTwo);
            if (result == null || BooleanUtils.isFalse(result) == inverse) {
               temp.set(one, two, secondOne, secondTwo, thirdOne, thirdTwo);
               result = temp.isCoordinateToTheRight(pointOne, pointTwo);
               if (result == null || BooleanUtils.isFalse(result) == inverse) {
                  temp.set(one, two, thirdOne, thirdTwo, firstOne, firstTwo);
                  result = temp.isCoordinateToTheRight(pointOne, pointTwo);
                  if (result == null || BooleanUtils.isFalse(result) == inverse) {
                     inside = true;
                     break;
                  }
               }
            }
         }

         if (!inside) {
            return false;
         }
      }

      return true;
   }

   public List<VectorFan> cut2d(List<VectorFan> cutters, Axis one, Axis two, boolean inverse, boolean takeInner) {
      List<VectorFan> temp = new ArrayList<>();
      List<VectorFan> next = new ArrayList<>();
      temp.add(this);

      for (VectorFan cutter : cutters) {
         for (VectorFan fan2 : temp) {
            next.addAll(fan2.cut2d(cutter, one, two, inverse, takeInner));
         }

         temp.clear();
         temp.addAll(next);
         next.clear();
      }

      return temp;
   }

   public List<VectorFan> cut2d(VectorFan cutter, Axis one, Axis two, boolean inverse, boolean takeInner) {
      List<VectorFan> done = new ArrayList<>();
      VectorFan toCut = this;
      Vec3f before = cutter.coords[0];
      Ray2d ray = new Ray2d(one, two, 0.0, 0.0, 0.0, 0.0);

      for (int i = 1; i <= cutter.coords.length; i++) {
         boolean last = i == cutter.coords.length;
         Vec3f vec = last ? cutter.coords[0] : cutter.coords[i];
         ray.originOne = before.get(one);
         ray.originTwo = before.get(two);
         ray.directionOne = vec.get(one) - before.get(one);
         ray.directionTwo = vec.get(two) - before.get(two);
         toCut = toCut.cut2d(ray, one, two, takeInner ? null : done, inverse);
         if (toCut == null) {
            return done;
         }

         before = vec;
      }

      if (takeInner) {
         done.add(toCut);
      }

      return done;
   }

   protected VectorFan cut2d(Ray2d ray, Axis one, Axis two, List<VectorFan> done, boolean inverse) {
      boolean allTheSame = true;
      Boolean allValue = null;
      Boolean[] cutted = new Boolean[this.coords.length];

      for (int i = 0; i < cutted.length; i++) {
         cutted[i] = ray.isCoordinateToTheRight(this.coords[i].get(one), this.coords[i].get(two));
         if (inverse && cutted[i] != null) {
            cutted[i] = !cutted[i];
         }

         if (allTheSame) {
            if (i == 0) {
               allValue = cutted[i];
            } else if (allValue == null) {
               allValue = cutted[i];
            } else if (allValue != cutted[i] && cutted[i] != null) {
               allTheSame = false;
            }
         }
      }

      if (!allTheSame) {
         float thirdAxisValue = this.coords[0].get(Axis.third(one, two));
         List<Vec3f> left = new ArrayList<>();
         List<Vec3f> right = new ArrayList<>();
         Boolean beforeCutted = cutted[cutted.length - 1];
         Vec3f beforeVec = this.coords[this.coords.length - 1];

         for (int i = 0; i < this.coords.length; i++) {
            Vec3f vec = this.coords[i];
            if (BooleanUtils.isTrue(cutted[i])) {
               if (BooleanUtils.isFalse(beforeCutted)) {
                  Vec3f intersection = ray.intersect(vec, beforeVec, thirdAxisValue);
                  if (intersection != null) {
                     left.add(intersection);
                     right.add(intersection);
                  }
               }

               right.add(vec);
            } else if (BooleanUtils.isFalse(cutted[i])) {
               if (BooleanUtils.isTrue(beforeCutted)) {
                  Vec3f intersection = ray.intersect(vec, beforeVec, thirdAxisValue);
                  if (intersection != null) {
                     left.add(intersection);
                     right.add(intersection);
                  }
               }

               left.add(vec);
            } else {
               left.add(vec);
               right.add(vec);
            }

            beforeCutted = cutted[i];
            beforeVec = vec;
         }

         if (left.size() >= 3 && done != null) {
            done.add(new VectorFan(left.toArray(new Vec3f[0])));
         }

         return right.size() < 3 ? null : new VectorFan(right.toArray(new Vec3f[0]));
      } else {
         if (allValue == null) {
            return null;
         }

         if (allValue) {
            return this;
         }

         if (done != null) {
            done.add(this);
         }

         return null;
      }
   }

   public VectorFan combine(Axis axis, VectorFan fan) {
      for (int i = 0; i < this.coords.length; i++) {
         for (int j = 0; j < fan.coords.length; j++) {
            if (this.coords[i].epsilonEquals(fan.coords[j])) {
               int next = (i + 1) % this.coords.length;
               int otherPrevious = Math.floorMod(j - 1, fan.coords.length);
               if (this.coords[next].epsilonEquals(fan.coords[otherPrevious])) {
                  int previous = Math.floorMod(i - 1, this.coords.length);
                  int otherNext = (j + 1) % fan.coords.length;
                  List<Vec3f> newCoords = new ArrayList<>();
                  newCoords.add(this.coords[0].copy());

                  for (int k = 1; k < i; k++) {
                     newCoords.add(this.coords[k].copy());
                  }

                  if (i != 0 && !isPointBetween(this.coords[previous], fan.coords[otherNext], this.coords[i])) {
                     newCoords.add(this.coords[i].copy());
                  }

                  for (int otherIndex = otherNext; otherIndex != otherPrevious; otherIndex = ++otherIndex % fan.coords.length) {
                     newCoords.add(fan.coords[otherIndex].copy());
                  }

                  if (next != 0
                     && !isPointBetween(
                        this.coords[(next + 1) % this.coords.length], fan.coords[Math.floorMod(otherPrevious - 1, fan.coords.length)], this.coords[next]
                     )) {
                     newCoords.add(this.coords[next].copy());
                  }

                  if (next > 0) {
                     for (int k = next + 1; k < this.coords.length; k++) {
                        newCoords.add(this.coords[k].copy());
                     }
                  }

                  if (newCoords.size() > 2 && checkConvexAndShrink(axis, newCoords)) {
                     return new VectorFan(newCoords.toArray(new Vec3f[newCoords.size()]));
                  }

                  return null;
               }
            }
         }
      }

      return null;
   }

   public static boolean checkConvexAndShrink(Axis axis, List<Vec3f> coords) {
      if (coords.size() <= 3) {
         return true;
      }

      Axis one = axis.one();
      Axis two = axis.two();
      Ray2d ray = new Ray2d(one, two, 0.0, 0.0, 0.0, 0.0);
      ray.set(one, two, coords.getLast().get(one), coords.getLast().get(two), coords.get(1).get(one), coords.get(1).get(two));
      Boolean previous = ray.isCoordinateToTheRight(coords.getFirst().get(one), coords.getFirst().get(two));
      if (previous == null) {
         coords.remove(0);
      }

      int i = 0;

      while (i + 2 < coords.size()) {
         ray.set(one, two, coords.get(i).get(one), coords.get(i).get(two), coords.get(i + 2).get(one), coords.get(i + 2).get(two));
         Boolean temp = ray.isCoordinateToTheRight(coords.get(i + 1).get(one), coords.get(i + 1).get(two));
         if (temp == null) {
            coords.remove(i + 1);
         }

         if (previous != null && previous != temp) {
            return false;
         }

         i++;
         previous = temp;
      }

      return true;
   }

   @Override
   public String toString() {
      return Arrays.toString(this.coords);
   }

   public static class ParallelException extends Exception {
   }
}
