package com.doradux.tradesearchcycler;

import net.minecraftforge.fml.ModList;

final class PlatformModNames {
    static String displayName(String id) {
        return ModList.getModContainerById(id)
                .map(mod -> mod.getModInfo().getDisplayName()).orElse(id);
    }
}
