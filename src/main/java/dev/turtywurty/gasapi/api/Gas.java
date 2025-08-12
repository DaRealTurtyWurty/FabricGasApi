package dev.turtywurty.gasapi.api;

public record Gas(String id) {
    public boolean matchesType(Gas gas) {
        return gas == this;
    }
}
