package by.overpas.mauth.core.google.signin

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

internal suspend fun <T> Task<T>.await(): Result<T> =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value -> continuation.resume(Result.success(value)) }
        addOnFailureListener { failure -> continuation.resume(Result.failure(failure)) }
    }
