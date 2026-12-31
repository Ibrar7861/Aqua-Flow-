package com.aquaflow.customer.repositories;

/**
 * Shared Firebase Realtime Database schema paths for AquaFlow.
 * Future Admin and Delivery Rider modules connect to these exact nodes:
 *
 * /customers/{customerId}  -> Customer profile & role
 * /products/{productId}    -> Water product catalog (managed by Admin)
 * /carts/{customerId}/{productId} -> Active shopping cart items
 * /orders/{orderId}        -> Orders (Customer places, Admin confirms/assigns, Rider delivers)
 * /riders/{riderId}        -> Reserved for future Delivery Rider Module
 * /admins/{adminId}        -> Reserved for future Admin Module
 */
public final class FirebaseSchemaConstants {

    public static final String NODE_CUSTOMERS = "customers";
    public static final String NODE_PRODUCTS = "products";
    public static final String NODE_CARTS = "carts";
    public static final String NODE_ORDERS = "orders";
    public static final String NODE_RIDERS = "riders";
    public static final String NODE_ADMINS = "admins";

    private FirebaseSchemaConstants() {
    }
}
