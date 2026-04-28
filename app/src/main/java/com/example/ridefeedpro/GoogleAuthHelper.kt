package com.example.ridefeedpro

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

class GoogleAuthHelper(private val context : Context) {
    private val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("824148466297-ss1233s5rhnbo4lpjltsk5510a4olme8.apps.googleusercontent.com")
        .requestEmail()
        .build()


    val googleClient: GoogleSignInClient = GoogleSignIn.getClient(context, gso)

}