package dev.turtywurty.gasapi.impl;

import dev.turtywurty.gasapi.GasApi;
import dev.turtywurty.gasapi.api.Gas;
import dev.turtywurty.gasapi.api.GasVariant;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.MergedComponentMap;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.Objects;

public final class GasVariantImpl implements GasVariant {
    public static GasVariant of(Gas gas, ComponentChanges components) {
        Objects.requireNonNull(gas, "Gas may not be null.");
        Objects.requireNonNull(components, "Components may not be null.");

        return new GasVariantImpl(gas, components);
    }

    public static GasVariant of(RegistryEntry<Gas> gas, ComponentChanges components) {
        Objects.requireNonNull(gas, "Gas may not be null.");

        return of(gas.value(), components);
    }

    private final Gas gas;
    private final ComponentChanges components;
    private final ComponentMap componentMap;
    private final int hashCode;

    private GasVariantImpl(Gas gas, ComponentChanges components) {
        this.gas = gas;
        this.components = components;
        this.componentMap = components == ComponentChanges.EMPTY ? ComponentMap.EMPTY : MergedComponentMap.create(ComponentMap.EMPTY, components);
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
    public ComponentChanges getComponents() {
        return this.components;
    }

    @Override
    public ComponentMap getComponentMap() {
        return this.componentMap;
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
        if(this == obj) return true;
        if(obj == null || getClass() != obj.getClass()) return false;

        GasVariantImpl that = (GasVariantImpl) obj;
        return this.hashCode == that.hashCode && this.gas.matchesType(that.gas) && componentsMatch(that.components);
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }
}
