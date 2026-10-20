package PersistanceLayer.Models;

import java.util.*;

public class Recipe {
    private UUID id;
    private MenuItem menuItem;
    private Map<Ingredient, Double> ingridients = new HashMap<>();
    private String urlImage;
}
