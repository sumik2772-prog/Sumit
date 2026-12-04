package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.RestaurantProfile
import com.example.ui.OtpPurpose
import com.example.ui.OtpSession
import com.example.ui.components.ErrorBanner
import com.example.ui.components.SrgoBrandLogo
import com.example.ui.components.ThemeLanguageQuickBar
import com.example.ui.i18n.LocalAppStrings

private enum class AuthTab { SIGN_IN, REGISTER }
private enum class SignInMethod { PASSWORD, OTP }

@Composable
fun AuthScreen(
    profile: RestaurantProfile,
    currentTheme: AppThemePreset,
    currentLanguage: AppLanguage,
    otpSession: OtpSession?,
    onSignIn: (mobile: String, password: String) -> String?,
    onRegister: (name: String, mobile: String, password: String) -> String?,
    onRequestOtp: (mobile: String, purpose: OtpPurpose) -> String?,
    onVerifyOtpAndSignIn: (mobile: String, otp: String) -> String?,
    onResetPasswordWithOtp: (mobile: String, otp: String, newPassword: String, confirmPassword: String) -> String?,
    onClearOtpSession: () -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedTab by rememberSaveable { mutableStateOf(AuthTab.SIGN_IN) }
    var signInMethod by rememberSaveable { mutableStateOf(SignInMethod.PASSWORD) }
    var showForgotPassword by rememberSaveable { mutableStateOf(false) }

    var restaurantName by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var otpCode by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var newPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val returnToPasswordSignIn = {
        showForgotPassword = false
        selectedTab = AuthTab.SIGN_IN
        signInMethod = SignInMethod.PASSWORD
        otpCode = ""
        newPassword = ""
        confirmPassword = ""
        errorMessage = null
        onClearOtpSession()
    }

    BackHandler(
        enabled = showForgotPassword || (selectedTab == AuthTab.SIGN_IN && signInMethod == SignInMethod.OTP)
    ) {
        returnToPasswordSignIn()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ThemeLanguageQuickBar(
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                modifier = Modifier.align(Alignment.End)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SrgoBrandLogo(
                        size = 72.dp,
                        cornerRadius = 18.dp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (showForgotPassword) {
                        // Forgot Password & OTP Reset Flow
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = returnToPasswordSignIn,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("forgot_back_icon_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backToSignIn
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.resetPasswordTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ErrorBanner(message = errorMessage)
                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text(strings.mobileLabel) },
                            placeholder = { Text("9572873396") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_mobile_input")
                        )

                        val otpActiveForReset = otpSession?.purpose == OtpPurpose.RESET_PASSWORD &&
                            otpSession.mobile == mobile.trim()

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!otpActiveForReset) {
                            Button(
                                onClick = {
                                    otpCode = ""
                                    errorMessage = onRequestOtp(mobile, OtpPurpose.RESET_PASSWORD)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("forgot_send_otp_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = strings.sendOtp,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            LocalOtpPreviewBanner(
                                otpCode = otpSession.code,
                                onFillOtp = {
                                    otpCode = otpSession.code
                                    errorMessage = null
                                },
                                fillTag = "forgot_fill_otp_button"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text(strings.enterOtpLabel) },
                                placeholder = { Text("123456") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Pin,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_otp_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text(strings.newPasswordLabel) },
                                placeholder = { Text("••••") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                        Icon(
                                            imageVector = if (newPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (newPasswordVisible) "Hide password" else "Show password"
                                        )
                                    }
                                },
                                visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_new_password_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(strings.confirmPasswordLabel) },
                                placeholder = { Text("••••") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password"
                                        )
                                    }
                                },
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_confirm_password_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val err = onResetPasswordWithOtp(mobile, otpCode, newPassword, confirmPassword)
                                    if (err == null) {
                                        showForgotPassword = false
                                        selectedTab = AuthTab.SIGN_IN
                                        signInMethod = SignInMethod.PASSWORD
                                        password = ""
                                        otpCode = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                        errorMessage = null
                                    } else {
                                        errorMessage = err
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("forgot_reset_submit_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = strings.resetPasswordBtn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            TextButton(
                                onClick = {
                                    otpCode = ""
                                    errorMessage = onRequestOtp(mobile, OtpPurpose.RESET_PASSWORD)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("forgot_resend_otp_button")
                            ) {
                                Text(
                                    text = strings.resendOtp,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "रजिस्टर्ड नंबर: ${profile.mobile}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            TextButton(
                                onClick = {
                                    mobile = profile.mobile
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("forgot_demo_fill_button")
                            ) {
                                Text(
                                    text = "Fill",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        TextButton(
                            onClick = returnToPasswordSignIn,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("forgot_back_to_signin_button")
                        ) {
                            Text(
                                text = strings.backToSignIn,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        // Sign In / Register Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(4.dp)
                        ) {
                            AuthTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                val label = if (tab == AuthTab.SIGN_IN) {
                                    strings.signIn
                                } else {
                                    strings.register
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedTab = tab
                                            errorMessage = null
                                            otpCode = ""
                                            onClearOtpSession()
                                        }
                                        .testTag(if (tab == AuthTab.SIGN_IN) "auth_tab_signin" else "auth_tab_register"),
                                    color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .padding(horizontal = 8.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            textAlign = TextAlign.Center,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = selectedTab == AuthTab.SIGN_IN) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isPasswordMode = signInMethod == SignInMethod.PASSWORD
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                signInMethod = SignInMethod.PASSWORD
                                                errorMessage = null
                                                otpCode = ""
                                                onClearOtpSession()
                                            }
                                            .testTag("auth_mode_password_button"),
                                        color = if (isPasswordMode) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strings.loginWithPassword,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isPasswordMode) FontWeight.Bold else FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                color = if (isPasswordMode) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                signInMethod = SignInMethod.OTP
                                                errorMessage = null
                                            }
                                            .testTag("auth_mode_otp_button"),
                                        color = if (!isPasswordMode) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strings.loginWithOtp,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (!isPasswordMode) FontWeight.Bold else FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                color = if (!isPasswordMode) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ErrorBanner(message = errorMessage)
                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        AnimatedVisibility(visible = selectedTab == AuthTab.REGISTER) {
                            Column {
                                OutlinedTextField(
                                    value = restaurantName,
                                    onValueChange = { restaurantName = it },
                                    label = { Text(strings.restaurantNameLabel) },
                                    placeholder = { Text(stringResource(R.string.hint_restaurant_name)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_restaurant_name_input")
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text(strings.mobileLabel) },
                            placeholder = { Text("9572873396") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = if (selectedTab == AuthTab.SIGN_IN && signInMethod == SignInMethod.OTP) {
                                    ImeAction.Done
                                } else {
                                    ImeAction.Next
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_mobile_input")
                        )

                        if (selectedTab == AuthTab.SIGN_IN && signInMethod == SignInMethod.OTP) {
                            val otpActiveForLogin = otpSession?.purpose == OtpPurpose.LOGIN &&
                                otpSession.mobile == mobile.trim()

                            Spacer(modifier = Modifier.height(14.dp))

                            if (!otpActiveForLogin) {
                                Button(
                                    onClick = {
                                        otpCode = ""
                                        errorMessage = onRequestOtp(mobile, OtpPurpose.LOGIN)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("auth_send_otp_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(
                                        text = strings.sendOtp,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                LocalOtpPreviewBanner(
                                    otpCode = otpSession.code,
                                    onFillOtp = {
                                        otpCode = otpSession.code
                                        errorMessage = null
                                    },
                                    fillTag = "auth_fill_otp_button"
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                    label = { Text(strings.enterOtpLabel) },
                                    placeholder = { Text("123456") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Pin,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.NumberPassword,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_otp_input")
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        errorMessage = onVerifyOtpAndSignIn(mobile, otpCode)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("auth_verify_otp_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(
                                        text = strings.verifyAndSignIn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                OutlinedButton(
                                    onClick = {
                                        otpCode = ""
                                        errorMessage = onRequestOtp(mobile, OtpPurpose.LOGIN)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("auth_resend_otp_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = strings.resendOtp,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(strings.passwordLabel) },
                                placeholder = { Text("••••") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            if (selectedTab == AuthTab.SIGN_IN) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    TextButton(
                                        onClick = {
                                            showForgotPassword = true
                                            errorMessage = null
                                            otpCode = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            onClearOtpSession()
                                        },
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .heightIn(min = 48.dp)
                                            .testTag("auth_forgot_password_button")
                                    ) {
                                        Text(
                                            text = strings.forgotPassword,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            } else {
                                Spacer(modifier = Modifier.height(20.dp))
                            }

                            Button(
                                onClick = {
                                    errorMessage = if (selectedTab == AuthTab.SIGN_IN) {
                                        onSignIn(mobile, password)
                                    } else {
                                        onRegister(restaurantName, mobile, password)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("auth_submit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = if (selectedTab == AuthTab.SIGN_IN) {
                                        strings.signIn
                                    } else {
                                        strings.createAccount
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "डेमो लॉगिन: ${profile.mobile} / पासवर्ड: ${profile.password}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (selectedTab == AuthTab.SIGN_IN) {
                                Spacer(modifier = Modifier.width(4.dp))
                                TextButton(
                                    onClick = {
                                        mobile = profile.mobile
                                        if (signInMethod == SignInMethod.PASSWORD) {
                                            password = profile.password
                                        }
                                        errorMessage = null
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("auth_demo_fill_button")
                                ) {
                                    Text(
                                        text = "Fill",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalOtpPreviewBanner(
    otpCode: String,
    onFillOtp: () -> Unit,
    fillTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailRead,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "SMS / OTP Verification",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "OTP: $otpCode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            TextButton(
                onClick = onFillOtp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(fillTag)
            ) {
                Text(
                    text = "Fill OTP",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
