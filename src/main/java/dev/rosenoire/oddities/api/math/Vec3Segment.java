package dev.rosenoire.oddities.api.math;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public record Vec3Segment(@NonNull Vec3 first, @NonNull Vec3 second) {
    public static final @NonNull Vec3Segment IDENTITY = new Vec3Segment(Vec3.ZERO, Vec3.ZERO);

    public static final @NonNull Codec<Vec3Segment> CODEC = RecordCodecBuilder.create(i -> i
            .group(
                    Vec3.CODEC.fieldOf("first").forGetter(Vec3Segment::first),
                    Vec3.CODEC.fieldOf("second").forGetter(Vec3Segment::second)
            )
            .apply(i, Vec3Segment::new)
    );

    public static final @NonNull StreamCodec<RegistryFriendlyByteBuf, Vec3Segment> NETWORK_CODEC = StreamCodec.composite(
            Vec3.STREAM_CODEC, Vec3Segment::first,
            Vec3.STREAM_CODEC, Vec3Segment::second,
            Vec3Segment::new
    );

    public static @NonNull Vec3Segment first(@NonNull Vec3 first) {
        return IDENTITY.withFirst(first);
    }

    public static @NonNull Vec3Segment second(@NonNull Vec3 second) {
        return IDENTITY.withSecond(second);
    }

    public @NonNull Vec3Segment withFirst(@NonNull Vec3 first) {
        return new Vec3Segment(first, this.second());
    }

    public @NonNull Vec3Segment withSecond(@NonNull Vec3 second) {
        return new Vec3Segment(this.first(), second);
    }

    public @NonNull Vec3Segment add(@NonNull Vec3 vector) {
        return this.addFirst(vector).addSecond(vector);
    }

    public @NonNull Vec3Segment addFirst(@NonNull Vec3 vector) {
        return this.withFirst(this.first().add(vector));
    }

    public @NonNull Vec3Segment addSecond(@NonNull Vec3 vector) {
        return this.withSecond(this.second().add(vector));
    }
}
