package com.bombombakery.app.data.repository

import android.os.Build
import com.bombombakery.app.core.network.ApiClient
import com.bombombakery.app.core.network.api.AuthApi
import com.bombombakery.app.core.security.TokenManager
import com.bombombakery.app.core.util.Formatters
import com.bombombakery.app.data.model.FirebaseLoginRequest
import com.bombombakery.app.data.model.UserDto
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepository(
    private val apiClient: ApiClient,
    private val tokenManager: TokenManager,
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    private fun api(): AuthApi = apiClient.service(AuthApi::class.java)

    suspend fun login(email: String, password: String): Result<UserDto> {
        val cleanEmail = email.trim()
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).awaitTask()
            val firebaseUser = authResult.user
                ?: throw IllegalStateException("Sesi Firebase tidak ditemukan setelah login.")
            val tokenResult = firebaseUser.getIdToken(true).awaitTask()
            val idToken = tokenResult.token
                ?: throw IllegalStateException("Gagal mengambil ID Token Firebase.")

            val response = api().firebaseLogin(
                FirebaseLoginRequest(
                    idToken = idToken,
                    deviceName = "${Build.MANUFACTURER}-${Build.MODEL}".take(75),
                ),
            )
            tokenManager.saveSession(
                token = response.token,
                userId = response.user.id,
                name = response.user.name,
                email = response.user.email,
                role = response.user.role,
            )
            Result.success(response.user)
        } catch (e: Exception) {
            runCatching { firebaseAuth.signOut() }
            Result.failure(Exception(mapAuthError(e), e))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        return try {
            firebaseAuth.sendPasswordResetEmail(cleanEmail).awaitTask()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e), e))
        }
    }

    suspend fun logout() {
        runCatching { api().logout() }
        runCatching { firebaseAuth.signOut() }
        tokenManager.clearSession()
    }

    private fun mapAuthError(error: Exception): String = when (error) {
        is FirebaseNetworkException -> "Tidak ada koneksi internet untuk autentikasi Firebase."
        is FirebaseAuthException -> when (error.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Format email tidak valid."
            "ERROR_WRONG_PASSWORD",
            "ERROR_USER_NOT_FOUND",
            "ERROR_INVALID_CREDENTIAL" -> "Email atau kata sandi salah."
            "ERROR_USER_DISABLED" -> "Akun Firebase dinonaktifkan. Hubungi Superadmin."
            "ERROR_TOO_MANY_REQUESTS" -> "Terlalu banyak percobaan login. Tunggu beberapa menit."
            else -> error.localizedMessage ?: "Autentikasi Firebase gagal."
        }
        else -> Formatters.parseError(error)
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result -> cont.resume(result) }
        addOnFailureListener { exc -> cont.resumeWithException(exc) }
        addOnCanceledListener { cont.cancel() }
    }
}
