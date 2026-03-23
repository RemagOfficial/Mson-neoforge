package com.minelittlepony.mson.api.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.minelittlepony.mson.api.ModelContext;
import com.minelittlepony.mson.api.model.Face.Axis;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * A builder for building boxes.
 *
 * Holds all the parameters so we don't have to shove them into a Box sub-class.
 */
public final class BoxBuilder {
    public static final Set<Direction> ALL_DIRECTIONS = EnumSet.allOf(Direction.class);

    public final PartBuilder parent;

    public BoxParameters parameters = new BoxParameters();

    public CoordinateFixture fixture = CoordinateFixture.unfixed();

    public QuadsBuilder quads = QuadsBuilder.BOX;

    public BoxBuilder(PartBuilder parent) {
        this.parent = parent;
    }

    public BoxBuilder(ModelContext context) {
        this.parent = context.getThis();

        dilate(context.getLocals().getDilation());
        tex(parent.texture);

        System.arraycopy(parent.mirror, 0, parameters.mirror, 0, 3);
    }

    public BoxBuilder fix(CoordinateFixture fixture) {
        this.fixture = fixture;
        return this;
    }

    public BoxBuilder pos(float... pos) {
        System.arraycopy(pos, 0, parameters.position, 0, 3);
        return this;
    }

    public BoxBuilder tex(Texture tex) {
        parameters.uv = tex;
        return this;
    }

    public BoxBuilder size(float... size) {
        System.arraycopy(size, 0, parameters.size, 0, 3);
        return this;
    }

    public BoxBuilder size(Axis axis, float...dimension) {
        return size(
                axis.getWidth().getFloat(dimension),
                axis.getHeight().getFloat(dimension),
                axis.getDepth().getFloat(dimension)
        );
    }

    public BoxBuilder dilate(float... dilate) {
        parameters.dilation[0] += dilate[0];
        parameters.dilation[1] += dilate[1];
        parameters.dilation[2] += dilate[2];
        return this;
    }

    public BoxBuilder mirror(Axis axis, boolean... mirror) {
        parameters.mirror[0] = axis.getWidth().getBoolean(mirror);
        parameters.mirror[1] = axis.getHeight().getBoolean(mirror);
        parameters.mirror[2] = axis.getDepth().getBoolean(mirror);
        return this;
    }

    public BoxBuilder mirror(Axis axis, Optional<Boolean> mirror) {
        mirror.ifPresent(m -> parameters.mirror[axis.ordinal()] = m);
        return this;
    }

    public Vert vert(float x, float y, float z, int u, int v) {
        return new SimpleVert(new Vector3f(x, y, z), u, v);
    }

    public Vert vert(int[] parameters, float[][] positionMatrix) {
        return new SimpleVert(new Vector3f(
                positionMatrix[parameters[0]][0], positionMatrix[parameters[1]][1], positionMatrix[parameters[2]][2]),
                parameters[3], parameters[4]
        );
    }

    public BoxBuilder quads(QuadsBuilder quads) {
        this.quads = quads;
        return this;
    }

    public ModelPart.Cube build() {
        if (quads.getId() == QuadsBuilder.CUBE) {
            return quads.getBoxParameters(this).build(parent, quads.getFaces(this));
        }

        BoxParameters pars = quads.getBoxParameters(this);
        ModelPart.Cube box = pars.build(parent, quads.getFaces(this));
        // Custom side replacement depends on ModelPart internal quad types that are currently inaccessible.
        // Keep vanilla-built sides until the cube/rect bridge is fully ported.
        return box;
    }

    public List<Quad> collectQuads() {
        return collectQuads(this.quads.getBoxParameters(this));
    }

    private List<Quad> collectQuads(BoxParameters pars) {
        List<Quad> quads = new ArrayList<>();
        this.quads.build(pars, this, new QuadsBuilder.QuadBuffer() {
            @Override
            public boolean getDefaultMirror() {
                return parameters.mirror[0];
            }

            @Override
            public void quad(float u, float v, float w, float h, Direction direction, boolean mirror, boolean remap, @Nullable Quaternionf rotation, Vert... vertices) {
                Rect rect = new SimpleRect(new Vector3f(direction.getStepX(), direction.getStepY(), direction.getStepZ()), vertices);
                if (!remap) {
                    rect.setVertices(mirror, vertices);
                }
                if (rotation != null) {
                    rect.rotate(rotation);
                }

                quads.add(new Quad(rect, direction));
            }
        });
        return quads;
    }

    private record SimpleVert(Vector3f pos, float u, float v) implements Vert {
        @Override
        public Vector3f getPos() {
            return pos;
        }

        @Override
        public float getU() {
            return u;
        }

        @Override
        public float getV() {
            return v;
        }
    }

    private static final class SimpleRect implements Rect {
        private final Vector3f normal;
        private Vert[] vertices;

        private SimpleRect(Vector3f normal, Vert... vertices) {
            this.normal = normal;
            this.vertices = vertices.clone();
        }

        @Override
        public Vector3f getNormal() {
            return normal;
        }

        @Override
        public Vert getVertex(int index) {
            return vertices[index];
        }

        @Override
        public void setVertex(int index, Vert value) {
            vertices[index] = value;
        }

        @Override
        public Rect setVertices(boolean reflect, Vert... vertices) {
            this.vertices = vertices.clone();
            if (reflect) {
                for (int i = 0, j = this.vertices.length - 1; i < j; i++, j--) {
                    Vert v = this.vertices[i];
                    this.vertices[i] = this.vertices[j];
                    this.vertices[j] = v;
                }
            }
            return this;
        }

        @Override
        public int vertexCount() {
            return vertices.length;
        }

        @Override
        public Vert[] getVertices() {
            return vertices.clone();
        }
    }

    public interface RenderLayerSetter {
        Function<ResourceLocation, RenderLayer> getRenderLayerFactory();

        void setRenderLayerFactory(Function<ResourceLocation, RenderLayer> supplier);
    }

    public record Quad(Rect rect, Direction direction) {}
}
