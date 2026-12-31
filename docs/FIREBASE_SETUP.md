# AquaFlow – Firebase Configuration Guide

The **AquaFlow Customer Module** is currently configured to run immediately out-of-the-box in **Demo Mode** using persistent local JSON storage (`SharedPreferences` + `org.json`). All accounts, cart items, profile updates, and orders survive application restarts.

Follow the steps below to switch AquaFlow to **Firebase Authentication** and **Firebase Realtime Database** (recommended when integrating future Admin and Delivery Rider modules).

---

## 1. Create a Firebase Project
1. Open the [Firebase Console](https://console.firebase.google.com/) and create a project named **AquaFlow**.
2. Add an **Android app** with package name:
   ```
   com.aquaflow.customer
   ```
3. Download **`google-services.json`** and place it inside:
   ```
   AquaFlow/app/google-services.json
   ```

---

## 2. Enable Firebase Services
In the Firebase Console:
1. **Authentication → Sign-in method** → Enable **Email/Password**.
2. **Realtime Database → Create Database** → Start in locked mode, then paste the rules below.

---

## 3. Enable Dependencies in Gradle
Uncomment the Firebase lines in two files:

### `build.gradle` (project root)
```groovy
id 'com.google.gms.google-services' version '4.4.2' apply false
```

### `app/build.gradle`
```groovy
id 'com.google.gms.google-services'
```
and inside `dependencies { ... }`:
```groovy
implementation platform('com.google.firebase:firebase-bom:33.7.0')
implementation 'com.google.firebase:firebase-auth'
implementation 'com.google.firebase:firebase-database'
```

Sync Gradle in Android Studio.

---

## 4. Realtime Database Schema (Shared with Admin & Rider Modules)

```json
{
  "customers": {
    "{customerId}": {
      "customerId": "cust_abc",
      "fullName": "Ahmed Khan",
      "email": "ahmed@example.com",
      "phone": "0300-4567890",
      "address": "House 14-B, Gulberg III, Lahore",
      "role": "customer",
      "createdAt": 1735542000000,
      "updatedAt": 1735542000000,
      "active": true
    }
  },
  "products": {
    "prod_19l": {
      "productId": "prod_19l",
      "name": "19L Water Bottle",
      "category": "19L Dispenser",
      "volumeLabel": "19 Litres • Dispenser Jar",
      "pricePkr": 320,
      "shortDescription": "Tamper-sealed pure mineral refill jar for dispensers.",
      "description": "7-stage RO & UV purified mineral water.",
      "imageResName": "img_bottle_19l",
      "stockQty": 120,
      "available": true,
      "popular": true,
      "phLevel": "7.2 – 7.6",
      "tdsLevel": "110 – 130 mg/L",
      "sealType": "Tamper-Evident Heat Seal",
      "sortOrder": 1
    }
  },
  "carts": {
    "{customerId}": {
      "prod_19l": {
        "productId": "prod_19l",
        "productName": "19L Water Bottle",
        "unitPricePkr": 320,
        "quantity": 2
      }
    }
  },
  "orders": {
    "AQF-20261230-1042": {
      "orderId": "AQF-20261230-1042",
      "customerId": "cust_abc",
      "customerName": "Ahmed Khan",
      "customerPhone": "0300-4567890",
      "deliveryAddress": "House 14-B, Gulberg III, Lahore",
      "deliverySlot": "ASAP (45–60 min)",
      "paymentMethod": "Cash on Delivery",
      "paymentStatus": "Unpaid",
      "subtotalPkr": 1500,
      "deliveryFeePkr": 0,
      "totalAmountPkr": 1500,
      "orderStatus": "Pending",
      "assignedRiderId": "",
      "assignedRiderName": "",
      "assignedRiderPhone": "",
      "assignedByAdminId": "",
      "createdAt": 1735542000000,
      "updatedAt": 1735542000000,
      "items": []
    }
  }
}
```

---

## 5. Recommended Realtime Database Security Rules

```json
{
  "rules": {
    "products": {
      ".read": "auth != null",
      ".write": "auth != null && root.child('admins').child(auth.uid).exists()"
    },
    "customers": {
      "$uid": {
        ".read": "auth != null && (auth.uid == $uid || root.child('admins').child(auth.uid).exists())",
        ".write": "auth != null && auth.uid == $uid"
      }
    },
    "carts": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    },
    "orders": {
      ".indexOn": ["customerId", "assignedRiderId", "orderStatus"],
      "$orderId": {
        ".read": "auth != null && (data.child('customerId').val() == auth.uid || data.child('assignedRiderId').val() == auth.uid || root.child('admins').child(auth.uid).exists())",
        ".write": "auth != null && ((!data.exists() && newData.child('customerId').val() == auth.uid) || (data.child('customerId').val() == auth.uid && data.child('orderStatus').val() == 'Pending' && newData.child('orderStatus').val() == 'Cancelled') || root.child('admins').child(auth.uid).exists() || data.child('assignedRiderId').val() == auth.uid)"
      }
    }
  }
}
```

---

## 6. Swap Repositories in `RepositoryProvider.java` & `AdminRepositoryProvider.java`
Implement `FirebaseAuthRepository`, `FirebaseCustomerRepository`, `FirebaseProductRepository`, `FirebaseCartRepository`, and `FirebaseOrderRepository` against the existing interfaces in `com.aquaflow.customer.interfaces`, and the corresponding `FirebaseAdmin*Repository` implementations against `com.aquaflow.admin.interfaces` (exact mappings are documented in `FirebaseSyncContract.java` and `FirebaseSchemaConstants.java`).
In `RepositoryProvider.java` and `AdminRepositoryProvider.java`, instantiate the Firebase implementations when `firebaseReady` is `true` — **no Activity or XML layout needs to be rewritten**.

---

## 7. Admin Module Firebase Nodes & Security Rules (`database.rules.json`)
The full Firebase Realtime Database Security Rules for both **Customer** and **Admin** modules are provided in [`database.rules.json`](../database.rules.json).

### Provisioning an Admin User in Firebase
1. Create the administrator user in **Firebase Authentication → Users** (e.g., `admin@aquaflow.pk`) and copy their `uid`.
2. Add the matching record under `/admins/{uid}` in Realtime Database:
```json
{
  "admins": {
    "{adminUid}": {
      "adminId": "{adminUid}",
      "fullName": "Saad Mahmood",
      "email": "admin@aquaflow.pk",
      "phone": "0300-1122334",
      "role": "admin",
      "title": "Operations Administrator",
      "active": true
    }
  },
  "riders": {
    "rider_demo_03": {
      "riderId": "rider_demo_03",
      "fullName": "Usman Raza",
      "phone": "0333-2244668",
      "vehicleType": "Loader Rickshaw",
      "vehicleNumber": "LHR-8912",
      "zone": "DHA & Cavalry Ground",
      "availabilityStatus": "Available",
      "role": "rider",
      "active": true,
      "completedDeliveries": 62
    }
  }
}
```
Notice `/admins/$uid` has `".write": false` in `database.rules.json`, preventing clients from self-assigning admin privileges.
