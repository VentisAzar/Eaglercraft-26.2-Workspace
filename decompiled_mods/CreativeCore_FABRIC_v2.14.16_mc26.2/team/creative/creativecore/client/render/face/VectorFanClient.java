package team.creative.creativecore.client.render.face;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.Mth;
import team.creative.creativecore.client.render.box.QuadGeneratorContext;
import team.creative.creativecore.common.util.math.base.Axis;
import team.creative.creativecore.common.util.math.geo.VectorFan;
import team.creative.creativecore.common.util.math.vec.Vec3d;
import team.creative.creativecore.common.util.math.vec.Vec3f;
import team.creative.creativecore.common.util.math.vec.VectorUtils;

public class VectorFanClient {
   protected static void setLineNormal(Vec3f normal, Vec3f first, Vec3f second) {
      setLineNormal(normal, first.x, first.y, first.z, second.x, second.y, second.z);
   }

   protected static void setLineNormal(Vec3f normal, float x1, float y1, float z1, float x2, float y2, float z2) {
      float f = x2 - x1;
      float f1 = y2 - y1;
      float f2 = z2 - z1;
      float f3 = Mth.sqrt(f * f + f1 * f1 + f2 * f2);
      f /= f3;
      f1 /= f3;
      f2 /= f3;
      normal.set(f, f1, f2);
   }

   public static void generate(VectorFan fan, QuadGeneratorContext holder, List<BakedQuad> quads) {
      if (fan.doSimpleRendering()) {
         Vec3f[] coords = fan.getCoords();

         int index;
         for (index = 0; index < coords.length - 3; index += 2) {
            generate(fan, holder, coords[0], coords[index + 1], coords[index + 2], coords[index + 3], quads);
         }

         if (index < coords.length - 2) {
            generate(fan, holder, coords[0], coords[index + 1], coords[index + 2], coords[index + 2], quads);
         }
      } else {
         Vec3f[] coords = fan.getCoords();
         if (!holder.box.allowOverlap && holder.hasBounds()) {
            Axis one = holder.facing.one();
            Axis two = holder.facing.two();
            float scaleOne;
            float scaleTwo;
            float offsetOne;
            float offsetTwo;
            if (holder.scaleAndOffset) {
               scaleOne = 1.0F / VectorUtils.get(one, holder.scaleX, holder.scaleY, holder.scaleZ);
               scaleTwo = 1.0F / VectorUtils.get(two, holder.scaleX, holder.scaleY, holder.scaleZ);
               offsetOne = VectorUtils.get(one, holder.offsetX, holder.offsetY, holder.offsetZ);
               offsetTwo = VectorUtils.get(two, holder.offsetX, holder.offsetY, holder.offsetZ);
            } else {
               scaleOne = 1.0F;
               scaleTwo = 1.0F;
               offsetOne = 0.0F;
               offsetTwo = 0.0F;
            }

            float minOne = VectorUtils.get(one, holder.minX, holder.minY, holder.minZ) * scaleOne - offsetOne;
            float minTwo = VectorUtils.get(two, holder.minX, holder.minY, holder.minZ) * scaleTwo - offsetTwo;
            float maxOne = VectorUtils.get(one, holder.maxX, holder.maxY, holder.maxZ) * scaleOne - offsetOne;
            float maxTwo = VectorUtils.get(two, holder.maxX, holder.maxY, holder.maxZ) * scaleTwo - offsetTwo;
            coords = fan.cutMinMax(one, two, holder.facing.axis, minOne, minTwo, maxOne, maxTwo);
         }

         if (coords != null) {
            int index;
            for (index = 1; index < coords.length - 2; index += 2) {
               generate(fan, holder, coords[0], coords[index], coords[index + 1], coords[index + 2], quads);
            }

            if (index < coords.length - 1) {
               generate(fan, holder, coords[0], coords[index], coords[index + 1], coords[index + 1], quads);
            }
         }
      }
   }

   protected static void generate(VectorFan fan, QuadGeneratorContext holder, Vec3f vec1, Vec3f vec2, Vec3f vec3, Vec3f vec4, List<BakedQuad> quads) {
   }

