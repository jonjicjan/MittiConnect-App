package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.BorderLight
import com.example.ui.theme.GreenLight
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSecondary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthLoginScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onLoginSuccess: (name: String, phone: String, role: String, village: String, farmSize: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRole by remember { mutableStateOf("FARMER") } // FARMER or WORKER
    var phoneNumber by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var villageInput by remember { mutableStateOf("Mandya") }
    var farmSizeInput by remember { mutableStateOf("4.5") }
    var skillsInput by remember { mutableStateOf("Harvesting, Tractor Driver") }

    var isOtpSent by remember { mutableStateOf(false) }
    var otpDigitInput by remember { mutableStateOf("") }
    var showLanguageMenu by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Bar: Language Picker & Security Tag
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Firebase Verified",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
                        .clickable { showLanguageMenu = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("auth_language_picker"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = currentLanguage.nativeName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                DropdownMenu(
                    expanded = showLanguageMenu,
                    onDismissRequest = { showLanguageMenu = false }
                ) {
                    AppLanguage.values().forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang.nativeName, fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal) },
                            onClick = {
                                onSelectLanguage(lang)
                                showLanguageMenu = false
                            }
                        )
                    }
                }
            }
        }

        // App Hero Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(28.dp), spotColor = GreenPrimary.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🌾", fontSize = 32.sp)
                }

                Text(
                    text = "AgriWork AI",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Smart Labor Ecosystem for Farmers & Workers",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Role Selector Segmented Switch
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Farmer Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedRole == "FARMER") GreenPrimary else Color.Transparent)
                        .clickable { selectedRole = "FARMER" }
                        .padding(vertical = 12.dp)
                        .testTag("role_tab_farmer"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🌾", fontSize = 16.sp)
                        Text(
                            text = "Farmer Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selectedRole == "FARMER") Color.White else TextSecondary
                        )
                    }
                }

                // Worker Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedRole == "WORKER") GreenPrimary else Color.Transparent)
                        .clickable { selectedRole = "WORKER" }
                        .padding(vertical = 12.dp)
                        .testTag("role_tab_worker"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "👷", fontSize = 16.sp)
                        Text(
                            text = "Worker Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selectedRole == "WORKER") Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        // Authentication Main Form Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isOtpSent) "Enter Verification Code" else "Phone Authentication",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                if (!isOtpSent) {
                    // Name Field
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Full Name") },
                        placeholder = { Text("e.g. Ramesh Kumar") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_auth_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderLight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Phone Number Field
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { if (it.length <= 10) phoneNumber = it.filter { char -> char.isDigit() } },
                        label = { Text("Mobile Phone Number") },
                        leadingIcon = {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🇮🇳 +91 ", fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_auth_phone"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderLight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Location / Village
                    OutlinedTextField(
                        value = villageInput,
                        onValueChange = { villageInput = it },
                        label = { Text("Village / Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderLight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (selectedRole == "FARMER") {
                        OutlinedTextField(
                            value = farmSizeInput,
                            onValueChange = { farmSizeInput = it },
                            label = { Text("Farm Size (Acres)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GreenPrimary,
                                unfocusedBorderColor = BorderLight
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = skillsInput,
                            onValueChange = { skillsInput = it },
                            label = { Text("Skills & Expertise") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GreenPrimary,
                                unfocusedBorderColor = BorderLight
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            if (phoneNumber.length < 10) {
                                errorMessage = "Please enter a valid 10-digit mobile number"
                            } else {
                                errorMessage = null
                                isOtpSent = true
                                otpDigitInput = "123456" // Auto simulated OTP
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_send_otp")
                    ) {
                        Text("Send OTP via SMS 📩", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // OTP Verification Step
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GreenLight)
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = GreenPrimary)
                            Text(
                                text = "OTP sent to +91 $phoneNumber. Auto-detected OTP: 123456",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GreenSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = otpDigitInput,
                        onValueChange = { if (it.length <= 6) otpDigitInput = it },
                        label = { Text("6-Digit OTP Code") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_otp_code"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = BorderLight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = {
                            val finalName = nameInput.ifBlank { if (selectedRole == "FARMER") "Ramesh Kumar" else "Suresh Gowda" }
                            val finalPhone = "+91 ${phoneNumber.ifBlank { "9876543210" }}"
                            val parsedFarmSize = farmSizeInput.toFloatOrNull() ?: 4.5f
                            onLoginSuccess(finalName, finalPhone, selectedRole, villageInput, parsedFarmSize)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_verify_login")
                    ) {
                        Text("Verify & Login to AgriWork AI ✅", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "Edit phone number",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable { isOtpSent = false }
                    )
                }
            }
        }

        // Quick Demo Login Cards for One-Tap Testing
        Text(
            text = "QUICK DEMO ACCOUNTS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Farmer Demo Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
                    .clickable {
                        onLoginSuccess("Ramesh Kumar", "+91 98765 43210", "FARMER", "Mandya", 4.5f)
                    }
                    .padding(14.dp)
                    .testTag("demo_login_farmer"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🌾", fontSize = 22.sp)
                    Text(text = "Ramesh (Farmer)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                    Text(text = "Mandya • 4.5 Acres", fontSize = 11.sp, color = TextSecondary)
                }
            }

            // Worker Demo Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
                    .clickable {
                        onLoginSuccess("Suresh Gowda", "+91 91234 56789", "WORKER", "Mandya", 0.0f)
                    }
                    .padding(14.dp)
                    .testTag("demo_login_worker"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "👷", fontSize = 22.sp)
                    Text(text = "Suresh (Worker)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                    Text(text = "Mandya • Verified ⭐️ 4.8", fontSize = 11.sp, color = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
