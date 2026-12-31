package com.aquaflow.customer.repositories;

import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.interfaces.ProductRepository;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Sample water product catalog used in Demo Mode.
 * Shares persistent product storage with Admin Module when LocalStorageHelper is provided.
 */
public class LocalProductRepository implements ProductRepository {

    private final LocalStorageHelper storage;
    private final List<Product> fallbackProducts;

    public LocalProductRepository() {
        this.storage = null;
        this.fallbackProducts = buildSampleCatalog();
    }

    public LocalProductRepository(LocalStorageHelper storage) {
        this.storage = storage;
        this.fallbackProducts = buildSampleCatalog();
        ensureProductsSeeded();
    }

    private void ensureProductsSeeded() {
        if (storage == null) return;
        List<Product> existing = storage.loadProducts();
        if (existing.isEmpty()) {
            storage.saveProducts(buildSampleCatalog());
        }
    }

    private List<Product> currentCatalog() {
        if (storage != null) {
            List<Product> stored = storage.loadProducts();
            if (!stored.isEmpty()) {
                Collections.sort(stored, Comparator.comparingInt(Product::getSortOrder));
                return stored;
            }
        }
        return fallbackProducts;
    }

    private List<Product> buildSampleCatalog() {
        List<Product> list = new ArrayList<>();

        list.add(new Product(
                "prod_19l",
                "19L Water Bottle",
                Constants.CAT_DISPENSER,
                "19 Litres • Dispenser Jar",
                320,
                "Tamper-sealed pure mineral refill jar for dispensers.",
                "Our flagship 19-litre dispenser bottle is filled using a 7-stage RO & UV purification process and fortified with essential minerals for crisp, refreshing taste. Ideal for homes, offices, and daily family hydration. Includes hygienic heat-sealed cap.",
                "img_bottle_19l",
                120,
                true,
                "7.2 – 7.6",
                "110 – 130 mg/L",
                "Tamper-Evident Heat Seal",
                1
        ));

        list.add(new Product(
                "prod_12l",
                "12L Water Bottle",
                Constants.CAT_FAMILY,
                "12 Litres • Handle Jar",
                230,
                "Easy-carry 12L bottle with integrated top handle.",
                "Compact yet generous, the 12-litre AquaFlow bottle is designed for easy lifting and countertop pouring. Balanced mineral profile keeps every glass light and crisp, making it a favorite for small households and apartments.",
                "img_bottle_12l",
                90,
                true,
                "7.2 – 7.5",
                "105 – 125 mg/L",
                "Double-Lock Safety Cap",
                2
        ));

        list.add(new Product(
                "prod_6l",
                "6L Water Bottle",
                Constants.CAT_FAMILY,
                "6 Litres • Family Bottle",
                160,
                "Lightweight 6L bottle for kitchen & short trips.",
                "Perfect for fridge storage, cooking, and weekend family outings. Our 6-litre bottle features a sturdy side handle and BPA-free food-grade PET construction to preserve freshness from plant to doorstep.",
                "img_bottle_6l",
                100,
                true,
                "7.3 – 7.6",
                "110 – 135 mg/L",
                "Airtight Screw Cap",
                3
        ));

        list.add(new Product(
                "prod_1_5l_pack",
                "1.5L Water Pack",
                Constants.CAT_PACKS,
                "6 Bottles × 1.5 Litres",
                540,
                "Shrink-wrapped pack of six 1.5L mineral bottles.",
                "Convenient dining and travel pack containing six 1.5-litre sealed mineral water bottles. Lab-tested for purity with balanced calcium and magnesium electrolytes to keep the entire family hydrated.",
                "img_pack_1_5l",
                80,
                true,
                "7.2 – 7.6",
                "115 – 130 mg/L",
                "Factory Sealed 6-Pack",
                4
        ));

        list.add(new Product(
                "prod_500ml_case",
                "500ml Water Pack",
                Constants.CAT_PACKS,
                "12 Bottles × 500ml",
                480,
                "Grab-and-go case of twelve 500ml bottles.",
                "Tailored for commuters, gyms, schools, and meetings. Each 500ml bottle fits standard cup holders and delivers clean, refreshing hydration wherever your day takes you.",
                "img_pack_500ml",
                75,
                false,
                "7.2 – 7.5",
                "105 – 120 mg/L",
                "Shrink-Wrapped Carton",
                5
        ));

        list.add(new Product(
                "prod_330ml_case",
                "330ml Event Case",
                Constants.CAT_EVENTS,
                "24 Bottles × 330ml",
                720,
                "Guest-ready carton of twenty-four 330ml bottles.",
                "Designed for offices, conferences, weddings, and family gatherings. Chilled-ready compact bottles reduce waste while serving guests crisp, certified mineral water.",
                "img_pack_330ml",
                50,
                false,
                "7.2 – 7.6",
                "110 – 130 mg/L",
                "Sealed Event Carton",
                6
        ));

        return list;
    }

    @Override
    public void getAllProducts(DataCallback<List<Product>> callback) {
        List<Product> available = new ArrayList<>();
        for (Product p : currentCatalog()) {
            if (p.isAvailable()) {
                available.add(p);
            }
        }
        callback.onSuccess(available);
    }

    @Override
    public void getPopularProducts(DataCallback<List<Product>> callback) {
        List<Product> popular = new ArrayList<>();
        for (Product p : currentCatalog()) {
            if (p.isAvailable() && p.isPopular()) {
                popular.add(p);
            }
        }
        callback.onSuccess(popular);
    }

    @Override
    public void getProductById(String productId, DataCallback<Product> callback) {
        for (Product p : currentCatalog()) {
            if (p.getProductId() != null && p.getProductId().equals(productId)) {
                callback.onSuccess(p);
                return;
            }
        }
        callback.onError("Product not found.");
    }

    @Override
    public List<String> getCategories() {
        return Arrays.asList(
                Constants.CAT_ALL,
                Constants.CAT_DISPENSER,
                Constants.CAT_FAMILY,
                Constants.CAT_PACKS,
                Constants.CAT_EVENTS
        );
    }
}
