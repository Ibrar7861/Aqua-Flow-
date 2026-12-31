package com.aquaflow.admin.repositories;

import com.aquaflow.admin.interfaces.AdminRiderRepository;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.repositories.LocalStorageHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Persistent Admin repository for viewing registered delivery riders and managing availability.
 */
public class LocalAdminRiderRepository implements AdminRiderRepository {

    private final LocalStorageHelper storage;

    public LocalAdminRiderRepository(LocalStorageHelper storage) {
        this.storage = storage;
        ensureDemoRidersSeeded();
    }

    private void ensureDemoRidersSeeded() {
        List<Rider> existing = storage.loadRiders();
        if (!existing.isEmpty()) return;

        long now = System.currentTimeMillis();
        List<Rider> seeded = new ArrayList<>();
        seeded.add(new Rider(
                "rider_demo_07",
                "Bilal Ahmed",
                "0321-7788990",
                "bilal.rider@aquaflow.pk",
                "Delivery Van",
                "LEB-4410",
                "Gulberg & Liberty",
                Rider.STATUS_ON_DELIVERY,
                48,
                now - (60L * 24 * 60 * 60 * 1000)
        ));
        seeded.add(new Rider(
                "rider_demo_03",
                "Usman Raza",
                "0333-2244668",
                "usman.rider@aquaflow.pk",
                "Loader Rickshaw",
                "LHR-8912",
                "DHA & Cavalry Ground",
                Rider.STATUS_AVAILABLE,
                62,
                now - (45L * 24 * 60 * 60 * 1000)
        ));
        seeded.add(new Rider(
                "rider_demo_09",
                "Hamza Tariq",
                "0301-4455778",
                "hamza.rider@aquaflow.pk",
                "Delivery Van",
                "LEA-3105",
                "Model Town & Johar Town",
                Rider.STATUS_AVAILABLE,
                39,
                now - (30L * 24 * 60 * 60 * 1000)
        ));
        seeded.add(new Rider(
                "rider_demo_12",
                "Faisal Mahmood",
                "0345-6677881",
                "faisal.rider@aquaflow.pk",
                "Motorbike Cargo",
                "LHR-2274",
                "Bahria Town & Wapda Town",
                Rider.STATUS_OFF_DUTY,
                27,
                now - (20L * 24 * 60 * 60 * 1000)
        ));
        storage.saveRiders(seeded);
    }

    @Override
    public void getAllRiders(DataCallback<List<Rider>> callback) {
        callback.onSuccess(storage.loadRiders());
    }

    @Override
    public void getAvailableRiders(DataCallback<List<Rider>> callback) {
        List<Rider> available = new ArrayList<>();
        for (Rider r : storage.loadRiders()) {
            if (r.isAvailableForAssignment()) {
                available.add(r);
            }
        }
        callback.onSuccess(available);
    }

    @Override
    public void saveRider(Rider rider, DataCallback<Rider> callback) {
        if (rider == null) {
            callback.onError("Invalid rider record.");
            return;
        }
        List<Rider> riders = storage.loadRiders();
        long now = System.currentTimeMillis();
        if (rider.getRiderId() == null || rider.getRiderId().trim().isEmpty()) {
            rider.setRiderId("rider_" + UUID.randomUUID().toString().substring(0, 8));
            rider.setCreatedAt(now);
            rider.setUpdatedAt(now);
            riders.add(0, rider);
        } else {
            boolean updated = false;
            for (int i = 0; i < riders.size(); i++) {
                if (rider.getRiderId().equals(riders.get(i).getRiderId())) {
                    rider.setUpdatedAt(now);
                    riders.set(i, rider);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                rider.setUpdatedAt(now);
                riders.add(0, rider);
            }
        }
        storage.saveRiders(riders);
        callback.onSuccess(rider);
    }

    @Override
    public void updateAvailability(String riderId, String newStatus, DataCallback<Rider> callback) {
        List<Rider> riders = storage.loadRiders();
        for (Rider r : riders) {
            if (r.getRiderId() != null && r.getRiderId().equals(riderId)) {
                r.setAvailabilityStatus(newStatus);
                r.setActive(!Rider.STATUS_OFF_DUTY.equals(newStatus));
                r.setUpdatedAt(System.currentTimeMillis());
                storage.saveRiders(riders);
                callback.onSuccess(r);
                return;
            }
        }
        callback.onError("Rider not found.");
    }
}
