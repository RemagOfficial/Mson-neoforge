package com.minelittlepony.mson.impl;

import net.minecraft.resources.ResourceLocation;

import com.google.common.io.Files;

public interface PathUtil {

    static String getExtension(ResourceLocation id) {
        return Files.getFileExtension(id.getPath());
    }

    static String removeExtension(ResourceLocation id) {
        return removeExtension(id.getPath());
    }

    static String removeExtension(String path) {
        int index = path.lastIndexOf('.');
        return index < 0 ? path : path.substring(0, index);
    }
}
