// FirebaseSyncWorker.java
package com.shivalik.toolkit;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.database.*;
import java.util.Map;

public class FirebaseSyncWorker extends Worker {

    private static final String TAG = "FirebaseSyncWorker";
    private DatabaseReference databaseReference;
    private RestrictionManager restrictionManager;
    private String userId;

    public FirebaseSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);

        // Initialize Firebase
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference();

        // Get restriction manager and userId from application
        MainApplication app = (MainApplication) context.getApplicationContext();
        restrictionManager = app.getRestrictionManager();
        userId = app.getUserId();

        Log.d(TAG, "FirebaseSyncWorker initialized with userId: " + userId);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            if (userId == null || userId.isEmpty()) {
                Log.e(TAG, "User ID is null or empty, retrying...");
                return Result.retry();
            }

            Log.d(TAG, "Fetching restrictions from Firebase for user: " + userId);

            // Use synchronous get() call for Worker
            databaseReference.child("users").child(userId).child("features")
                    .get().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            DataSnapshot dataSnapshot = task.getResult();
                            processFirebaseData(dataSnapshot);
                        } else {
                            Log.e(TAG, "Firebase query failed: " + task.getException().getMessage());
                        }
                    });

            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Error in FirebaseSyncWorker: " + e.getMessage(), e);
            return Result.retry();
        }
    }

    private void processFirebaseData(DataSnapshot dataSnapshot) {
        try {
            if (dataSnapshot != null && dataSnapshot.exists()) {
                Map<String, Object> features = (Map<String, Object>) dataSnapshot.getValue();
                if (features != null) {
                    Log.d(TAG, "Retrieved features: " + features.toString());
                    restrictionManager.applyRestrictions(features);

                    // Send acknowledgement back to Firebase
                    sendAcknowledgement();
                } else {
                    Log.d(TAG, "No features data found in snapshot");
                }
            } else {
                Log.d(TAG, "No data found at specified path for userId: " + userId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing Firebase data: " + e.getMessage(), e);
        }
    }

    private void sendAcknowledgement() {
        try {
            // Send acknowledgement back to Firebase
            String timestamp = String.valueOf(System.currentTimeMillis());
            databaseReference.child("users").child(userId).child("lastSync")
                    .setValue(timestamp)
                    .addOnSuccessListener(aVoid ->
                            Log.d(TAG, "Acknowledgement sent successfully"))
                    .addOnFailureListener(e ->
                            Log.e(TAG, "Failed to send acknowledgement: " + e.getMessage()));

        } catch (Exception e) {
            Log.e(TAG, "Error sending acknowledgement: " + e.getMessage());
        }
    }
}