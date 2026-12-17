package com.example.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

object FirebaseHelper {
    private const val TAG = "FirebaseHelper"

    fun isConfigured(context: Context): Boolean {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            Log.w(TAG, "Firebase is not yet configured or google-services.json is missing: ${e.message}")
            false
        }
    }

    fun getAuth(context: Context): FirebaseAuth? {
        return try {
            if (isConfigured(context)) FirebaseAuth.getInstance() else null
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseAuth unavailable: ${e.message}")
            null
        }
    }

    fun getFirestore(context: Context): FirebaseFirestore? {
        return try {
            if (isConfigured(context)) {
                val db = FirebaseFirestore.getInstance()
                // Enable offline persistence settings where appropriate
                db
            } else null
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseFirestore unavailable: ${e.message}")
            null
        }
    }

    fun getStorage(context: Context): FirebaseStorage? {
        return try {
            if (isConfigured(context)) FirebaseStorage.getInstance() else null
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseStorage unavailable: ${e.message}")
            null
        }
    }
}
