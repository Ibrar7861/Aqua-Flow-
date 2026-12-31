# AquaFlow – Water Supply & Delivery Application (Customer Module)

A commercial-grade Android **Customer Module** built strictly with **Java** and **XML (Material Design 3)**, ready for university final-year project demonstration and future expansion to **Admin** and **Delivery Rider** modules.

## Tech Stack
- **Language:** Java (strictly Java, no Kotlin)
- **UI:** XML layouts + Material Design 3 + custom Vector Drawables
- **Min SDK:** Android 7.0 (API 24) | **Compile/Target SDK:** 37
- **Architecture:** Clean layered package structure (`activities`, `adapters`, `models`, `repositories`, `utils`, `interfaces`)
- **Backend:** Firebase-ready repository abstraction with persistent **Local Demo Mode** (`SharedPreferences` + `org.json`)

## Demo Customer Account
When running without `google-services.json`, the app automatically activates **Demo Mode**:
- **Email:** `demo@aquaflow.pk`
- **Password:** `Aqua@123`
- Or tap **"Use Demo Customer Account"** on the Login screen to autofill.
- You can also register a brand-new customer account; all profiles, carts, and orders persist across app restarts.

## Screens Included
1. **Splash Screen** (`SplashActivity`)
2. **Login** (`LoginActivity`)
3. **Register** (`RegisterActivity`)
4. **Forgot Password** (`ForgotPasswordActivity`)
5. **Customer Home Dashboard** (`HomeActivity`)
6. **Water Products Catalog** (`ProductsActivity`)
7. **Product Details** (`ProductDetailsActivity`)
8. **Shopping Cart** (`CartActivity`)
9. **Checkout (Cash on Delivery)** (`CheckoutActivity`)
10. **Order Confirmation** (`OrderConfirmationActivity`)
11. **My Orders (Active & Previous Tabs)** (`MyOrdersActivity`)
12. **Order Details (Progress Tracker + Cancel Pending)** (`OrderDetailsActivity`)
13. **Customer Profile (Stats + Edit Profile + Logout)** (`ProfileActivity`)

## Firebase Setup
See [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md) for full instructions on adding `google-services.json`, enabling Firebase Auth & Realtime Database, security rules, and shared schema for future Admin and Rider modules.
