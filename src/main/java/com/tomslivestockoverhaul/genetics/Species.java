package com.tomslivestockoverhaul.genetics;

/**
 * The five mob types this mod applies genetic skin traits to.
 * `id` is the lowercase key used in trait registration, config keys and texture paths.
 */
public enum Species {
    SHEEP("sheep"),
    CHICKEN("chicken"),
    COW("cow"),
    PIG("pig"),
    WOLF("wolf");

    public final String id;

    Species(String id) {
        this.id = id;
    }
}
