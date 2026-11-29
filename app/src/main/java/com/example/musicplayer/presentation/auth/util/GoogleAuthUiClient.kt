package com.example.musicplayer.presentation.auth.util

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential


class GoogleAuthUiClient(
    private val context: Context
) {

    private val credentialManager = CredentialManager.create(context)
    private val serverClientId = "939408551973-e8qqg7ir5590f12unn3l5sh2mt4lc2l6.apps.googleusercontent.com"

    suspend fun getGoogleIdToken(): Result<String> = runCatching {
        val result = try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            credentialManager.getCredential(
                request = request,
                context = context
            )
        } catch (e: NoCredentialException) {
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId)
                .build()

            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            credentialManager.getCredential(
                request = fallbackRequest,
                context = context
            )
        }

        extractIdToken(result)
    }

    private fun extractIdToken(result: GetCredentialResponse): String {
        val credential = result.credential
        if (
            credential is CustomCredential &&
            (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL ||
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL)
        ) {
            return GoogleIdTokenCredential.createFrom(credential.data).idToken
        } else {
            throw IllegalStateException("Неверный тип учетных данных")
        }
    }
}