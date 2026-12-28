package com.shop.utilities;

/** Settings come from -D system properties, with defaults. */
public final class Config {
    private Config() {}
    public static String get(String key, String fallback) { return System.getProperty(key, fallback); }
}
