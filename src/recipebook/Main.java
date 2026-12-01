package recipebook;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static RecipeService service;

    public static void main(String[] args) {
        try {
            service = new RecipeService();
        } catch (IOException e) {
            System.out.println("FATAL: Could not load recipes: " + e.getMessage());
            return;
        }
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1 -> addRecipe();
                case 2 -> viewAll();
                case 3 -> search();
                case 4 -> viewDetails();
                case 5 -> toggleFavourite();
                case 6 -> viewFavourites();
                case 7 -> reportMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void showMenu() {
        System.out.println("\nRECIPE BOOK MENU");
        System.out.println("1. Add recipe");
        System.out.println("2. View all recipes");
        System.out.println("3. Search by name or ingredient");
        System.out.println("4. View recipe details");
        System.out.println("5. Mark or unmark favourite");
        System.out.println("6. View favourites");
        System.out.println("7. View and save collection report");
        System.out.println("0. Exit");
    }

    private static void addRecipe() {
        System.out.print("Recipe name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be blank."); return; }
        if (service.nameExists(name)) { System.out.println("Recipe name already exists."); return; }

        System.out.println("RECIPE TYPES");
        System.out.println("1. Vegetarian");
        System.out.println("2. Nonvegetarian");
        int typeChoice = readInt("Choose type: ");
        if (typeChoice != 1 && typeChoice != 2) { System.out.println("Invalid type."); return; }

        String[] ingredients = new String[3];
        for (int i = 0; i < 3; i++) {
            System.out.print("Ingredient " + (i + 1) + ": ");
            String ing = scanner.nextLine().trim();
            if (ing.isEmpty()) { System.out.println("Ingredient cannot be blank."); return; }
            ingredients[i] = ing;
        }

        System.out.print("Instructions: ");
        String instr = scanner.nextLine().trim();
        if (instr.isEmpty()) { System.out.println("Instructions cannot be blank."); return; }

        int id = service.nextId();
        Recipe r = (typeChoice == 1)
                ? new VegetarianRecipe(id, name, ingredients, instr, false)
                : new NonVegetarianRecipe(id, name, ingredients, instr, false);

        try {
            service.addRecipe(r);
            System.out.println("Recipe " + id + " saved. Favourite: false");
        } catch (IOException e) {
            System.out.println("Error saving recipe: " + e.getMessage());
        }
    }

    private static void viewAll() {
        List<Recipe> all = service.getAll();
        if (all.isEmpty()) { System.out.println("No records found."); return; }
        for (Recipe r : all) printRow(r);
    }

    private static void search() {
        System.out.print("Search name or ingredient: ");
        String q = scanner.nextLine().trim();
        if (q.isEmpty()) { System.out.println("Search text cannot be blank."); return; }
        List<Recipe> results = service.search(q);
        if (results.isEmpty()) { System.out.println("No records found."); return; }
        for (Recipe r : results) printRow(r);
    }

    private static void viewDetails() {
        int id = readInt("Enter recipe ID: ");
        Recipe r = service.findById(id);
        if (r == null) { System.out.println("No recipe with ID " + id + "."); return; }
        System.out.println("Name: " + r.getName());
        System.out.println("Type: " + r.getTypeLabel());
        System.out.println("Ingredients:");
        String[] ing = r.getIngredients();
        for (int i = 0; i < ing.length; i++) {
            System.out.println("  " + (i + 1) + ". " + ing[i]);
        }
        System.out.println("Instructions: " + r.getInstructions());
        System.out.println("Favourite: " + r.isFavourite());
    }

    private static void toggleFavourite() {
        int id = readInt("Enter recipe ID: ");
        try {
            if (service.toggleFavourite(id)) {
                Recipe r = service.findById(id);
                System.out.println("Recipe " + id + " favourite set to: " + r.isFavourite());
            } else {
                System.out.println("No recipe with ID " + id + ".");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewFavourites() {
        List<Recipe> favs = service.favourites();
        if (favs.isEmpty()) { System.out.println("No favourite recipes."); return; }
        for (Recipe r : favs) printRow(r);
    }

    private static void reportMenu() {
        int[] c = service.counts();
        System.out.println("\n=== COLLECTION REPORT ===");
        System.out.println("Total recipes: " + c[0]);
        System.out.println("Vegetarian: " + c[1]);
        System.out.println("Nonvegetarian: " + c[2]);
        System.out.println("Favourite recipes: " + c[3]);

        System.out.print("Save report? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            try {
                service.saveReport();
                System.out.println("Report saved to data/report.txt");
            } catch (IOException e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static void printRow(Recipe r) {
        System.out.printf("%d | %s | %s%s%n",
                r.getId(), r.getName(), r.getTypeLabel(),
                r.isFavourite() ? " | FAVOURITE" : "");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}