package com.nyfaria.perfectplushieapi.init;

/**
 * Tracks whether {@link PlushieBlockEntityInit} has already run without forcing
 * that class to initialize. The MinecraftServer mixin uses this to avoid the
 * un-freeze/re-freeze dance when a consumer mod has already registered the block
 * entity types at the correct time.
 */
public final class PlushieBlockEntityInitState {
    private static volatile boolean loaded;

    private PlushieBlockEntityInitState() {
    }

    public static void markLoaded() {
        loaded = true;
    }

    public static boolean isLoaded() {
        return loaded;
    }
}
