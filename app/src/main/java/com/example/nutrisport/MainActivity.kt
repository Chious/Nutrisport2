package com.example.nutrisport

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nutrisport.ui.theme.NutrisportTheme
import com.mmk.kmpauth.google.GoogleAuthCredentials
import com.mmk.kmpauth.google.GoogleAuthProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        GoogleAuthProvider.create(
            credentials = GoogleAuthCredentials(
                serverId = "491732282426-7qf4607vlsikuqege241jqq9oko6pav1.apps.googleusercontent.com"
            )
        )
        enableEdgeToEdge()
        setContent {
            NutrisportTheme {
                AuthScreen()
            }
        }
    }
}
