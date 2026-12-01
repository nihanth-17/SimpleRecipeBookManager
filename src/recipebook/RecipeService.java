package recipebook;

import java.io.IOException;
import java.util.*;

public class RecipeService {
    private final List<Recipe> recipes = new ArrayList<>();
    private final Set<String> nameKeys = new HashSet<>();

    public RecipeService() throws IOException {
        List<Recipe> loaded = FileManager.loadRecipes();
        for (Recipe r : loaded) {
            recipes.add(r);
            nameKeys.add(normalize(r.getName()));
        }
    }

    public List<Recipe> getAll() {
        return Collections.unmodifiableList(recipes);
    }

    public int nextId() {
        int max = 0;
        for (Recipe r : recipes) if (r.getId() > max) max = r.getId();
        return max + 1;
    }

    public boolean nameExists(String name) {
        return nameKeys.contains(normalize(name));
    }

    public void addRecipe(Recipe recipe) throws IOException {
        recipes.add(recipe);
        nameKeys.add(normalize(recipe.getName()));
        try {
            FileManager.saveRecipes(recipes);
        } catch (IOException e) {
            // rollback in memory
            recipes.remove(recipe);
            nameKeys.remove(normalize(recipe.getName()));
            throw e;
        }
    }

    public List<Recipe> search(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Recipe> results = new ArrayList<>();
        for (Recipe r : recipes) {
            boolean match = r.getName().toLowerCase(Locale.ROOT).contains(q);
            if (!match) {
                for (String ing : r.getIngredients()) {
                    if (ing.toLowerCase(Locale.ROOT).contains(q)) {
                        match = true;
                        break;
                    }
                }
            }
            if (match) results.add(r);
        }
        return results;
    }

    public Recipe findById(int id) {
        for (Recipe r : recipes) if (r.getId() == id) return r;
        return null;
    }

    public boolean toggleFavourite(int id) throws IOException {
        Recipe r = findById(id);
        if (r == null) return false;
        boolean old = r.isFavourite();
        r.setFavourite(!old);
        try {
            FileManager.saveRecipes(recipes);
        } catch (IOException e) {
            r.setFavourite(old);
            throw e;
        }
        return true;
    }

    public List<Recipe> favourites() {
        List<Recipe> out = new ArrayList<>();
        for (Recipe r : recipes) if (r.isFavourite()) out.add(r);
        return out;
    }

    public void saveReport() throws IOException {
        FileManager.saveReport(recipes);
    }

    public int[] counts() {
        int veg = 0, nonVeg = 0, fav = 0;
        for (Recipe r : recipes) {
            if (r instanceof VegetarianRecipe) veg++;
            else nonVeg++;
            if (r.isFavourite()) fav++;
        }
        return new int[]{recipes.size(), veg, nonVeg, fav};
    }

    private String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}