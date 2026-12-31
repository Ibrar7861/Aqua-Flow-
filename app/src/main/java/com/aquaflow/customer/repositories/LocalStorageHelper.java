package com.aquaflow.customer.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import com.aquaflow.admin.models.Admin;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Persistent local JSON storage helper backed by SharedPreferences and Android's built-in org.json.
 * Ensures customers, carts, and orders survive application restarts in Demo Mode.
 */
public class LocalStorageHelper {

    private final SharedPreferences prefs;

    public LocalStorageHelper(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public SharedPreferences getPrefs() {
        return prefs;
    }

    // ---------- Session ----------

    public String getSessionCustomerId() {
        return prefs.getString(Constants.KEY_SESSION_CUSTOMER_ID, null);
    }

    public void setSessionCustomerId(String customerId) {
        if (customerId == null) {
            prefs.edit().remove(Constants.KEY_SESSION_CUSTOMER_ID).apply();
        } else {
            prefs.edit().putString(Constants.KEY_SESSION_CUSTOMER_ID, customerId).apply();
        }
    }

    public boolean isDemoSeeded() {
        return prefs.getBoolean(Constants.KEY_SEEDED_DEMO_DATA, false);
    }

    public void setDemoSeeded(boolean seeded) {
        prefs.edit().putBoolean(Constants.KEY_SEEDED_DEMO_DATA, seeded).apply();
    }

    // ---------- Customers ----------

    public Map<String, Customer> loadCustomers() {
        Map<String, Customer> map = new HashMap<>();
        String raw = prefs.getString(Constants.KEY_CUSTOMERS_JSON, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject obj = root.getJSONObject(key);
                Customer c = new Customer();
                c.setCustomerId(obj.optString("customerId", key));
                c.setFullName(obj.optString("fullName", ""));
                c.setEmail(obj.optString("email", ""));
                c.setPhone(obj.optString("phone", ""));
                c.setAddress(obj.optString("address", ""));
                c.setRole(obj.optString("role", "customer"));
                c.setCreatedAt(obj.optLong("createdAt", 0L));
                c.setUpdatedAt(obj.optLong("updatedAt", 0L));
                c.setActive(obj.optBoolean("active", true));
                map.put(key, c);
            }
        } catch (JSONException ignored) {
        }
        return map;
    }

    public void saveCustomers(Map<String, Customer> customers) {
        JSONObject root = new JSONObject();
        try {
            for (Map.Entry<String, Customer> entry : customers.entrySet()) {
                Customer c = entry.getValue();
                JSONObject obj = new JSONObject();
                obj.put("customerId", c.getCustomerId());
                obj.put("fullName", c.getFullName());
                obj.put("email", c.getEmail());
                obj.put("phone", c.getPhone());
                obj.put("address", c.getAddress());
                obj.put("role", c.getRole());
                obj.put("createdAt", c.getCreatedAt());
                obj.put("updatedAt", c.getUpdatedAt());
                obj.put("active", c.isActive());
                root.put(entry.getKey(), obj);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_CUSTOMERS_JSON, root.toString()).apply();
    }

    // ---------- Password Hashes (Local Demo Auth Only) ----------

    public Map<String, String> loadPasswordHashes() {
        Map<String, String> map = new HashMap<>();
        String raw = prefs.getString(Constants.KEY_PASSWORD_HASHES_JSON, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                map.put(key, root.optString(key, ""));
            }
        } catch (JSONException ignored) {
        }
        return map;
    }

