package com.aquaflow.admin.interfaces;

import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.interfaces.DataCallback;

import java.util.List;

public interface AdminRiderRepository {
    void getAllRiders(DataCallback<List<Rider>> callback);
    void getAvailableRiders(DataCallback<List<Rider>> callback);
    void saveRider(Rider rider, DataCallback<Rider> callback);
    void updateAvailability(String riderId, String newStatus, DataCallback<Rider> callback);
}
