package com.example.price_plot

import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.priceLensHeader
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.price_plot.viewmodel.AuthState
import com.example.price_plot.viewmodel.AuthViewModel

private val RegBg       = ContentBg
private val RegCard     = Color(0xFFFFFFFF)
private val RegGray     = Color(0xFF6B7280)
private val RegBorder   = Color(0xFFE5E7EB)
private val RegDark     = DeepBlue
private val RegLinkBlue = DeepBlue
private val RegErrorRed = Color(0xFFEF4444)

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    var username        by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMsg        by remember { mutableStateOf<String?>(null) }

    val authState by authViewModel.state.collectAsState()
    val isLoading = authState is AuthState.Loading

    LaunchedEffect(authState) {
        when (val s = authState) {
            is AuthState.Success -> {
                authViewModel.resetState()
                onRegisterSuccess()
            }
            is AuthState.Error   -> errorMsg = s.message
            else                 -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RegBg)
            .verticalScroll(rememberScrollState())
    ) {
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
                    .size(36.dp).clip(CircleShape).background(RegBg)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text("‹", fontSize = 24.sp, color = RegDark, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Create Account 🚀", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = RegDark)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Join PriceLens and start saving", fontSize = 14.sp, color = DeepBlue)
            Spacer(modifier = Modifier.height(24.dp))
        }
        Column(Modifier.fillMaxWidth().background(RegCard).padding(horizontal = 24.dp)) {
            Spacer(modifier = Modifier.height(28.dp))

            // Error
            if (errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(RegErrorRed.copy(alpha = 0.1f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(errorMsg ?: "", color = RegErrorRed, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Username
            FieldLabel("Username")
            OutlinedTextField(
                value = username, onValueChange = { username = it; errorMsg = null },
                placeholder = { Text("johndoe", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true, shape = RoundedCornerShape(12.dp),
                colors = fieldColors(), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Email
            FieldLabel("Email Address")
            OutlinedTextField(
                value = email, onValueChange = { email = it; errorMsg = null },
                placeholder = { Text("you@example.com", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp), colors = fieldColors(), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password
            FieldLabel("Password")
            OutlinedTextField(
                value = password, onValueChange = { password = it; errorMsg = null },
                placeholder = { Text("Min 6 characters", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, null, tint = RegGray)
                    }
                },
                shape = RoundedCornerShape(12.dp), colors = fieldColors(), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm password
            FieldLabel("Confirm Password")
            OutlinedTextField(
                value = confirmPassword, onValueChange = { confirmPassword = it; errorMsg = null },
                placeholder = { Text("Repeat password", color = Color(0xFFB0B8C6), fontSize = 14.sp) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(12.dp), colors = fieldColors(), modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Register button
            Box(
                modifier = Modifier
                    .fillMaxWidth().height(54.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(if (isLoading) DeepBlue.copy(alpha = 0.6f) else DeepBlue)
                    .clickable(enabled = !isLoading) {
                        if (password != confirmPassword) {
                            errorMsg = "Passwords do not match"
                            return@clickable
                        }
                        authViewModel.register(username, email, password)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                } else {
                    Text("Create Account", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Bottom login link
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account?  ", color = RegGray, fontSize = 14.sp)
            Text("Login", color = RegLinkBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() })
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DeepBlue)
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor   = Color(0xFFFFFFFF), unfocusedContainerColor = Color(0xFFFFFFFF),
    focusedBorderColor      = DeepBlue,          unfocusedBorderColor    = Color(0xFFE5E7EB),
    focusedTextColor        = DeepBlue,  unfocusedTextColor      = DeepBlue
)
