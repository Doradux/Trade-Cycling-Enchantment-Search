package com.doradux.tradesearchcycler;

import net.fabricmc.loader.api.FabricLoader;

final class PlatformModNames {
    static String displayName(String id) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> mod.getMetadata().getName()).orElse(id);
    }
}
