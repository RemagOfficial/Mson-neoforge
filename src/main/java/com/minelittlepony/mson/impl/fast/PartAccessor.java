package com.minelittlepony.mson.impl.fast;

import com.minelittlepony.mson.api.model.traversal.PartSkeleton;

import java.util.List;

public interface PartAccessor extends PartSkeleton {
    List<?> getCuboids();
}
