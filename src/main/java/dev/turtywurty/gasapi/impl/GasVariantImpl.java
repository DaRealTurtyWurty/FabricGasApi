package dev.turtywurty.gasapi.impl;

import dev.turtywurty.gasapi.GasApi;
import dev.turtywurty.gasapi.api.Gas;
import dev.turtywurty.gasapi.api.GasVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;

import java.util.Objects;

public final class GasVariantImpl implements GasVariant {
    public static GasVariant of(Gas gas, DataComponentPatch components) {
        Objects.requireNonNull(gas, "Gas may not be null.");
        Objects.requireNonNull(components, "Components may not be null.");

        return new GasVariantImpl(gas, components);
    }

    public static GasVariant of(Holder<Gas> gas, DataComponentPatch components) {
        Objects.requireNonNull(gas, "Gas may not be null.");

        return of(gas.value(), components);
    }

    private final Gas gas;
    private final DataComponentPatch components;
    private final DataComponentMap componentMap;
    private final int hashCode;

    private GasVariantImpl(Gas gas, DataComponentPatch components) {
        this.gas = gas;
        this.components = components;
        this.componentMap = components == DataComponentPatch.EMPTY ? DataComponentMap.EMPTY : PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, components);
        this.hashCode = Objects.hash(gas, components);
    }

    @Override
    public boolean isBlank() {
        return this.gas.matchesType(GasApi.EMPTY);
    }

    @Override
    public Gas getObject() {
        return this.gas;
    }

    @Override
    public DataComponentPatch getComponentsPatch() {
        return this.components;
    }

    @Override
    public DataComponentMap getComponents() {
        return this.componentMap;
    }

    @Override
    public Holder<Gas> typeHolder() {
        return getGas().builtInRegistryHolder();
    }

    @Override
    public String toString() {
        return "GasVariantImpl{" +
                "gas=" + gas +
                ", components=" + components +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        GasVariantImpl that = (GasVariantImpl) obj;
        return this.hashCode == that.hashCode && this.gas.matchesType(that.gas) && componentsMatch(that.components);
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }
}
