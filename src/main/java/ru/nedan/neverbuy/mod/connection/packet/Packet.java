package ru.nedan.neverbuy.mod.connection.packet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class Packet {
    private final JsonObject object;
    private final List<String> keys;
    private int pointer;

    public Packet(String action) {
        this.object = new JsonObject();
        this.object.addProperty("action", action);

        this.keys = new ArrayList<>();
        this.keys.add("action");
    }

    public Packet(JsonObject object) {
        this.object = object;

        if (!object.has("action")) {
            throw new IllegalArgumentException("Packet must contain action");
        }

        this.keys = new ArrayList<>(object.keySet());
    }

    public static Packet parse(String json) {
        return new Packet(JsonParser.parseString(json).getAsJsonObject());
    }

    public static Packet immutable(String action) {
        return new Packet(action) {
            private UnsupportedOperationException error() {
                return new UnsupportedOperationException("Immutable packet");
            }

            @Override
            public Packet writeString(String key, String value) {
                throw error();
            }

            @Override
            public Packet writeInt(String key, int value) {
                throw error();
            }

            @Override
            public Packet writeLong(String key, long value) {
                throw error();
            }

            @Override
            public Packet writeBoolean(String key, boolean value) {
                throw error();
            }

            @Override
            public Packet writeDouble(String key, double value) {
                throw error();
            }

            @Override
            public Packet writeObject(String key, JsonObject value) {
                throw error();
            }

            @Override
            public Packet writeArray(String key, JsonArray value) {
                throw error();
            }
        };
    }

    public String action() {
        return object.get("action").getAsString();
    }

    public Packet writeString(String key, String value) {
        object.addProperty(key, value);
        return this;
    }

    public Packet writeInt(String key, int value) {
        object.addProperty(key, value);
        return this;
    }

    public Packet writeLong(String key, long value) {
        object.addProperty(key, value);
        return this;
    }

    public Packet writeBoolean(String key, boolean value) {
        object.addProperty(key, value);
        return this;
    }

    public Packet writeDouble(String key, double value) {
        object.addProperty(key, value);
        return this;
    }

    public Packet writeObject(String key, JsonObject value) {
        object.add(key, value);
        return this;
    }

    public Packet writeArray(String key, JsonArray value) {
        object.add(key, value);
        return this;
    }

    public String getString(String key) {
        return object.get(key).getAsString();
    }

    public int getInt(String key) {
        return object.get(key).getAsInt();
    }

    public long getLong(String key) {
        return object.get(key).getAsLong();
    }

    public boolean getBoolean(String key) {
        return object.get(key).getAsBoolean();
    }

    public double getDouble(String key) {
        return object.get(key).getAsDouble();
    }

    public JsonObject getObject(String key) {
        return object.getAsJsonObject(key);
    }

    public JsonArray getArray(String key) {
        return object.getAsJsonArray(key);
    }

    private JsonElement next() {
        if (pointer >= keys.size()) {
            return null;
        }

        return object.get(keys.get(pointer++));
    }

    public String nextString() {
        JsonElement element = next();
        return element == null ? null : element.getAsString();
    }

    public int nextInt() {
        JsonElement element = next();
        return element == null ? 0 : element.getAsInt();
    }

    public long nextLong() {
        JsonElement element = next();
        return element == null ? 0L : element.getAsLong();
    }

    public boolean nextBoolean() {
        JsonElement element = next();
        return element != null && element.getAsBoolean();
    }

    public JsonObject nextObject() {
        JsonElement element = next();
        return element == null ? null : element.getAsJsonObject();
    }

    public JsonArray nextArray() {
        JsonElement element = next();
        return element == null ? null : element.getAsJsonArray();
    }

    public void resetReader() {
        pointer = 0;
    }

    public JsonObject asJson() {
        return object;
    }

    @Override
    public String toString() {
        return object.toString();
    }
}