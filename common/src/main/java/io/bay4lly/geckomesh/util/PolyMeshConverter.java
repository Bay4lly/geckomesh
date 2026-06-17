package io.bay4lly.geckomesh.util;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.loading.json.raw.ModelProperties;
import software.bernie.geckolib.loading.json.raw.PolyMesh;
import software.bernie.geckolib.loading.json.raw.PolysUnion;

import java.util.ArrayList;
import java.util.List;

public class PolyMeshConverter {

    public static GeoCube convertToCube(PolyMesh polyMesh, ModelProperties properties, GeoBone bone) {
        if (polyMesh == null) return null;

        PolysUnion polysUnion = polyMesh.polysUnion();
        if (polysUnion == null || polysUnion.union() == null) return null;

        double[] positions = polyMesh.positions();
        double[] normals = polyMesh.normals();
        double[] uvs = polyMesh.uvs();

        if (positions == null || uvs == null) return null;

        double[][][] union = polysUnion.union();
        float textureWidth = (float) properties.textureWidth();
        float textureHeight = (float) properties.textureHeight();
        Boolean normalizedUVs = polyMesh.normalizedUVs();

        List<GeoQuad> quads = new ArrayList<>();

        for (int i = 0; i < union.length; i++) {
            double[][] poly = union[i];
            if (poly.length < 3) continue;

            // Compute face normal (average of vertex normals)
            double nx = 0, ny = 0, nz = 0;
            int count = Math.min(poly.length, 4);
            for (int j = 0; j < count; j++) {
                int nIndex = (int) poly[j][1];
                if (normals != null && nIndex * 3 + 2 < normals.length) {
                    nx += normals[nIndex * 3];
                    ny += normals[nIndex * 3 + 1];
                    nz += normals[nIndex * 3 + 2];
                }
            }
            if (count > 0) {
                nx /= count;
                ny /= count;
                nz /= count;
            }
            Vector3f normalVec = new Vector3f((float) nx, (float) ny, (float) nz);
            float normalLen = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (normalLen > 0) {
                normalVec.mul(1.0f / normalLen);
            } else {
                normalVec.set(0, 1, 0); // Default up
            }

            GeoVertex[] vertices = new GeoVertex[4];
            for (int j = 0; j < 4; j++) {
                // If it's a triangle (3 vertices), duplicate the first vertex to make a quad
                int vertexIndex = j < poly.length ? j : 0;
                double[] pVertex = poly[vertexIndex];
                int vIndex = (int) pVertex[0];
                int nIndex = (int) pVertex[1];
                int uvIndex = (int) pVertex[2];

                double vx = 0, vy = 0, vz = 0;
                if (vIndex * 3 + 2 < positions.length) {
                    vx = positions[vIndex * 3] / 16.0;
                    vy = positions[vIndex * 3 + 1] / 16.0;
                    vz = positions[vIndex * 3 + 2] / 16.0;
                }

                double u = 0, v = 0;
                if (uvs != null && uvIndex * 2 + 1 < uvs.length) {
                    u = uvs[uvIndex * 2];
                    v = uvs[uvIndex * 2 + 1];
                }

                float finalU = (float) u;
                float finalV = 1.0f - (float) v;
                if (normalizedUVs == null || !normalizedUVs) {
                    finalU = (float) (u / textureWidth);
                    finalV = 1.0f - (float) (v / textureHeight);
                }

                vertices[j] = new GeoVertex(vx, vy, vz).withUVs(finalU, finalV);
            }

            Direction direction = getClosestDirection(normalVec.x(), normalVec.y(), normalVec.z());
            quads.add(new GeoQuad(vertices, normalVec, direction));
        }

        GeoQuad[] quadsArray = quads.toArray(new GeoQuad[0]);
        
        // Sürümler arası uyumluluk için Vec3.ZERO yerine yeni Vec3 nesneleri oluşturuldu
        return new GeoCube(quadsArray, new Vec3(0, 0, 0), new Vec3(0, 0, 0), new Vec3(1, 1, 1), 0.0, false);
    }

    public static Direction getClosestDirection(float x, float y, float z) {
        float absX = Math.abs(x);
        float absY = Math.abs(y);
        float absZ = Math.abs(z);

        if (absX > absY && absX > absZ) {
            return x > 0 ? Direction.EAST : Direction.WEST;
        } else if (absY > absX && absY > absZ) {
            return y > 0 ? Direction.UP : Direction.DOWN;
        } else {
            return z > 0 ? Direction.SOUTH : Direction.NORTH;
        }
    }
}