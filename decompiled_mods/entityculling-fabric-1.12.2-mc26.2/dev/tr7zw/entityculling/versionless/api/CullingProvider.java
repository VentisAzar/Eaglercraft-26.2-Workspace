package dev.tr7zw.entityculling.versionless.api;

import dev.tr7zw.entityculling.versionless.occlusionculling.util.Vec3d;

public interface CullingProvider {
   boolean isAABBVisible(Vec3d var1, Vec3d var2);
}
