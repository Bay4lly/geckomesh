package io.bay4lly.geckomesh.mixin;

import io.bay4lly.geckomesh.util.CustomPolyMeshDeserializer;
import com.google.gson.JsonDeserializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.loading.json.raw.PolyMesh;
import software.bernie.geckolib.util.JsonUtil;

@Mixin(value = JsonUtil.class, remap = false)
public class MixinJsonUtil {
    @Redirect(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lsoftware/bernie/geckolib/loading/json/raw/PolyMesh;deserializer()Lcom/google/gson/JsonDeserializer;"
        )
    )
    private static JsonDeserializer<PolyMesh> redirectPolyMeshDeserializer() {
        return CustomPolyMeshDeserializer.create();
    }
}
