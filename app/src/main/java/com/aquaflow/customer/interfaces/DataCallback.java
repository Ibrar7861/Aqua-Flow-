package com.aquaflow.customer.interfaces;

/**
 * Generic asynchronous callback interface shared across Local and Firebase repositories.
 */
public interface DataCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}
