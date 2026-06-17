package io.bay4lly.geckomesh;

import net.minecraftforge.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class GeckoMesh {
    
    public GeckoMesh() {
        Constants.LOG.info("Hello Forge world!");
        CommonClass.init();
    }
}