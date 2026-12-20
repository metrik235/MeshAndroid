package ru.mesh.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Fill these values only with parameters issued for this app by the SUDIR operator.
 * Never put a client_secret in the APK. If the provider requires a confidential client,
 * token exchange must be performed by an approved backend instead.
 */
internal object MeshOAuthConfig {
    const val CLIENT_ID = ""
    const val AUTHORIZATION_ENDPOINT = ""
    const val TOKEN_ENDPOINT = ""
    const val REDIRECT_URI = "ru.mesh.app:/oauth2redirect"
    const val SCOPES = "openid profile"

    fun isConfigured(): Boolean =
        CLIENT_ID.isNotBlank() &&
            AUTHORIZATION_ENDPOINT.startsWith("https://") &&
            TOKEN_ENDPOINT.startsWith("https://") &&
            REDIRECT_URI.startsWith("ru.mesh.app:")
}

internal class MeshOAuthClient(activity: Activity) {
    private val appContext = activity.applicationContext
    private val authorizationService = AuthorizationService(activity)
    private val secureStore = SecureAuthStateStore(appContext)

    fun createAuthorizationIntent(): Intent? {
        if (!MeshOAuthConfig.isConfigured()) return null

        val serviceConfig = AuthorizationServiceConfiguration(
            android.net.Uri.parse(MeshOAuthConfig.AUTHORIZATION_ENDPOINT),
            android.net.Uri.parse(MeshOAuthConfig.TOKEN_ENDPOINT)
        )
        val request = AuthorizationRequest.Builder(
            serviceConfig,
            MeshOAuthConfig.CLIENT_ID,
            ResponseTypeValues.CODE,
            android.net.Uri.parse(MeshOAuthConfig.REDIRECT_URI)
        )
            .setScope(MeshOAuthConfig.SCOPES)
            .build()

        // AppAuth creates and validates the PKCE verifier/challenge for the authorization request.
        return authorizationService.getAuthorizationRequestIntent(request)
    }

    fun handleAuthorizationResult(data: Intent, callback: (Boolean, String?) -> Unit) {
        val response = AuthorizationResponse.fromIntent(data)
        val exception = AuthorizationException.fromIntent(data)
        if (response == null) {
            callback(false, exception?.errorDescription ?: "Сервер не вернул код авторизации")
            return
        }

        val state = AuthState(response, exception)
        authorizationService.performTokenRequest(response.createTokenExchangeRequest()) { tokenResponse, tokenException ->
            state.update(tokenResponse, tokenException)
            if (tokenResponse == null) {
                callback(false, tokenException?.errorDescription ?: "Не удалось получить токен")
                return@performTokenRequest
            }
            try {
                secureStore.save(state.jsonSerializeString())
                callback(true, null)
            } catch (_: Exception) {
                callback(false, "Не удалось безопасно сохранить состояние авторизации")
            }
        }
    }

    fun dispose() {
        authorizationService.dispose()
    }
}

/** AES-GCM encrypted AuthState storage backed by a non-exportable Android Keystore key. */
private class SecureAuthStateStore(context: Context) {
    private val preferences = context.getSharedPreferences("mesh_secure_auth", Context.MODE_PRIVATE)
    private val alias = "mesh.oauth.authstate.aes"

    fun save(value: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
        val packed = cipher.iv + encrypted
        check(preferences.edit().putString("auth_state", Base64.encodeToString(packed, Base64.NO_WRAP)).commit())
    }

    @Suppress("unused")
    fun load(): String? {
        val packedString = preferences.getString("auth_state", null) ?: return null
        val packed = Base64.decode(packedString, Base64.NO_WRAP)
        require(packed.size > 12) { "Invalid encrypted auth state" }
        val iv = packed.copyOfRange(0, 12)
        val ciphertext = packed.copyOfRange(12, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}
