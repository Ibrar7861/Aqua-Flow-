package com.aquaflow.admin.repositories;

import com.aquaflow.admin.interfaces.AdminProductRepository;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.repositories.LocalProductRepository;
import com.aquaflow.customer.repositories.LocalStorageHelper;
import com.aquaflow.customer.utils.Constants;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Admin product catalog repository sharing persistent storage with LocalProductRepository.
 * Any add/edit/delete or price/availability update is immediately visible to the Customer Module.
 */
public class LocalAdminProductRepository implements AdminProductRepository {

    private final LocalStorageHelper storage;

    public LocalAdminProductRepository(LocalStorageHelper storage) {
        this.storage = storage;
        // Ensures default catalog is seeded if Admin opens Products before Customer Home
        new LocalProductRepository(storage);
    }

    @Override
    public void getAllProducts(DataCallback<List<Product>> callback) {
        List<Product> products = storage.loadProducts();
        Collections.sort(products, Comparator.comparingInt(Product::getSortOrder));
        callback.onSuccess(products);
    }

    @Override
    public void saveProduct(Product product, DataCallback<Product> callback) {
        if (product == null) {
            callback.onError("Invalid product data.");
            return;
        }
        List<Product> products = storage.loadProducts();
        if (product.getProductId() == null || product.getProductId().trim().isEmpty()) {
            product.setProductId("prod_" + UUID.randomUUID().toString().substring(0, 8));
            if (product.getSortOrder() <= 0) {
                product.setSortOrder(products.size() + 1);
            }
            products.add(product);
        } else {
            boolean updated = false;
            for (int i = 0; i < products.size(); i++) {
                if (product.getProductId().equals(products.get(i).getProductId())) {
                    products.set(i, product);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                products.add(product);
            }
        }
        storage.saveProducts(products);
        callback.onSuccess(product);
    }

    @Override
    public void updateProductAvailability(String productId, boolean available, DataCallback<Product> callback) {
        List<Product> products = storage.loadProducts();
        for (Product p : products) {
            if (p.getProductId() != null && p.getProductId().equals(productId)) {
                p.setAvailable(available);
                storage.saveProducts(products);
                callback.onSuccess(p);
                return;
            }
        }
        callback.onError("Product not found.");
    }

    @Override
    public void deleteProduct(String productId, DataCallback<Boolean> callback) {
        List<Product> products = storage.loadProducts();
        boolean removed = products.removeIf(p -> p.getProductId() != null && p.getProductId().equals(productId));
        if (!removed) {
            callback.onError("Product not found.");
            return;
        }
        storage.saveProducts(products);
        callback.onSuccess(true);
    }

    @Override
    public List<String> getCategories() {
        return Arrays.asList(
                Constants.CAT_DISPENSER,
                Constants.CAT_FAMILY,
                Constants.CAT_PACKS,
                Constants.CAT_EVENTS
        );
    }
}
