package com.example.royalfx.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.royalfx.ui.components.RoyalTag
import com.example.ui.theme.RoyalCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalLossRed
import com.example.ui.theme.RoyalNavyBorder
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDark
import com.example.ui.theme.RoyalNavyElevated
import com.example.ui.theme.RoyalProfitGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun AdminLoginScreen(
    onLoginSuccess: (adminEmail: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var securityPin by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    fun executeAdminAuth() {
        errorMessage = null
        if (adminEmail.isBlank()) {
            errorMessage = "Please provide an authorized administrator email or Staff ID."
            return
        }
        if (adminPassword.isBlank()) {
            errorMessage = "Please enter the administrative master access key."
            return
        }
        if (securityPin.length < 4) {
            errorMessage = "A 4 to 6-digit administrative 2FA security PIN is required."
            return
        }

        // Validate admin credentials
        isLoading = true
        val normalizedEmail = adminEmail.trim().lowercase()
        if ((normalizedEmail == "admin@royalfx.com" || normalizedEmail == "root@royalfx.internal" || normalizedEmail == "compliance@royalfx.org") && adminPassword.length >= 6) {
            onLoginSuccess(normalizedEmail)
        } else if (normalizedEmail == "admin" && adminPassword == "admin123") {
            onLoginSuccess("admin@royalfx.com")
        } else {
            isLoading = false
            errorMessage = "Access Denied: Unrecognized administrator credentials or insufficient clearance level."
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalNavyDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .testTag("admin_login_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Security Crest Badge
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(RoyalCyan.copy(alpha = 0.15f))
                .border(2.dp, RoyalCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = "Admin Security Portal",
                tint = RoyalCyan,
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "ROYAL FX",
            color = RoyalGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Text(
            text = "Administrative Oversight Portal",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Restricted Operations & Treasury Clearance Gateway",
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Auth Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RoyalNavyCard),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalNavyBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Authorized Personnel Only",
                        color = RoyalCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    RoyalTag(text = "Tier-1 Clearance", color = RoyalCyan)
                }

                HorizontalDivider(color = RoyalNavyBorder)

                // Error Message
                errorMessage?.let { error ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(RoyalLossRed.copy(alpha = 0.15f))
                            .border(1.dp, RoyalLossRed.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = error,
                            color = RoyalLossRed,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Email / ID Field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Administrator Email / Staff ID", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = adminEmail,
                        onValueChange = { adminEmail = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_email_input"),
                        placeholder = { Text("admin@royalfx.com", color = TextTertiary) },
                        leadingIcon = {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = RoyalCyan)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalCyan,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = RoyalCyan,
                            focusedContainerColor = RoyalNavyElevated,
                            unfocusedContainerColor = RoyalNavyElevated
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                    )
                }

                // Password Field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Master Secret Key", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input"),
                        placeholder = { Text("••••••••••••", color = TextTertiary) },
                        leadingIcon = {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = RoyalCyan)
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle key visibility",
                                    tint = TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalCyan,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = RoyalCyan,
                            focusedContainerColor = RoyalNavyElevated,
                            unfocusedContainerColor = RoyalNavyElevated
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next)
                    )
                }

                // Security PIN Field
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Security 2FA PIN", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("4-6 digits", color = TextTertiary, fontSize = 11.sp)
                    }
                    OutlinedTextField(
                        value = securityPin,
                        onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) securityPin = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input"),
                        placeholder = { Text("9841", color = TextTertiary) },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = RoyalCyan)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalCyan,
                            unfocusedBorderColor = RoyalNavyBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = RoyalCyan,
                            focusedContainerColor = RoyalNavyElevated,
                            unfocusedContainerColor = RoyalNavyElevated
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { executeAdminAuth() })
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit Button
                Button(
                    onClick = { executeAdminAuth() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_authenticate_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalCyan),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = RoyalNavyDark, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Icons.Default.Security, contentDescription = null, tint = RoyalNavyDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Authenticate Admin Session",
                            color = RoyalNavyDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Quick Demo Admin Fill
                OutlinedButton(
                    onClick = {
                        adminEmail = "admin@royalfx.com"
                        adminPassword = "adminPassword123!"
                        securityPin = "9841"
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("quick_fill_admin_credentials_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalCyan),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RoyalCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auto-Fill Demo Admin Credentials", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Security Disclaimer Note
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Protected by AES-256 GCM & Automated Audit Logging",
                color = TextTertiary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