    public void savePasswordHashes(Map<String, String> hashes) {
        JSONObject root = new JSONObject();
        try {
            for (Map.Entry<String, String> entry : hashes.entrySet()) {
                root.put(entry.getKey(), entry.getValue());
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_PASSWORD_HASHES_JSON, root.toString()).apply();
    }

    // ---------- Carts (per customerId) ----------

    public List<CartItem> loadCart(String customerId) {
        List<CartItem> list = new ArrayList<>();
        if (customerId == null) return list;
        String raw = prefs.getString(Constants.KEY_CARTS_JSON, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            JSONArray arr = root.optJSONArray(customerId);
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    CartItem item = new CartItem();
                    item.setProductId(obj.optString("productId", ""));
                    item.setProductName(obj.optString("productName", ""));
                    item.setVolumeLabel(obj.optString("volumeLabel", ""));
                    item.setUnitPricePkr(obj.optDouble("unitPricePkr", 0));
                    item.setQuantity(obj.optInt("quantity", 1));
                    item.setImageResName(obj.optString("imageResName", "img_bottle_19l"));
                    item.setImageUrl(obj.optString("imageUrl", ""));
                    list.add(item);
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveCart(String customerId, List<CartItem> items) {
        if (customerId == null) return;
        String raw = prefs.getString(Constants.KEY_CARTS_JSON, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            JSONArray arr = new JSONArray();
            for (CartItem item : items) {
                JSONObject obj = new JSONObject();
                obj.put("productId", item.getProductId());
                obj.put("productName", item.getProductName());
                obj.put("volumeLabel", item.getVolumeLabel());
                obj.put("unitPricePkr", item.getUnitPricePkr());
                obj.put("quantity", item.getQuantity());
                obj.put("imageResName", item.getImageResName());
                obj.put("imageUrl", item.getImageUrl());
                arr.put(obj);
            }
            root.put(customerId, arr);
            prefs.edit().putString(Constants.KEY_CARTS_JSON, root.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    // ---------- Orders ----------

    public List<Order> loadAllOrders() {
        List<Order> list = new ArrayList<>();
        String raw = prefs.getString(Constants.KEY_ORDERS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Order o = new Order();
                o.setOrderId(obj.optString("orderId", ""));
                o.setCustomerId(obj.optString("customerId", ""));
                o.setCustomerName(obj.optString("customerName", ""));
                o.setCustomerPhone(obj.optString("customerPhone", ""));
                o.setDeliveryAddress(obj.optString("deliveryAddress", ""));
                o.setDeliverySlot(obj.optString("deliverySlot", Constants.SLOT_ASAP));
                o.setDeliveryNotes(obj.optString("deliveryNotes", ""));
                o.setPaymentMethod(obj.optString("paymentMethod", Constants.PAYMENT_COD));
                o.setPaymentStatus(obj.optString("paymentStatus", Constants.PAYMENT_STATUS_UNPAID));
                o.setSubtotalPkr(obj.optDouble("subtotalPkr", 0));
                o.setDeliveryFeePkr(obj.optDouble("deliveryFeePkr", 0));
                o.setTotalAmountPkr(obj.optDouble("totalAmountPkr", 0));
                o.setOrderStatus(obj.optString("orderStatus", "Pending"));
                o.setCreatedAt(obj.optLong("createdAt", 0L));
                o.setUpdatedAt(obj.optLong("updatedAt", 0L));
                o.setAssignedRiderId(obj.optString("assignedRiderId", ""));
                o.setAssignedRiderName(obj.optString("assignedRiderName", ""));
                o.setAssignedRiderPhone(obj.optString("assignedRiderPhone", ""));
                o.setAssignedByAdminId(obj.optString("assignedByAdminId", ""));
                o.setAssignedAt(obj.optLong("assignedAt", 0L));
                o.setDeliveredAt(obj.optLong("deliveredAt", 0L));
                o.setCancelledAt(obj.optLong("cancelledAt", 0L));
                o.setCancellationReason(obj.optString("cancellationReason", ""));

                List<OrderItem> items = new ArrayList<>();
                JSONArray itemsArr = obj.optJSONArray("items");
                if (itemsArr != null) {
                    for (int j = 0; j < itemsArr.length(); j++) {
                        JSONObject itemObj = itemsArr.getJSONObject(j);
                        OrderItem item = new OrderItem();
                        item.setProductId(itemObj.optString("productId", ""));
                        item.setProductName(itemObj.optString("productName", ""));
                        item.setVolumeLabel(itemObj.optString("volumeLabel", ""));
                        item.setUnitPricePkr(itemObj.optDouble("unitPricePkr", 0));
                        item.setQuantity(itemObj.optInt("quantity", 1));
                        item.setLineTotalPkr(itemObj.optDouble("lineTotalPkr", 0));
                        item.setImageResName(itemObj.optString("imageResName", "img_bottle_19l"));
                        items.add(item);
                    }
                }
                o.setItems(items);
                list.add(o);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveAllOrders(List<Order> orders) {
        JSONArray arr = new JSONArray();
        try {
            for (Order o : orders) {
                JSONObject obj = new JSONObject();
                obj.put("orderId", o.getOrderId());
                obj.put("customerId", o.getCustomerId());
                obj.put("customerName", o.getCustomerName());
                obj.put("customerPhone", o.getCustomerPhone());
                obj.put("deliveryAddress", o.getDeliveryAddress());
                obj.put("deliverySlot", o.getDeliverySlot());
                obj.put("deliveryNotes", o.getDeliveryNotes());
                obj.put("paymentMethod", o.getPaymentMethod());
                obj.put("paymentStatus", o.getPaymentStatus());
                obj.put("subtotalPkr", o.getSubtotalPkr());
                obj.put("deliveryFeePkr", o.getDeliveryFeePkr());
                obj.put("totalAmountPkr", o.getTotalAmountPkr());
                obj.put("orderStatus", o.getOrderStatus());
                obj.put("createdAt", o.getCreatedAt());
                obj.put("updatedAt", o.getUpdatedAt());
                obj.put("assignedRiderId", o.getAssignedRiderId());
                obj.put("assignedRiderName", o.getAssignedRiderName());
                obj.put("assignedRiderPhone", o.getAssignedRiderPhone());
                obj.put("assignedByAdminId", o.getAssignedByAdminId());
                obj.put("assignedAt", o.getAssignedAt());
                obj.put("deliveredAt", o.getDeliveredAt());
                obj.put("cancelledAt", o.getCancelledAt());
                obj.put("cancellationReason", o.getCancellationReason());

                JSONArray itemsArr = new JSONArray();
                if (o.getItems() != null) {
                    for (OrderItem item : o.getItems()) {
                        JSONObject itemObj = new JSONObject();
                        itemObj.put("productId", item.getProductId());
                        itemObj.put("productName", item.getProductName());
                        itemObj.put("volumeLabel", item.getVolumeLabel());
                        itemObj.put("unitPricePkr", item.getUnitPricePkr());
                        itemObj.put("quantity", item.getQuantity());
                        itemObj.put("lineTotalPkr", item.getLineTotalPkr());
                        itemObj.put("imageResName", item.getImageResName());
                        itemsArr.put(itemObj);
                    }
                }
                obj.put("items", itemsArr);
                arr.put(obj);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_ORDERS_JSON, arr.toString()).apply();
    }

    // ---------- Admin Session & Seeding ----------

    public String getSessionAdminId() {
        return prefs.getString(Constants.KEY_SESSION_ADMIN_ID, null);
    }

    public void setSessionAdminId(String adminId) {
        if (adminId == null) {
            prefs.edit().remove(Constants.KEY_SESSION_ADMIN_ID).apply();
        } else {
            prefs.edit().putString(Constants.KEY_SESSION_ADMIN_ID, adminId).apply();
        }
    }

    public boolean isAdminSeeded() {
        return prefs.getBoolean(Constants.KEY_SEEDED_ADMIN_DATA, false);
    }

    public void setAdminSeeded(boolean seeded) {
        prefs.edit().putBoolean(Constants.KEY_SEEDED_ADMIN_DATA, seeded).apply();
    }

    // ---------- Admins (/admins/{adminId}) ----------

    public Map<String, Admin> loadAdmins() {
        Map<String, Admin> map = new HashMap<>();
        String raw = prefs.getString(Constants.KEY_ADMINS_JSON, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject obj = root.getJSONObject(key);
                Admin a = new Admin();
                a.setAdminId(obj.optString("adminId", key));
                a.setFullName(obj.optString("fullName", ""));
                a.setEmail(obj.optString("email", ""));
                a.setPhone(obj.optString("phone", ""));
                a.setRole(obj.optString("role", Constants.ROLE_ADMIN));
                a.setTitle(obj.optString("title", "Operations Administrator"));
                a.setCreatedAt(obj.optLong("createdAt", 0L));
                a.setUpdatedAt(obj.optLong("updatedAt", 0L));
                a.setActive(obj.optBoolean("active", true));
                map.put(key, a);
            }
        } catch (JSONException ignored) {
        }
        return map;
    }

    public void saveAdmins(Map<String, Admin> admins) {
        JSONObject root = new JSONObject();
        try {
            for (Map.Entry<String, Admin> entry : admins.entrySet()) {
                Admin a = entry.getValue();
                JSONObject obj = new JSONObject();
                obj.put("adminId", a.getAdminId());
                obj.put("fullName", a.getFullName());
                obj.put("email", a.getEmail());
                obj.put("phone", a.getPhone());
                obj.put("role", a.getRole());
                obj.put("title", a.getTitle());
                obj.put("createdAt", a.getCreatedAt());
                obj.put("updatedAt", a.getUpdatedAt());
                obj.put("active", a.isActive());
                root.put(entry.getKey(), obj);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_ADMINS_JSON, root.toString()).apply();
    }

    // ---------- Products (/products/{productId}) ----------

    public List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();
        String raw = prefs.getString(Constants.KEY_PRODUCTS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Product p = new Product();
                p.setProductId(obj.optString("productId", ""));
                p.setName(obj.optString("name", ""));
                p.setCategory(obj.optString("category", Constants.CAT_DISPENSER));
                p.setVolumeLabel(obj.optString("volumeLabel", ""));
                p.setPricePkr(obj.optDouble("pricePkr", 0));
                p.setShortDescription(obj.optString("shortDescription", ""));
                p.setDescription(obj.optString("description", ""));
                p.setImageResName(obj.optString("imageResName", "img_bottle_19l"));
                p.setImageUrl(obj.optString("imageUrl", ""));
                p.setStockQty(obj.optInt("stockQty", 0));
                p.setAvailable(obj.optBoolean("available", true));
                p.setPopular(obj.optBoolean("popular", false));
                p.setPhLevel(obj.optString("phLevel", "7.2 – 7.6"));
                p.setTdsLevel(obj.optString("tdsLevel", "110 – 130 mg/L"));
                p.setSealType(obj.optString("sealType", "Tamper-Evident Seal"));
                p.setSortOrder(obj.optInt("sortOrder", i + 1));
                list.add(p);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveProducts(List<Product> products) {
        JSONArray arr = new JSONArray();
        try {
            for (Product p : products) {
                JSONObject obj = new JSONObject();
                obj.put("productId", p.getProductId());
                obj.put("name", p.getName());
                obj.put("category", p.getCategory());
                obj.put("volumeLabel", p.getVolumeLabel());
                obj.put("pricePkr", p.getPricePkr());
                obj.put("shortDescription", p.getShortDescription());
                obj.put("description", p.getDescription());
                obj.put("imageResName", p.getImageResName());
                obj.put("imageUrl", p.getImageUrl());
                obj.put("stockQty", p.getStockQty());
                obj.put("available", p.isAvailable());
                obj.put("popular", p.isPopular());
                obj.put("phLevel", p.getPhLevel());
                obj.put("tdsLevel", p.getTdsLevel());
                obj.put("sealType", p.getSealType());
                obj.put("sortOrder", p.getSortOrder());
                arr.put(obj);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_PRODUCTS_JSON, arr.toString()).apply();
    }

    // ---------- Riders (/riders/{riderId}) ----------

    public List<Rider> loadRiders() {
        List<Rider> list = new ArrayList<>();
        String raw = prefs.getString(Constants.KEY_RIDERS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Rider r = new Rider();
                r.setRiderId(obj.optString("riderId", ""));
                r.setFullName(obj.optString("fullName", ""));
                r.setPhone(obj.optString("phone", ""));
                r.setEmail(obj.optString("email", ""));
                r.setVehicleType(obj.optString("vehicleType", "Delivery Van"));
                r.setVehicleNumber(obj.optString("vehicleNumber", ""));
                r.setZone(obj.optString("zone", ""));
                r.setAvailabilityStatus(obj.optString("availabilityStatus", Rider.STATUS_AVAILABLE));
                r.setRole(obj.optString("role", Constants.ROLE_RIDER));
                r.setActive(obj.optBoolean("active", true));
                r.setCompletedDeliveries(obj.optInt("completedDeliveries", 0));
                r.setCreatedAt(obj.optLong("createdAt", 0L));
                r.setUpdatedAt(obj.optLong("updatedAt", 0L));
                list.add(r);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveRiders(List<Rider> riders) {
        JSONArray arr = new JSONArray();
        try {
            for (Rider r : riders) {
                JSONObject obj = new JSONObject();
                obj.put("riderId", r.getRiderId());
                obj.put("fullName", r.getFullName());
                obj.put("phone", r.getPhone());
                obj.put("email", r.getEmail());
                obj.put("vehicleType", r.getVehicleType());
                obj.put("vehicleNumber", r.getVehicleNumber());
                obj.put("zone", r.getZone());
                obj.put("availabilityStatus", r.getAvailabilityStatus());
                obj.put("role", r.getRole());
                obj.put("active", r.isActive());
                obj.put("completedDeliveries", r.getCompletedDeliveries());
                obj.put("createdAt", r.getCreatedAt());
                obj.put("updatedAt", r.getUpdatedAt());
                arr.put(obj);
            }
        } catch (JSONException ignored) {
        }
        prefs.edit().putString(Constants.KEY_RIDERS_JSON, arr.toString()).apply();
    }
}
