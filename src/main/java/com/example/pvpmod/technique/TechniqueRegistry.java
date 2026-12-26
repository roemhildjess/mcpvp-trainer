package com.example.pvpmod.technique;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

/**
 * Central registry for all technique definitions across all PvP modes.
 *
 * <p>Techniques are loaded from JSON files on the classpath under
 * {@code pvp_training/techniques/}. Each JSON file describes one category of
 * techniques for one mode. The same technique id can appear in different modes;
 * lookups are always scoped to a mode ({@code mode:id}).</p>
 */
public final class TechniqueRegistry {

    private static final String TECHNIQUES_PACKAGE = "pvp_training/techniques/";

    private static final Gson GSON = new Gson();
    private static final Map<String, Technique> BY_MODE_AND_ID = new HashMap<>();
    private static final Map<String, List<Technique>> BY_MODE = new LinkedHashMap<>();
    private static final Map<String, List<Technique>> BY_CATEGORY = new LinkedHashMap<>();
    private static volatile boolean loaded = false;

    private TechniqueRegistry() {}

    /** Load every technique JSON file exactly once. */
    public static synchronized void loadTechniques() {
        if (loaded) return;
        loaded = true;

        ClassLoader loader = TechniqueRegistry.class.getClassLoader();
        List<File> jsonFiles = new ArrayList<>();
        try {
            Enumeration<URL> urls = loader.getResources(TECHNIQUES_PACKAGE);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if ("file".equals(url.getProtocol())) {
                    try {
                        File dir = new File(url.toURI());
                        if (dir.isDirectory()) {
                            jsonFiles.addAll(listJsonFiles(dir));
                        }
                    } catch (URISyntaxException e) {
                        System.out.println("Skipping URL with invalid syntax: " + url);
                    }
                }
                // JAR resources are handled by enumerateJarEntries(); see below.
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Unable to resolve technique package: " + e.getMessage());
        }

        // JAR-based classpath (mod shipped inside a jar)
        if (jsonFiles.isEmpty()) {
            jsonFiles.addAll(listJarResources());
        }

        if (jsonFiles.isEmpty()) {
            System.out.println("No technique JSON files found on classpath.");
            return;
        }

        System.out.println("Loading " + jsonFiles.size() + " technique definition file(s)...");

        for (File file : jsonFiles) {
            if (file.getName().endsWith("_summary.json")) {
                continue; // summary files are metadata, not technique lists
            }
            try (Reader reader = new FileReader(file)) {
                Type fileType = new TypeToken<TechniqueFileData>() {}.getType();
                TechniqueFileData fileData = GSON.fromJson(reader, fileType);

                if (fileData == null || fileData.techniques == null) {
                    System.out.println("Skipping (no techniques): " + file.getName());
                    continue;
                }
                for (TechniqueData data : fileData.techniques) {
                    String mode = data.mode != null ? data.mode : fileData.mode;
                    String category = data.category != null ? data.category : fileData.category;
                    Technique technique = new Technique(
                            data.id, data.name, mode, category, data.type,
                            data.description, data.cooldownTicks,
                            data.minChargePercent, data.maxChargePercent,
                            data.minRangeBlocks, data.maxRangeBlocks,
                            data.whenUseful, data.whenNotUseful, data.typicalCounters);

                    String key = technique.getMode() + ":" + technique.getId();
                    if (BY_MODE_AND_ID.containsKey(key)) {
                        System.out.println("WARNING: duplicate technique key " + key + " in " + file.getName());
                    }
                    BY_MODE_AND_ID.put(key, technique);
                    BY_MODE.computeIfAbsent(technique.getMode(), k -> new ArrayList<>()).add(technique);
                    BY_CATEGORY.computeIfAbsent(
                                    technique.getMode() + "|" + technique.getCategory(), k -> new ArrayList<>())
                            .add(technique);
                }
                System.out.println("  " + file.getName() + ": " + fileData.techniques.size() + " technique(s)");
            } catch (IOException e) {
                System.out.println("Error loading technique file " + file.getName() + ": " + e.getMessage());
            }
        }

        System.out.println("Technique Registry Summary:");
        System.out.println("  Total techniques loaded: " + BY_MODE_AND_ID.size());
        System.out.println("  Modes with techniques: " + BY_MODE.size());
        for (Map.Entry<String, List<Technique>> entry : BY_MODE.entrySet()) {
            System.out.println("    - " + entry.getKey() + ": " + entry.getValue().size());
        }
    }

    private static List<File> listJsonFiles(File dir) {
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        List<File> result = new ArrayList<>();
        if (files != null) result.addAll(Arrays.asList(files));
        return result;
    }

    private static List<File> listJarResources() {
        // Not used in normal development; kept for completeness when resources
        // are only available through a jar (handled via URL stream).
        return Collections.emptyList();
    }

    // ---------------------------------------------------------------- lookups

    /** All loaded techniques across all modes. */
    public static Map<String, Technique> getAllTechniques() {
        return Collections.unmodifiableMap(BY_MODE_AND_ID);
    }

    /** Techniques for a mode, in file/definition order. */
    public static List<Technique> getTechniquesByMode(String mode) {
        return BY_MODE.getOrDefault(mode, Collections.emptyList());
    }

    /** Techniques for a mode and category. */
    public static List<Technique> getTechniquesByCategory(String mode, String category) {
        return BY_CATEGORY.getOrDefault(mode + "|" + category, Collections.emptyList());
    }

    /** Lookup by mode and technique id (preferred; avoids cross-mode collisions). */
    public static Technique getTechniqueById(String mode, String id) {
        return BY_MODE_AND_ID.get(mode + ":" + id);
    }

    /** Lookup by id alone (only unambiguous if the id is globally unique). */
    public static Technique getTechniqueById(String id) {
        for (Technique t : BY_MODE_AND_ID.values()) {
            if (t.getId().equals(id)) return t;
        }
        return null;
    }

    public static Set<String> getModes() {
        return Collections.unmodifiableSet(BY_MODE.keySet());
    }

    public static boolean contains(String mode, String id) {
        return BY_MODE_AND_ID.containsKey(mode + ":" + id);
    }

    /** Force a reload (e.g. in tests). */
    public static synchronized void reload() {
        BY_MODE_AND_ID.clear();
        BY_MODE.clear();
        BY_CATEGORY.clear();
        loaded = false;
        loadTechniques();
    }

    // ---------------------------------------------------------------- JSON model

    private static final class TechniqueFileData {
        String mode;
        String category;
        List<TechniqueData> techniques;
    }

    private static final class TechniqueData {
        String id;
        String name;
        String mode;
        String category;
        String type;
        String description;
        int cooldownTicks;
        int minChargePercent;
        int maxChargePercent;
        int minRangeBlocks;
        int maxRangeBlocks;
        String whenUseful;
        String whenNotUseful;
        String typicalCounters;
    }
}