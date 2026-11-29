package com.iqoption.neo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqoption.neo.ui.components.IqOptionBrandMark
import com.iqoption.neo.ui.components.NeoCyanActionButton
import com.iqoption.neo.ui.components.NeoGlassCard
import com.iqoption.neo.ui.theme.NeoColors

@Composable
fun LoginScreen(
    initialEmail: String,
    initialRemember: Boolean,
    isConnecting: Boolean,
    errorMessage: String?,
    onLoginLiveDemo: (email: String, password: String, rememberEmail: Boolean) -> Unit,
    onContinueOfflineSimulator: () -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var rememberEmail by remember { mutableStateOf(initialRemember) }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(initialEmail) {
        if (email.isBlank() && initialEmail.isNotBlank()) {
            email = initialEmail
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NeoColors.BgDeep, NeoColors.BgMid)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IqOptionBrandMark(sizeDp = 64)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "IQ Option ",
                    color = NeoColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "NEO",
                    color = NeoColors.CyanBright,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }
            Text(
                text = "Acesso Exclusivo à Conta DEMO",
                color = NeoColors.TextSecondary,
                fontSize = 13.5.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Banner de trava de segurança PRACTICE / DEMO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeoColors.GoldBg)
                    .border(1.dp, NeoColors.GoldBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = NeoColors.Gold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CONTA DEMO (PRACTICE) TRAVADA\nDinheiro real bloqueado por código",
                        color = NeoColors.Gold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 15.sp
                    )
                }
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = NeoColors.GreenWin,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            NeoGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeoColors.CardBorderGlow,
                contentPadding = PaddingValues(18.dp)
            ) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeoColors.CyanPrimary,
                    unfocusedBorderColor = NeoColors.CardBorder,
                    focusedTextColor = NeoColors.TextPrimary,
                    unfocusedTextColor = NeoColors.TextPrimary,
                    focusedLabelColor = NeoColors.CyanPrimary,
                    unfocusedLabelColor = NeoColors.TextSecondary,
                    cursorColor = NeoColors.CyanPrimary
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail IQ Option") },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = NeoColors.CyanPrimary)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Senha") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = NeoColors.CyanPrimary)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Mostrar senha",
                                tint = NeoColors.TextSecondary
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lembrar e-mail",
                        color = NeoColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Switch(
                        checked = rememberEmail,
                        onCheckedChange = { rememberEmail = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NeoColors.CyanPrimary
                        )
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeoColors.RedLoss.copy(alpha = 0.14f))
                            .border(1.dp, NeoColors.RedLoss.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            color = NeoColors.RedLoss,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isConnecting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = NeoColors.CyanPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Conectando em DEMO...",
                                color = NeoColors.CyanPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    NeoCyanActionButton(
                        text = "Entrar na IQ Option (DEMO)",
                        onClick = { onLoginLiveDemo(email, password, rememberEmail) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = onContinueOfflineSimulator,
                enabled = !isConnecting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NeoColors.CardBorderGlow),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = NeoColors.SurfaceCard,
                    contentColor = NeoColors.TextPrimary
                )
            ) {
                Text(
                    text = "Usar Simulador Offline (Sem Login)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Operações reais via API ocorrem somente na carteira PRACTICE (DEMO), sem 2FA.",
                color = NeoColors.TextMuted,
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
