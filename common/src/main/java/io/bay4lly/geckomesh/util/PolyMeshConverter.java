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

            GeoVertex[] vertices = new GeoVertex[4];
            for (int j = 0; j < 4; j++) {
                // If it's a triangle (3 vertices), duplicate the first vertex to make a quad
                int vertexIndex = j < poly.length ? j : 0;
                double[] pVertex = poly[vertexIndex];
                int vIndex = (int) pVertex[0];
                int uvIndex = (int) pVertex[2];

                double vx = 0, vy = 0, vz = 0;
                if (vIndex * 3 + 2 < positions.length) {
                    // X axis is inverted in Minecraft/GeckoLib model space to convert coordinate systems
                    vx = -positions[vIndex * 3] / 16.0;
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

                // Store in reverse order to preserve counter-clockwise winding when X is inverted
                vertices[3 - j] = new GeoVertex(vx, vy, vz).withUVs(finalU, finalV);
            }

            // Calculate geometric face normal from the final CCW vertex positions (cross product of edges)
            // e1 = v1 - v0
            float x1 = (float) (vertices[1].position().x() - vertices[0].position().x());
            float y1 = (float) (vertices[1].position().y() - vertices[0].position().y());
            float z1 = (float) (vertices[1].position().z() - vertices[0].position().z());

            // e2 = v2 - v0
            float x2 = (float) (vertices[2].position().x() - vertices[0].position().x());
            float y2 = (float) (vertices[2].position().y() - vertices[0].position().y());
            float z2 = (float) (vertices[2].position().z() - vertices[0].position().z());

            // e2 x e1 şeklinde geometrik normal hesaplama (dışa doğru bakması için)
            float nx = (float) (y2 * z1 - z2 * y1);
            float ny = (float) (z2 * x1 - x2 * z1);
            float nz = (float) (x2 * y1 - y2 * x1);

            Vector3f normalVec = new Vector3f(nx, ny, nz);
            float normalLen = normalVec.length();
            if (normalLen > 0) {
                normalVec.mul(1.0f / normalLen);
            } else {
                normalVec.set(0, 1, 0); // Default up
            }

            Direction direction = getClosestDirection(normalVec.x(), normalVec.y(), normalVec.z());
            io.bay4lly.geckomesh.Constants.LOG.info("PolyMesh Face " + i + ": normal=" + normalVec + " dir=" + direction);
            for (int j = 0; j < 4; j++) {
                io.bay4lly.geckomesh.Constants.LOG.info("  v[" + j + "]: pos=" + vertices[j].position() + " uv=" + vertices[j].texU() + "," + vertices[j].texV());
            }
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