package dev.tr7zw.entityculling.versionless.occlusionculling;

import dev.tr7zw.entityculling.versionless.occlusionculling.util.Vec3d;

public interface OcclusionCulling {
   boolean isAABBVisible(Vec3d var1, Vec3d var2, Vec3d var3);
}
