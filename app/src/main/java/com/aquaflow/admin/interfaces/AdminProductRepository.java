package com.aquaflow.admin.interfaces;

import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Product;

import java.util.List;

public interface AdminProductRepository {
    void getAllProducts(DataCallback<List<Product>> callback);
    void saveProduct(Product product, DataCallback<Product> callback);
    void updateProductAvailability(String productId, boolean available, DataCallback<Product> callback);
    void deleteProduct(String productId, DataCallback<Boolean> callback);
    List<String> getCategories();
}
