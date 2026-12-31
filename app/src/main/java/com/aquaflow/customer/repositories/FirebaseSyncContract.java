package com.aquaflow.customer.repositories;

/**
 * Integration contract mapping each AquaFlow Customer repository interface
 * to its Firebase Authentication / Firebase Realtime Database path.
 *
 * Activation steps are documented in docs/FIREBASE_SETUP.md.
 *
 * AuthRepository:
 *   - login()              -> FirebaseAuth.signInWithEmailAndPassword(email, password)
 *   - register()           -> FirebaseAuth.createUserWithEmailAndPassword + write /customers/{uid}
 *   - sendPasswordReset()  -> FirebaseAuth.sendPasswordResetEmail(email)
 *   - logout()             -> FirebaseAuth.signOut()
 *
 * CustomerRepository:
 *   - getCustomer()        -> /customers/{customerId}
 *   - updateCustomer()     -> /customers/{customerId}
 *
 * ProductRepository:
 *   - getAllProducts()     -> /products (filtered where available == true, ordered by sortOrder)
 *   - getPopularProducts() -> /products (ordered by popular == true)
 *
 * CartRepository:
 *   - getCartItems()       -> /carts/{customerId}
 *   - add/update/remove()  -> /carts/{customerId}/{productId}
 *
 * OrderRepository:
 *   - placeOrder()         -> /orders/{orderId} (initial orderStatus = "Pending")
 *   - getOrdersForCustomer -> /orders filtered by orderByChild("customerId").equalTo(customerId)
 *   - cancelOrder()        -> transaction verifying orderStatus == "Pending", updates to "Cancelled"
 *
 * Future Admin Module writes:
 *   - /products/{productId}
 *   - /orders/{orderId}/orderStatus ("Confirmed", "Assigned to Rider")
 *   - /orders/{orderId}/assignedRiderId, assignedRiderName, assignedRiderPhone, assignedByAdminId
 *
 * Future Delivery Rider Module writes:
 *   - /orders/{orderId}/orderStatus ("On the Way", "Delivered")
 *   - /orders/{orderId}/paymentStatus ("Paid" on COD collection)
 *   - /orders/{orderId}/deliveredAt
 */
public final class FirebaseSyncContract {
    private FirebaseSyncContract() {
    }
}
