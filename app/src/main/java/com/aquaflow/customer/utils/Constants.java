package com.aquaflow.customer.utils;

public final class Constants {

    private Constants() {
    }

    // Pricing & Delivery Rules
    public static final String CURRENCY = "PKR";
    public static final double DELIVERY_FEE_PKR = 100.0;
    public static final double FREE_DELIVERY_THRESHOLD_PKR = 1500.0;
    public static final int MIN_ITEM_QTY = 1;
    public static final int MAX_ITEM_QTY = 50;

    // Payment
    public static final String PAYMENT_COD = "Cash on Delivery";
    public static final String PAYMENT_STATUS_UNPAID = "Unpaid";
    public static final String PAYMENT_STATUS_PAID = "Paid";

    // Categories
    public static final String CAT_ALL = "All";
    public static final String CAT_DISPENSER = "19L Dispenser";
    public static final String CAT_FAMILY = "Family Size";
    public static final String CAT_PACKS = "Water Packs";
    public static final String CAT_EVENTS = "Mini & Events";

    // Delivery Slots
    public static final String SLOT_ASAP = "ASAP (45–60 min)";
    public static final String SLOT_MORNING = "Morning (9 AM – 12 PM)";
    public static final String SLOT_AFTERNOON = "Afternoon (12 PM – 4 PM)";
    public static final String SLOT_EVENING = "Evening (4 PM – 8 PM)";

    // Intent Extras
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_SEARCH_QUERY = "extra_search_query";
    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_SHOW_CONFIRMATION_ORDER = "extra_confirmation_order";

    // Roles
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_RIDER = "rider";

    // Local SharedPreferences
    public static final String PREFS_NAME = "aquaflow_local_store";
    public static final String KEY_CUSTOMERS_JSON = "customers_json";
    public static final String KEY_ADMINS_JSON = "admins_json";
    public static final String KEY_RIDERS_JSON = "riders_json";
    public static final String KEY_PRODUCTS_JSON = "products_json";
    public static final String KEY_PASSWORD_HASHES_JSON = "password_hashes_json";
    public static final String KEY_SESSION_CUSTOMER_ID = "session_customer_id";
    public static final String KEY_SESSION_ADMIN_ID = "session_admin_id";
    public static final String KEY_CARTS_JSON = "carts_json";
    public static final String KEY_ORDERS_JSON = "orders_json";
    public static final String KEY_SEEDED_DEMO_DATA = "seeded_demo_data_v1";
    public static final String KEY_SEEDED_ADMIN_DATA = "seeded_admin_data_v1";

    // Demo Credentials (clearly presented as Demo Mode in UI)
    public static final String DEMO_CUSTOMER_ID = "cust_demo_001";
    public static final String DEMO_EMAIL = "demo@aquaflow.pk";
    public static final String DEMO_PASSWORD = "Aqua@123";
    public static final String DEMO_NAME = "Ahmed Khan";
    public static final String DEMO_PHONE = "0300-4567890";
    public static final String DEMO_ADDRESS = "House 14-B, Street 7, Gulberg III, Lahore";

    // Demo Admin Credentials (clearly presented as Demo Mode in UI)
    public static final String DEMO_ADMIN_ID = "admin_demo_001";
    public static final String DEMO_ADMIN_EMAIL = "admin@aquaflow.pk";
    public static final String DEMO_ADMIN_PASSWORD = "Admin@123";
    public static final String DEMO_ADMIN_NAME = "Saad Mahmood";
    public static final String DEMO_ADMIN_PHONE = "0300-1122334";

    // Admin Intent Extras
    public static final String EXTRA_ORDER_FILTER_STATUS = "extra_order_filter_status";
}
