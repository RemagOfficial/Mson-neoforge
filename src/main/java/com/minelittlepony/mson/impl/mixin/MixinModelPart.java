package com.minelittlepony.mson.impl.mixin;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.minelittlepony.mson.api.model.Cube;
import com.minelittlepony.mson.api.model.Rect;
import com.minelittlepony.mson.api.model.Vert;
import com.minelittlepony.mson.api.model.traversal.PartSkeleton;
import com.minelittlepony.mson.impl.fast.PartAccessor;

import java.util.List;
import java.util.Map;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Mixin(value = ModelPart.class, priority = 999)
abstract class MixinModelPart implements PartSkeleton, PartAccessor {
    @Override
    @Accessor("children")
    public abstract Map<String, ModelPart> getChildren();

    @Override
    @Accessor("cubes")
    public abstract List<ModelPart.Cube> getCuboids();

    @Override
    public int getTotalDirectCubes() {
        return getCuboids().size();
    }

    @Override
    public ModelPart getSelf() {
        return (ModelPart)(Object)this;
    }
}

@Mixin(ModelPart.Cube.class)
abstract class MixinCuboid implements Cube {
    private transient Field mson_polygonField;

    private Field getPolygonField() {
        if (mson_polygonField != null) {
            return mson_polygonField;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().isArray()) {
                    continue;
                }
                Class<?> component = field.getType().componentType();
                String name = component.getName();
                if (name.endsWith("$Polygon") || name.endsWith("$Quad")) {
                    field.setAccessible(true);
                    mson_polygonField = field;
                    return field;
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate polygon array field in ModelPart.Cube");
    }

    private Object[] getPolygons() {
        try {
            Object value = getPolygonField().get(this);
            return value instanceof Object[] arr ? arr : new Object[0];
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read polygon array from ModelPart.Cube", e);
        }
    }

    private void setPolygons(Object[] sides) {
        try {
            Field field = getPolygonField();
            Class<?> component = field.getType().componentType();
            Object typedArray = Array.newInstance(component, sides.length);
            for (int i = 0; i < sides.length; i++) {
                Array.set(typedArray, i, sides[i]);
            }
            field.set(this, typedArray);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to write polygon array to ModelPart.Cube", e);
        }
    }

    @Override
    public void setSides(Rect[] sides) {
        setPolygons(sides);
    }

    @Override
    public Rect getSide(int index) {
        return (Rect)getPolygons()[index];
    }

    @Override
    public void setSide(int index, Rect value) {
        Object[] polygons = getPolygons();
        polygons[index] = value;
        setPolygons(polygons);
    }

    @Override
    public int sideCount() {
        return getPolygons().length;
    }
}

@Mixin(targets = "net.minecraft.client.model.geom.ModelPart$Polygon")
abstract class MixinQuad implements Rect {
    private transient Field mson_vertexField;
    private transient Field mson_normalField;

    private Field getVertexField() {
        if (mson_vertexField != null) {
            return mson_vertexField;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().isArray()) {
                    continue;
                }
                Class<?> component = field.getType().componentType();
                if (component.getName().endsWith("$Vertex")) {
                    field.setAccessible(true);
                    mson_vertexField = field;
                    return field;
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate vertex array field in ModelPart.Polygon");
    }

    private Object[] getVerticesRaw() {
        try {
            Object value = getVertexField().get(this);
            return value instanceof Object[] arr ? arr : new Object[0];
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read vertices from ModelPart.Polygon", e);
        }
    }

    private void setVerticesRaw(Object[] values) {
        try {
            Field field = getVertexField();
            Class<?> component = field.getType().componentType();
            Object typedArray = Array.newInstance(component, values.length);
            for (int i = 0; i < values.length; i++) {
                Array.set(typedArray, i, values[i]);
            }
            field.set(this, typedArray);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to write vertices to ModelPart.Polygon", e);
        }
    }

    private Field getNormalField() {
        if (mson_normalField != null) {
            return mson_normalField;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (Vector3f.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    mson_normalField = field;
                    return field;
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate normal field in ModelPart.Polygon");
    }

    @Override
    public Vector3f getNormal() {
        try {
            return (Vector3f)getNormalField().get(this);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read normal from ModelPart.Polygon", e);
        }
    }

    @Override
    public Vert getVertex(int index) {
        return (Vert)getVerticesRaw()[index];
    }
    @Override
    public void setVertex(int index, Vert value) {
        Object[] vertices = getVerticesRaw();
        vertices[index] = value;
        setVerticesRaw(vertices);
    }

    @Override
    public int vertexCount() {
        return getVerticesRaw().length;
    }
    @Override
    public Vert[] getVertices() {
        Object[] source = getVerticesRaw();
        Vert[] vertices = new Vert[source.length];
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = (Vert)source[i];
        }
        return vertices;
    }

    @Override
    public Rect setVertices(boolean reflect, Vert...vertices) {
        Object[] raw = new Object[vertices.length];
        for (int i = 0; i < vertices.length; i++) {
            raw[i] = vertices[i];
        }

        if (reflect) {
            int length = raw.length;

            for(int i = 0; i < length / 2; ++i) {
                Object vertex = raw[i];
                raw[i] = raw[length - 1 - i];
                raw[length - 1 - i] = vertex;
            }
        }
        setVerticesRaw(raw);
        return this;
    }
}

@Mixin(targets = "net.minecraft.client.model.geom.ModelPart$Vertex")
abstract class MixinVertex implements Vert {
    private transient Field mson_posField;
    private transient Field mson_uField;
    private transient Field mson_vField;

    private Field findPosField() {
        if (mson_posField != null) {
            return mson_posField;
        }

        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (Vector3f.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    mson_posField = field;
                    return field;
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate position field in ModelPart.Vertex");
    }

    private Field findFloatField(int index) {
        Field cached = index == 0 ? mson_uField : mson_vField;
        if (cached != null) {
            return cached;
        }

        int found = 0;
        Class<?> type = this.getClass();
        while (type != null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType() == float.class) {
                    if (found == index) {
                        field.setAccessible(true);
                        if (index == 0) {
                            mson_uField = field;
                        } else {
                            mson_vField = field;
                        }
                        return field;
                    }
                    found++;
                }
            }
            type = type.getSuperclass();
        }

        throw new IllegalStateException("Unable to locate texture coordinate field " + index + " in ModelPart.Vertex");
    }

    @Override
    public Vector3f getPos() {
        try {
            return (Vector3f)findPosField().get(this);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read position from ModelPart.Vertex", e);
        }
    }

    @Override
    public float getU() {
        try {
            return findFloatField(0).getFloat(this);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read U from ModelPart.Vertex", e);
        }
    }

    @Override
    public float getV() {
        try {
            return findFloatField(1).getFloat(this);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Unable to read V from ModelPart.Vertex", e);
        }
    }
}
