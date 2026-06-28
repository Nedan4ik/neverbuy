package ru.nedan.neverbuy.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class Configuration {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final TypeToken<HashMap<String, Object>> TYPE =
            new TypeToken<>() {};

    private final File file;
    private final Map<String, Object> values;

    private Configuration(File file, Map<String, Object> values) {
        this.file = file;
        this.values = values;
    }

    public static Configuration fromMap(Map<String, Object> values) {
        return new Configuration(
                null,
                values == null ? new HashMap<>() : new HashMap<>(values)
        );
    }

    public static Configuration fromString(String json) {
        Map<String, Object> map = GSON.fromJson(json, TYPE.getType());

        if (map == null) {
            map = new HashMap<>();
        }

        return new Configuration(null, map);
    }

    public static Configuration readFile(File file, String defaultContent) {
        try {
            if (!file.exists()) {
                File parent = file.getParentFile();

                if (parent != null) {
                    parent.mkdirs();
                }

                Files.writeString(file.toPath(), defaultContent);
            }

            String content = Files.readString(file.toPath());

            Map<String, Object> map = GSON.fromJson(content, TYPE.getType());

            if (map == null) {
                map = new HashMap<>();
            }

            return new Configuration(file, map);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load config " + file.getAbsolutePath(), e);
        }
    }

    public void save() {
        try {
            Files.writeString(file.toPath(), GSON.toJson(values));
        } catch (Exception e) {
            throw new RuntimeException("Cannot save config " + file.getAbsolutePath(), e);
        }
    }

    public boolean contains(String key) {
        return values.containsKey(key);
    }

    public Object get(String key) {
        return values.get(key);
    }

    public String getString(String key) {
        return getString(key, null);
    }

    public String getString(String key, String defaultValue) {
        Object value = values.get(key);
        return value == null ? defaultValue : String.valueOf(value);
    }

    public int getInt(String key) {
        return getInt(key, 0);
    }

    public int getInt(String key, int defaultValue) {
        Object value = values.get(key);

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Number number) {
            return number.intValue();
        }

        try {
            return Integer.parseInt(value.toString());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    public long getLong(String key) {
        return getLong(key, 0L);
    }

    public long getLong(String key, long defaultValue) {
        Object value = values.get(key);

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        try {
            return Long.parseLong(value.toString());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        Object value = values.get(key);

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Boolean bool) {
            return bool;
        }

        return Boolean.parseBoolean(value.toString());
    }

    public double getDouble(String key) {
        return getDouble(key, 0D);
    }

    public double getDouble(String key, double defaultValue) {
        Object value = values.get(key);

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        try {
            return Double.parseDouble(value.toString());
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    public void set(String key, Object value) {
        values.put(key, value);
    }

    public void remove(String key) {
        values.remove(key);
    }

    public Map<String, Object> values() {
        return values;
    }

    public File file() {
        return file;
    }

    @Override
    public String toString() {
        return GSON.toJson(values);
    }
}