package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.UserProfile
import com.example.data.remote.FirebaseHelper
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AuthRepository(private val context: Context) {

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _firebaseConfigured = MutableStateFlow(false)
    val firebaseConfigured: StateFlow<Boolean> = _firebaseConfigured.asStateFlow()

    init {
        checkInitialAuth()
    }

    private fun checkInitialAuth() {
        val configured = FirebaseHelper.isConfigured(context)
        _firebaseConfigured.value = configured

        if (configured) {
            val auth: FirebaseAuth? = FirebaseHelper.getAuth(context)
            val fbUser: FirebaseUser? = auth?.currentUser
            if (fbUser != null) {
                _currentUser.value = UserProfile(
                    uid = fbUser.uid,
                    displayName = fbUser.displayName ?: "တောင်သူ",
                    email = fbUser.email ?: "",
                    preferredLanguage = AppStrings.currentLanguage.code,
                    createdAt = fbUser.metadata?.creationTimestamp ?: System.currentTimeMillis(),
                    isAdmin = fbUser.email?.endsWith("@paofarm.admin") == true
                )
            }
        }
    }

    suspend fun login(email: String, pass: String): Result<UserProfile> {
        val auth: FirebaseAuth? = FirebaseHelper.getAuth(context)
        if (auth != null) {
            return try {
                val authResult = auth.signInWithEmailAndPassword(email, pass).await()
                val fbUser = authResult.user
                val profile = UserProfile(
                    uid = fbUser?.uid ?: UUID.randomUUID().toString(),
                    displayName = fbUser?.displayName ?: email.substringBefore("@"),
                    email = email,
                    preferredLanguage = AppStrings.currentLanguage.code,
                    createdAt = System.currentTimeMillis(),
                    isAdmin = email.contains("admin")
                )
                _currentUser.value = profile
                Result.success(profile)
            } catch (e: Exception) {
                Log.e("AuthRepository", "Firebase login failed: ${e.message}")
                Result.failure(e)
            }
        } else {
            // Local offline farmer mode
            val profile = UserProfile(
                uid = "offline_farmer_" + email.hashCode().toString(),
                displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = email,
                preferredLanguage = AppStrings.currentLanguage.code,
                createdAt = System.currentTimeMillis(),
                isAdmin = email.contains("admin")
            )
            _currentUser.value = profile
            return Result.success(profile)
        }
    }

    suspend fun register(name: String, email: String, pass: String): Result<UserProfile> {
        val auth: FirebaseAuth? = FirebaseHelper.getAuth(context)
        if (auth != null) {
            return try {
                val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
                val fbUser = authResult.user
                val profile = UserProfile(
                    uid = fbUser?.uid ?: UUID.randomUUID().toString(),
                    displayName = name.ifBlank { "တောင်သူ" },
                    email = email,
                    preferredLanguage = AppStrings.currentLanguage.code,
                    createdAt = System.currentTimeMillis(),
                    isAdmin = email.contains("admin")
                )
                _currentUser.value = profile

                // Write to Firestore users collection
                val db = FirebaseHelper.getFirestore(context)
                db?.collection("users")?.document(profile.uid)?.set(profile)

                Result.success(profile)
            } catch (e: Exception) {
                Log.e("AuthRepository", "Firebase register failed: ${e.message}")
                Result.failure(e)
            }
        } else {
            val profile = UserProfile(
                uid = "offline_farmer_" + UUID.randomUUID().toString().take(6),
                displayName = name.ifBlank { "တောင်သူဦးကြီး" },
                email = email,
                preferredLanguage = AppStrings.currentLanguage.code,
                createdAt = System.currentTimeMillis(),
                isAdmin = email.contains("admin")
            )
            _currentUser.value = profile
            return Result.success(profile)
        }
    }

    fun logout() {
        val auth: FirebaseAuth? = FirebaseHelper.getAuth(context)
        auth?.signOut()
        _currentUser.value = null
    }

    fun setLanguage(language: AppLanguage) {
        AppStrings.currentLanguage = language
        val current = _currentUser.value
        if (current != null) {
            _currentUser.value = current.copy(preferredLanguage = language.code)
            val db = FirebaseHelper.getFirestore(context)
            db?.collection("users")?.document(current.uid)?.update("preferredLanguage", language.code)
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        val auth: FirebaseAuth? = FirebaseHelper.getAuth(context)
        val uid = _currentUser.value?.uid
        if (auth?.currentUser != null) {
            try {
                if (uid != null) {
                    val db = FirebaseHelper.getFirestore(context)
                    db?.collection("users")?.document(uid)?.delete()
                }
                auth.currentUser!!.delete().await()
            } catch (e: Exception) {
                Log.e("AuthRepository", "Account deletion error: ${e.message}")
            }
        }
        _currentUser.value = null
        return Result.success(Unit)
    }
}
