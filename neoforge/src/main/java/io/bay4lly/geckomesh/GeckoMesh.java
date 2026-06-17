package io.bay4lly.geckomesh;

import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class GeckoMesh {
    
    public GeckoMesh() {
        Constants.LOG.info("Hello NeoForge 1.20.4 world!");
        CommonClass.init();
    }
}
