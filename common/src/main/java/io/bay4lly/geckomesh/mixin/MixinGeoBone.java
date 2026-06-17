package io.bay4lly.geckomesh.mixin;

import io.bay4lly.geckomesh.util.IPolyMeshHolder;
import org.spongepowered.asm.mixin.Mixin;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.loading.json.raw.PolyMesh;

@Mixin(GeoBone.class)
public class MixinGeoBone implements IPolyMeshHolder {
    private PolyMesh geckomesh$polyMesh;

    @Override
    public void geckomesh$setPolyMesh(PolyMesh polyMesh) {
        this.geckomesh$polyMesh = polyMesh;
    }

    @Override
    public PolyMesh geckomesh$getPolyMesh() {
        return this.geckomesh$polyMesh;
    }
}
