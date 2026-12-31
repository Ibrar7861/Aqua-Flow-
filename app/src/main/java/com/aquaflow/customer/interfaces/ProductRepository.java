package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.Product;
import java.util.List;

public interface ProductRepository {
    void getAllProducts(DataCallback<List<Product>> callback);
    void getPopularProducts(DataCallback<List<Product>> callback);
    void getProductById(String productId, DataCallback<Product> callback);
    List<String> getCategories();
}
