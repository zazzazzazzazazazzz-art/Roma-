package com.axelforge.standforgg

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot

class GoogleAuthPlugin(godot: Godot) : GodotPlugin(godot) {

    override fun getPluginName() = "GoogleAuth"

    override fun getPluginSignals(): Set<SignalInfo> {
        return setOf(
            SignalInfo("google_login_success", String::class.java),
            SignalInfo("google_login_failed", String::class.java)
        )
    }

    @UsedByGodot
    fun signIn(webClientId: String) {
        val activity = activity ?: return

        val options = GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN
        )
            .requestIdToken(webClientId)
            .requestEmail()
            .build()

        val client = GoogleSignIn.getClient(activity, options)

        activity.runOnUiThread {
            activity.startActivityForResult(
                client.signInIntent,
                9001
            )
        }
    }

    override fun onMainActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        if (requestCode != 9001) return

        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            emitSignal(
                "google_login_success",
                account.idToken ?: ""
            )
        } catch (e: Exception) {
            emitSignal(
                "google_login_failed",
                e.message ?: "Google Sign-In failed"
            )
        }
    }
}
