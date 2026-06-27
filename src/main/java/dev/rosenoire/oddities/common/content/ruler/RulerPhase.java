package dev.rosenoire.oddities.common.content.ruler;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum RulerPhase implements StringRepresentable {
    NOT_USING("not_using"),
    FIRST_SEGMENT_SET("first_segment_set"),
    SECOND_SEGMENT_SET("second_segment_set"),

    ;

    public static final @NonNull EnumCodec<RulerPhase> CODEC = StringRepresentable.fromEnum(RulerPhase::values);
    public static final @NonNull StreamCodec<RegistryFriendlyByteBuf, RulerPhase> NETWORK_CODEC = ByteBufCodecs.VAR_INT
            .map(i -> RulerPhase.values()[i], RulerPhase::ordinal)
            .cast();

    private final @NonNull String serializedName;

    RulerPhase(@NonNull String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public @NonNull String getSerializedName() {
        return this.serializedName;
    }
}
