package com.aquaflow.customer.repositories;

import android.content.Context;

/**
 * Safely checks whether Firebase configuration (google-services.json) and Firebase SDK
 * are present and initialized without causing compilation or startup failures in Demo Mode.
 */
public final class FirebaseHelper {

    private FirebaseHelper() {
    }

    public static boolean isFirebaseConfigured(Context context) {
        if (context == null) return false;
        try {
            // Check whether google-services plugin generated the Firebase resource string
            int apiKeyRes = context.getResources().getIdentifier(
                    "google_api_key", "string", context.getPackageName());
            int dbUrlRes = context.getResources().getIdentifier(
                    "firebase_database_url", "string", context.getPackageName());
            if (apiKeyRes == 0 || dbUrlRes == 0) {
                return false;
            }
            // Verify FirebaseApp class is on the classpath
            Class<?> firebaseAppClass = Class.forName("com.google.firebase.FirebaseApp");
            Object instance = firebaseAppClass.getMethod("getInstance").invoke(null);
            return instance != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
