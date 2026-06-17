package io.bay4lly.geckomesh;

import io.bay4lly.geckomesh.platform.Services;

// This class is part of the common project meaning it is shared between all supported loaders.
public class CommonClass {

    public static void init() {
        // Çökme üreten ve sürüm uyumsuzluğuna sebep olan Constants.LOG satırları kaldırıldı.
        
        if (Services.PLATFORM.isModLoaded(Constants.MOD_ID)) {
            Constants.LOG.info("Hello to {}", Constants.MOD_NAME);
        }
    }
}