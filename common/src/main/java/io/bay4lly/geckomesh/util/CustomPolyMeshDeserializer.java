package io.bay4lly.geckomesh.util;

import com.google.gson.*;
import software.bernie.geckolib.loading.json.raw.PolyMesh;
import software.bernie.geckolib.loading.json.raw.PolysUnion;

import java.lang.reflect.Type;

public class CustomPolyMeshDeserializer implements JsonDeserializer<PolyMesh> {
    
    public static CustomPolyMeshDeserializer create() {
        return new CustomPolyMeshDeserializer();
    }

    @Override
    public PolyMesh deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject obj = json.getAsJsonObject();
        
        Boolean normalizedUVs = null;
        if (obj.has("normalized_uvs") && obj.get("normalized_uvs").isJsonPrimitive()) {
            normalizedUVs = obj.get("normalized_uvs").getAsBoolean();
        }
        
        PolysUnion polysUnion = null;
        if (obj.has("polys")) {
            polysUnion = context.deserialize(obj.get("polys"), PolysUnion.class);
        }
        
        double[] positions = parseDoubleArray(obj.get("positions"));
        double[] normals = parseDoubleArray(obj.get("normals"));
        double[] uvs = parseDoubleArray(obj.get("uvs"));

        return new PolyMesh(normalizedUVs, normals, polysUnion, positions, uvs);
    }

    private static double[] parseDoubleArray(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return new double[0];
        }
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            // Check if it's a 2D array and flatten it
            if (array.size() > 0 && array.get(0).isJsonArray()) {
                int totalSize = 0;
                for (int i = 0; i < array.size(); i++) {
                    if (array.get(i).isJsonArray()) {
                        totalSize += array.get(i).getAsJsonArray().size();
                    }
                }
                double[] flat = new double[totalSize];
                int index = 0;
                for (int i = 0; i < array.size(); i++) {
                    if (array.get(i).isJsonArray()) {
                        JsonArray subArray = array.get(i).getAsJsonArray();
                        for (int j = 0; j < subArray.size(); j++) {
                            flat[index++] = subArray.get(j).getAsDouble();
                        }
                    }
                }
                return flat;
            } else {
                // 1D array
                double[] flat = new double[array.size()];
                for (int i = 0; i < array.size(); i++) {
                    flat[i] = array.get(i).getAsDouble();
                }
                return flat;
            }
        }
        return new double[0];
    }
}
