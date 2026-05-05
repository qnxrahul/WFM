package com.wfm.app.auth

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class OtpState {
    object Idle : OtpState()
    object Sending : OtpState()
    data class CodeSent(val verificationId: String) : OtpState()
    object Verifying : OtpState()
    data class Success(val uid: String) : OtpState()
    data class Error(val message: String) : OtpState()
    data class AutoVerified(val uid: String) : OtpState()
}

@Singleton
class OtpAuthManager @Inject constructor() {

    private val firebaseAuth = FirebaseAuth.getInstance()
    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun sendOtp(phoneNumber: String, activity: Activity): Flow<OtpState> = callbackFlow {
        trySend(OtpState.Sending)

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Auto-verification (SMS Retriever)
                firebaseAuth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->
                        trySend(OtpState.AutoVerified(result.user?.uid ?: ""))
                    }
                    .addOnFailureListener { e ->
                        trySend(OtpState.Error(e.message ?: "Auto verification failed"))
                    }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(OtpState.Error(e.message ?: "Verification failed"))
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                storedVerificationId = verificationId
                resendToken = token
                trySend(OtpState.CodeSent(verificationId))
            }
        }

        val options = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

        awaitClose { }
    }

    suspend fun verifyOtp(otp: String): Result<String> {
        val verificationId = storedVerificationId
            ?: return Result.failure(Exception("No verification in progress"))

        return suspendCancellableCoroutine { continuation ->
            val credential = PhoneAuthProvider.getCredential(verificationId, otp)
            firebaseAuth.signInWithCredential(credential)
                .addOnSuccessListener { result ->
                    continuation.resume(Result.success(result.user?.uid ?: ""))
                }
                .addOnFailureListener { e ->
                    continuation.resume(Result.failure(e))
                }
        }
    }

    fun resendOtp(phoneNumber: String, activity: Activity): Flow<OtpState> = callbackFlow {
        trySend(OtpState.Sending)
        val token = resendToken

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                firebaseAuth.signInWithCredential(credential)
                    .addOnSuccessListener { trySend(OtpState.AutoVerified(it.user?.uid ?: "")) }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(OtpState.Error(e.message ?: "Failed"))
            }

            override fun onCodeSent(verificationId: String, newToken: PhoneAuthProvider.ForceResendingToken) {
                storedVerificationId = verificationId
                resendToken = newToken
                trySend(OtpState.CodeSent(verificationId))
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        if (token != null) optionsBuilder.setForceResendingToken(token)

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        awaitClose { }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }
}