   public static void renderLines(VectorFan fan, Pose pose, VertexConsumer consumer, int red, int green, int blue, int alpha) {
      Vec3f normal = new Vec3f();
      fan.forAllEdges((x, y) -> {
         setLineNormal(normal, x, y);
         consumer.addVertex(pose.pose(), x.x, x.y, x.z).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
         consumer.addVertex(pose.pose(), y.x, y.y, y.z).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
      });
   }

   public static void renderLines(VectorFan fan, Pose pose, VertexConsumer consumer, int red, int green, int blue, int alpha, Vec3d center, double dGrow) {
      float grow = (float)dGrow;
      Vec3f normal = new Vec3f();
      fan.forAllEdges((x, y) -> {
         float x1 = x.x;
         if (x1 > center.x) {
            x1 += grow;
         } else {
            x1 -= grow;
         }

         float y1 = x.y;
         if (y1 > center.y) {
            y1 += grow;
         } else {
            y1 -= grow;
         }

         float z1 = x.z;
         if (z1 > center.z) {
            z1 += grow;
         } else {
            z1 -= grow;
         }

         float x2 = y.x;
         if (x2 > center.x) {
            x2 += grow;
         } else {
            x2 -= grow;
         }

         float y2 = y.y;
         if (y2 > center.y) {
            y2 += grow;
         } else {
            y2 -= grow;
         }

         float z2 = y.z;
         if (z2 > center.z) {
            z2 += grow;
         } else {
            z2 -= grow;
         }

         setLineNormal(normal, x1, y1, z1, x2, y2, z2);
         consumer.addVertex(pose.pose(), x1, y1, z1).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
         consumer.addVertex(pose.pose(), x2, y2, z2).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
      });
   }

   public static void renderLines(
      VectorFan fan,
      Pose pose,
      VertexConsumer consumer,
      float offX,
      float offY,
      float offZ,
      float scaleX,
      float scaleY,
      float scaleZ,
      int red,
      int green,
      int blue,
      int alpha
   ) {
      Vec3f normal = new Vec3f();
      fan.forAllEdges((x, y) -> {
         float x1 = x.x * scaleX + offX;
         float y1 = x.y * scaleY + offY;
         float z1 = x.z * scaleZ + offZ;
         float x2 = y.x * scaleX + offX;
         float y2 = y.y * scaleY + offY;
         float z2 = y.z * scaleZ + offZ;
         setLineNormal(normal, x1, y1, z1, x2, y2, z2);
         consumer.addVertex(pose.pose(), x1, y1, z1).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
         consumer.addVertex(pose.pose(), x2, y2, z2).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
      });
   }

   public static void renderLines(
      VectorFan fan,
      Pose pose,
      VertexConsumer consumer,
      float offX,
      float offY,
      float offZ,
      float scaleX,
      float scaleY,
      float scaleZ,
      int red,
      int green,
      int blue,
      int alpha,
      Vec3d center,
      double dGrow
   ) {
      float grow = (float)dGrow;
      Vec3f normal = new Vec3f();
      fan.forAllEdges((x, y) -> {
         float x1 = x.x * scaleX + offX;
         if (x1 > center.x) {
            x1 += grow;
         } else {
            x1 -= grow;
         }

         float y1 = x.y * scaleY + offY;
         if (y1 > center.y) {
            y1 += grow;
         } else {
            y1 -= grow;
         }

         float z1 = x.z * scaleZ + offZ;
         if (z1 > center.z) {
            z1 += grow;
         } else {
            z1 -= grow;
         }

         float x2 = y.x * scaleX + offX;
         if (x2 > center.x) {
            x2 += grow;
         } else {
            x2 -= grow;
         }

         float y2 = y.y * scaleY + offY;
         if (y2 > center.y) {
            y2 += grow;
         } else {
            y2 -= grow;
         }

         float z2 = y.z * scaleZ + offZ;
         if (z2 > center.z) {
            z2 += grow;
         } else {
            z2 -= grow;
         }

         setLineNormal(normal, x1, y1, z1, x2, y2, z2);
         consumer.addVertex(pose.pose(), x1, y1, z1).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
         consumer.addVertex(pose.pose(), x2, y2, z2).setColor(red, green, blue, alpha).setNormal(pose, normal.x, normal.y, normal.z);
      });
   }
}
