package com.feder.compose.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg @Composable get() = MaterialTheme.colorScheme.background
private val Surface @Composable get() = MaterialTheme.colorScheme.surfaceVariant
private val Border @Composable get() = MaterialTheme.colorScheme.outlineVariant
private val Accent @Composable get() = MaterialTheme.colorScheme.primary
private val Muted @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun LoginScreen(
    initialServer: String,
    error: String?,
    loading: Boolean,
    onLogin: (String, String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onQr: () -> Unit
) {
    var server by remember { mutableStateOf(initialServer) }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Bg).padding(32.dp, 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Feder", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally))
        Text("Secure messenger", fontSize = 14.sp, color = Muted,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 40.dp))

        @Composable fun field(label: String, value: String, onChange: (String) -> Unit,
                              password: Boolean = false, trailing: @Composable (() -> Unit)? = null) {
            Text(label.uppercase(), fontSize = 12.sp, color = Muted, modifier = Modifier.padding(bottom = 8.dp))
            OutlinedTextField(
                value = value, onValueChange = onChange, singleLine = true,
                visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else KeyboardType.Text),
                trailingIcon = trailing,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedContainerColor = Surface, unfocusedContainerColor = Surface,
                    focusedBorderColor = Accent, unfocusedBorderColor = Border,
                    cursorColor = Accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)
            )
        }

        field("Server", server, { server = it })
        field("Username", user, { user = it })
        field("Password", pass, { pass = it }, password = true, trailing = {
            TextButton(onClick = onQr) { Text("QR", color = Accent, fontWeight = FontWeight.Bold) }
        })

        if (error != null) Text(error, color = Color(0xFFFF8A80), fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp))

        Button(
            onClick = { onLogin(server, user, pass) },
            enabled = !loading && user.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (loading) "Signing in…" else "Sign In", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }

        TextButton(onClick = { onRegister(server, user, pass) },
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 20.dp)) {
            Text("Create user", color = Accent, fontSize = 15.sp)
        }
    }
}
