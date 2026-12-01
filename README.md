# 🍲 Simple Recipe Book Manager

A console-based Java application for managing personal recipes. This project was built to demonstrate core Java skills, including Object-Oriented Programming (OOP), Collections, Arrays, and File I/O handling.

## ✨ Features

- **Two Recipe Types:** Supports Vegetarian and Nonvegetarian recipes using inheritance.
- **Fixed Ingredient Format:** Each recipe stores exactly 3 ingredients in an ordered array.
- **Search & View:** Search for recipes by name or by ingredient fragment (case-insensitive). View full instructions and details.
- **Favourites:** Mark or unmark recipes as favourites for quick access.
- **Collection Report:** Generate and save a report of your recipe totals to a text file.
- **Data Persistence:** Recipes are saved to a local text file (`data/recipes.txt`) and loaded automatically on startup.

## 🛠️ Core Java Skills Demonstrated

- **OOP:** Abstract classes (`Recipe`), inheritance (`VegetarianRecipe`, `NonVegetarianRecipe`), encapsulation (private fields), and polymorphism (`getTypeLabel()`).
- **Arrays:** Fixed-size `String[3]` arrays to store ingredients, implementing defensive copying (`clone()`) to protect data.
- **Collections:** `ArrayList` to store dynamic recipe records and `HashSet` to prevent duplicate recipe names.
- **File Handling:** Reading and writing to UTF-8 text files using Java NIO (`Files.newBufferedReader`), with atomic saves using temporary files (`Files.move`).
- **Input Validation:** Robust validation for blank fields, duplicate names, and invalid file data.

## 🚀 How to Run

### Prerequisites
- **Java Development Kit (JDK):** JDK 21 or higher.
- **IDE:** IntelliJ IDEA, Eclipse, or VS Code (IntelliJ recommended).

### Steps
1. Clone this repository to your local machine.
   ```bash
   git clone https://github.com/nihanth-17/SimpleRecipeBookManager.git
