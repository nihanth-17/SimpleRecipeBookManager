package recipebook;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    public static final String DATA_DIR = "data";
    public static final String RECIPES_FILE = DATA_DIR + "/recipes.txt";
    public static final String REPORT_FILE = DATA_DIR + "/report.txt";

    /** Loads all recipes. Returns empty list if file missing. Throws on invalid data. */
    public static List<Recipe> loadRecipes() throws IOException {
        ensureDataDir();
        List<Recipe> recipes = new ArrayList<>();
        Path path = Paths.get(RECIPES_FILE);
        if (!Files.exists(path)) return recipes;

        Set<Integer> seenIds = new HashSet<>();
        Set<String> seenNames = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 8) {
                    throw new IOException("Invalid field count at line " + lineNo);
                }
                try {
                    int id = Integer.parseInt(f[0]);
                    if (id <= 0) throw new IOException("Non-positive ID at line " + lineNo);
                    if (!seenIds.add(id)) throw new IOException("Duplicate ID at line " + lineNo);

                    String type = f[1];
                    String name = f[2];
                    String ing1 = f[3];
                    String ing2 = f[4];
                    String ing3 = f[5];
                    String instr = f[6];
                    String favStr = f[7];

                    if (name.isBlank() || ing1.isBlank() || ing2.isBlank()
                            || ing3.isBlank() || instr.isBlank()) {
                        throw new IOException("Blank field at line " + lineNo);
                    }
                    String nameKey = name.trim().toLowerCase(Locale.ROOT);
                    if (!seenNames.add(nameKey)) {
                        throw new IOException("Duplicate name at line " + lineNo);
                    }

                    boolean fav;
                    if (favStr.equals("true")) fav = true;
                    else if (favStr.equals("false")) fav = false;
                    else throw new IOException("Invalid favourite at line " + lineNo);

                    String[] ingredients = {ing1, ing2, ing3};
                    Recipe r;
                    if (type.equals("VEG")) {
                        r = new VegetarianRecipe(id, name, ingredients, instr, fav);
                    } else if (type.equals("NONVEG")) {
                        r = new NonVegetarianRecipe(id, name, ingredients, instr, fav);
                    } else {
                        throw new IOException("Invalid type at line " + lineNo);
                    }
                    recipes.add(r);
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid ID at line " + lineNo);
                }
            }
        }
        return recipes;
    }

    /** Saves recipes atomically via temp file. */
    public static void saveRecipes(List<Recipe> recipes) throws IOException {
        ensureDataDir();
        Path target = Paths.get(RECIPES_FILE);
        Path temp = Paths.get(RECIPES_FILE + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Recipe r : recipes) {
                String[] ing = r.getIngredients();
                String type = r instanceof VegetarianRecipe ? "VEG" : "NONVEG";
                String line = String.join("|",
                        String.valueOf(r.getId()),
                        type,
                        r.getName(),
                        ing[0], ing[1], ing[2],
                        r.getInstructions(),
                        String.valueOf(r.isFavourite()));
                writer.write(line);
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Saves a report of collection counts. */
    public static void saveReport(List<Recipe> recipes) throws IOException {
        ensureDataDir();
        int veg = 0, nonVeg = 0, favs = 0;
        for (Recipe r : recipes) {
            if (r instanceof VegetarianRecipe) veg++;
            else nonVeg++;
            if (r.isFavourite()) favs++;
        }

        Path target = Paths.get(REPORT_FILE);
        Path temp = Paths.get(REPORT_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            writer.write("=== RECIPE COLLECTION REPORT ===");
            writer.newLine();
            writer.write("Total recipes: " + recipes.size());
            writer.newLine();
            writer.write("Vegetarian: " + veg);
            writer.newLine();
            writer.write("Nonvegetarian: " + nonVeg);
            writer.newLine();
            writer.write("Favourite recipes: " + favs);
            writer.newLine();
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void ensureDataDir() throws IOException {
        Path dir = Paths.get(DATA_DIR);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }
}