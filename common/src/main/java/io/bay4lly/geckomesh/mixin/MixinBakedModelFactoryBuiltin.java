package io.bay4lly.geckomesh.mixin;

import io.bay4lly.geckomesh.util.IPolyMeshHolder;
import io.bay4lly.geckomesh.util.PolyMeshConverter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.loading.json.raw.Bone;
import software.bernie.geckolib.loading.object.BoneStructure;
import software.bernie.geckolib.loading.json.raw.ModelProperties;

@Mixin(targets = "software.bernie.geckolib.loading.object.BakedModelFactory$Builtin", remap = false)
public class MixinBakedModelFactoryBuiltin {
    
    @Inject(method = "constructBone", at = @At("RETURN"))
    private void onConstructBone(BoneStructure boneStructure, ModelProperties properties, GeoBone parent, CallbackInfoReturnable<GeoBone> cir) {
        GeoBone newBone = cir.getReturnValue();
        if (newBone == null) return;
        
        Bone bone = boneStructure.self();
        if (bone == null) return;
        
        if (bone.polyMesh() != null) {
            // Save it in the bone holder (explicit cache)
            if (newBone instanceof IPolyMeshHolder holder) {
                holder.geckomesh$setPolyMesh(bone.polyMesh());
            }
            
            // Convert to GeoCube and append to cubes
            GeoCube meshCube = PolyMeshConverter.convertToCube(bone.polyMesh(), properties, newBone);
            if (meshCube != null) {
                newBone.getCubes().add(meshCube);
            }
        }
    }
}
