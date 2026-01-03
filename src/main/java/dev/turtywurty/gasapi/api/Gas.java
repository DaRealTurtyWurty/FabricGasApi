package dev.turtywurty.gasapi.api;

import dev.turtywurty.gasapi.GasApi;
import net.minecraft.core.Holder;

import java.util.Objects;

public final class Gas {
    private final String id;
    private final Holder.Reference<Gas> builtInRegistryHolder = GasApi.GASES.createIntrusiveHolder(this);

    public Gas(String id) {
        this.id = id;
    }

    public boolean matchesType(Gas gas) {
        return gas == this;
    }

    public String id() {
        return id;
    }

    @Deprecated
    public Holder.Reference<Gas> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Gas) obj;
        return Objects.equals(this.id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Gas[" +
                "id=" + id + ']';
    }
}
