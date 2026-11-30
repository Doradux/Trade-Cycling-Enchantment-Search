package com.doradux.tradesearchcycler;

import net.neoforged.fml.ModList;

final class PlatformModNames {
    static String displayName(String id) {
        return ModList.get().getModContainerById(id)
                .map(mod -> mod.getModInfo().getDisplayName()).orElse(id);
    }
}
