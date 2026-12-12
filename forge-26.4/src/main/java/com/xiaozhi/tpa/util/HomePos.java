package com.xiaozhi.tpa.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

/**
 * A stored position: coordinates, facing angles and the dimension it belongs to.
 * Serialized to/from NBT so homes and the "back" position survive restarts.
 */
public class HomePos {
    public final double x, y, z;
    public final float yaw, pitch;
    public final Identifier dimension;

    public HomePos(double x, double y, double z, float yaw, float pitch, Identifier dimension) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.dimension = dimension;
    }

    public CompoundTag toNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("x", x);
        tag.putDouble("y", y);
        tag.putDouble("z", z);
        tag.putFloat("yaw", yaw);
        tag.putFloat("pitch", pitch);
        tag.putString("dim", dimension.toString());
        return tag;
    }

    public static HomePos fromNBT(CompoundTag tag) {
        Identifier dim = Identifier.tryParse(tag.getStringOr("dim", "minecraft:overworld"));
        if (dim == null) {
            dim = Identifier.tryParse("minecraft:overworld");
            if (dim == null) {
                dim = Identifier.fromNamespaceAndPath("minecraft", "overworld");
            }
        }
        return new HomePos(tag.getDoubleOr("x", 0), tag.getDoubleOr("y", 0), tag.getDoubleOr("z", 0),
                tag.getFloatOr("yaw", 0), tag.getFloatOr("pitch", 0), dim);
    }
}
