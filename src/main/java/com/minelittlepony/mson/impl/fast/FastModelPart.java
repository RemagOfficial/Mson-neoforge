package com.minelittlepony.mson.impl.fast;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;

import java.util.List;
import java.util.Map;

/**
 * Temporary wrapper used during the staged mappings migration.
 */
public class FastModelPart {
    private final ModelPart delegate;

    public FastModelPart(List<ModelPart.Cube> cuboids, Map<String, ModelPart> children, float[] rotate, float[] pivot, boolean hidden) {
        delegate = new ModelPart(cuboids, children);
        delegate.setRotation(rotate[0], rotate[1], rotate[2]);
        delegate.setPos(pivot[0], pivot[1], pivot[2]);
        delegate.visible = !hidden;
        delegate.skipDraw = hidden;
    }

    public void render(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        delegate.render(matrices, vertices, light, overlay, color);
    }

    public ModelPart unwrap() {
        return delegate;
    }
}
