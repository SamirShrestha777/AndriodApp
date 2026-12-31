package com.example.c39b.view

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c39b.R
import com.example.c39b.repo.UserRepoImpl
import com.example.c39b.viewmodel.UserViewModel
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplashBody()
        }
    }
}

@Composable
fun SplashBody() {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val activity = context.findActivity()

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            delay(2500)
            val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
            val rememberMe = sharedPreferences.getBoolean("remember_me", false)
            val email = sharedPreferences.getString("email", null)
            val password = sharedPreferences.getString("password", null)

            if (rememberMe && !email.isNullOrEmpty() && !password.isNullOrEmpty()) {
                userViewModel.login(email, password) { success, _ ->
                    val intent = if (success) {
                        Intent(context, DashboardActivity::class.java)
                    } else {
                        Intent(context, LoginActivity::class.java)
                    }
                    context.startActivity(intent)
                    activity?.finish()
                }
            } else {
                val intent = Intent(context, LoginActivity::class.java)
                context.startActivity(intent)
                activity?.finish()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ecom),
                contentDescription = "App Logo",
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome to Ecom",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Blue
            )

            Spacer(modifier = Modifier.height(24.dp))

            CircularProgressIndicator(color = Color.Blue)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashPreview() {
    SplashBody()
}
