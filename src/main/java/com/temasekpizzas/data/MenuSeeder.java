package com.temasekpizzas.data;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Menu;
import com.temasekpizzas.model.Product;

import java.math.BigDecimal;

public final class MenuSeeder {

    private MenuSeeder() {

    }

    public static Menu createMenu() {
        Menu menu = new Menu();

        Category mains = new Category(1, "Mains");

        Category pizza = new Category(2, "Pizza", mains);
        Category pasta = new Category(3, "Pasta", mains);

        Category beverages = new Category(4, "Beverages");
        Category desserts = new Category(5, "Desserts");

        menu.addProduct(new Product(
                1,
                "Hawaiian Pizza",
                "Tomato pizza sauce, melted mozzarella, ham (chicken ham or pork ham), and pineapple chunks.",
                new BigDecimal("14.90"),
                null,
                pizza));

        menu.addProduct(new Product(
                2,
                "Margherita Pizza",
                "Tomato sauce, mozzarella, fresh basil, olive oil.",
                new BigDecimal("12.90"),
                null,
                pizza));

        menu.addProduct(new Product(
                3,
                "Carbonara",
                "Spaghetti tossed in a rich parmesan cream sauce with smoky streaky bacon, sautéed button mushrooms, and a hint of garlic.",
                new BigDecimal("14.90"),
                null,
                pasta));

        menu.addProduct(new Product(
                4,
                "Aglio Olio",
                "Garlic, extra-virgin olive oil, red chili flakes, parsley, and grated Parmesan.",
                new BigDecimal("12.90"),
                null,
                pasta));

        menu.addProduct(new Product(
                5,
                "Hot Chocolate",
                "Velvety, rich cocoa whisked into steamed milk for a warm, comforting finish.",
                new BigDecimal("4.50"),
                null,
                beverages));

        menu.addProduct(new Product(
                6,
                "Thai Milk Tea",
                "Bold, spiced black tea with condensed and evaporated milk over crushed ice.",
                new BigDecimal("3.50"),
                null,
                beverages));

        menu.addProduct(new Product(
                7,
                "Chocolate Lava Cake",
                "Soft chocolate sponge hiding a melted chocolate center.",
                new BigDecimal("6.90"),
                null,
                desserts));

        return menu;
    }
}