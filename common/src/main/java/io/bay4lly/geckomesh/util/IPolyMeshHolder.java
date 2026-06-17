package io.bay4lly.geckomesh.util;

import software.bernie.geckolib.loading.json.raw.PolyMesh;

public interface IPolyMeshHolder {
    void geckomesh$setPolyMesh(PolyMesh polyMesh);
    PolyMesh geckomesh$getPolyMesh();
}
