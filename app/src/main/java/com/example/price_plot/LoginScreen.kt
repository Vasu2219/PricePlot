package com.example.price_plot

import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.priceLensHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.price_plot.viewmodel.AuthState
import com.example.price_plot.viewmodel.AuthViewModel

private val LightBg      = ContentBg
private val CardWhite    = Color(0xFFFFFFFF)
private val LabelGray    = Color(0xFF6B7280)
private val BorderGray   = Color(0xFFE5E7EB)
private val TextDark     = DeepBlue
private val LinkBlue     = DeepBlue
private val ErrorRed     = Color(0xFFEF4444)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMsg        by remember { mutableStateOf<String?>(null) }

    val authState by authViewModel.state.collectAsState()
    val isLoading = authState is AuthState.Loading

    // React to auth result
    LaunchedEffect(authState) {
        when (val s = authState) {
            is AuthState.Success -> {
                authViewModel.resetState()
                onLoginSuccess()
            }
            is AuthState.Error   -> errorMsg = s.message
            else                 -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Top white card area ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Back arrow
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LightBg)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text("‹", fontSize = 24.sp, color = TextDark, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Welcome Back 👋", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Sign in to your PriceLens account", fontSize = 14.sp, color = DeepBlue)
            Spacer(modifier = Modifier.height(24.dp))
        }
        Column(Modifier.fillMaxWidth().background(CardWhite).padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(32.dp))

            // Error message
            if (errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ErrorRed.copy(alpha = 0.1f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(errorMsg ?: "", color = ErrorRed, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Email field
            Text("Email Address", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null },
                placeholder = { Text("you@example.com", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor   = CardWhite, unfocusedContainerColor = CardWhite,
                    focusedBorderColor      = DeepBlue,  unfocusedBorderColor    = BorderGray,
                    focusedTextColor        = TextDark,  unfocusedTextColor      = TextDark
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password field
            Text("Password", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = null },
                placeholder = { Text("Enter your password", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = null, tint = LabelGray
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor   = CardWhite, unfocusedContainerColor = CardWhite,
                    focusedBorderColor      = DeepBlue,  unfocusedBorderColor    = BorderGray,
                    focusedTextColor        = TextDark,  unfocusedTextColor      = TextDark
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text("Forgot Password?", color = LinkBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Login button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(if (isLoading) DeepBlue.copy(alpha = 0.6f) else DeepBlue)
                    .clickable(enabled = !isLoading) { authViewModel.login(email, password) },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                } else {
                    Text("Login", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderGray, thickness = 1.dp)
                Text("  Or continue with  ", color = LabelGray, fontSize = 13.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderGray, thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Google placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth().height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardWhite)
                    .border(1.dp, BorderGray, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌐", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextDark)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // ── Bottom register row ───────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Don't have an account?  ", color = LabelGray, fontSize = 14.sp)
            Text(
                "Register",
                color = LinkBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onRegisterClick() }
            )
        }
    }
}
