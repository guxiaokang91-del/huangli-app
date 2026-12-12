package com.example.huangli.ui.security

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.huangli.domain.model.AppLockState
import com.example.huangli.ui.i18n.I18nText as Text
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppLockScreen(
    lockState: AppLockState,
    onUnlockAttempt: (String) -> Boolean,
    canUseBiometric: Boolean = false,
    onRequestBiometricUnlock: ((onError: (String?) -> Unit) -> Unit)? = null,
    cloudAccountName: String? = null,
    onVerifyCloudPasswordAndReset: (suspend (String) -> Boolean)? = null,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = true) {
        // Intercept back press while app is locked
    }

    var enteredPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showHint by remember { mutableStateOf(false) }
    var showCloudResetDialog by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val cooldownSeconds = ((lockState.cooldownUntilMillis - nowMillis + 999L) / 1000L).coerceAtLeast(0L)
    val inCooldown = cooldownSeconds > 0L
    var autoPromptedBiometric by remember { mutableStateOf(false) }

    LaunchedEffect(canUseBiometric, inCooldown) {
        if (canUseBiometric && !inCooldown && !autoPromptedBiometric && onRequestBiometricUnlock != null) {
            autoPromptedBiometric = true
            onRequestBiometricUnlock { msg ->
                if (!msg.isNullOrBlank()) {
                    errorText = msg
                }
            }
        }
    }

    LaunchedEffect(lockState.cooldownUntilMillis) {
        while (lockState.cooldownUntilMillis > System.currentTimeMillis()) {
            nowMillis = System.currentTimeMillis()
            delay(500L)
        }
        nowMillis = System.currentTimeMillis()
    }

    if (showCloudResetDialog && cloudAccountName != null && onVerifyCloudPasswordAndReset != null) {
        CloudResetLockDialog(
            account = cloudAccountName,
            onDismiss = { showCloudResetDialog = false },
            onVerifyAndReset = onVerifyCloudPasswordAndReset,
        )
    }

    fun appendDigit(digit: Char) {
        if (inCooldown || enteredPin.length >= lockState.pinLength) return
        errorText = null
        val next = enteredPin + digit
        enteredPin = next
        if (next.length == lockState.pinLength) {
            val ok = onUnlockAttempt(next)
            if (!ok) {
                enteredPin = ""
                nowMillis = System.currentTimeMillis()
                errorText = "密码不正确，请重试"
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_lock_screen"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp,
                ) {
                    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Text(
                    text = "每日黄历已锁定",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (inCooldown) "多次输入错误，请稍后再试" else "请输入 ${lockState.pinLength} 位数字密码解锁",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(lockState.pinLength) { idx ->
                        val filled = idx < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape,
                                ),
                        )
                    }
                }

                Box(modifier = Modifier.height(38.dp), contentAlignment = Alignment.Center) {
                    when {
                        inCooldown -> Text(
                            text = "请等待 ${cooldownSeconds} 秒后重试",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                        )
                        errorText != null -> Text(
                            text = errorText.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                        )
                        showHint && lockState.hint.isNotBlank() -> Text(
                            text = "密码提示：${lockState.hint}",
                            color = MaterialTheme.colorScheme.primary,
                        )
                        canUseBiometric && lockState.hint.isNotBlank() -> TextButton(
                            onClick = { showHint = true },
                        ) {
                            Text("查看密码提示", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val rows = listOf(
                    listOf('1', '2', '3'),
                    listOf('4', '5', '6'),
                    listOf('7', '8', '9'),
                )
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        row.forEach { digit ->
                            PinKeyButton(
                                label = digit.toString(),
                                enabled = !inCooldown,
                                onClick = { appendDigit(digit) },
                            )
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (canUseBiometric && onRequestBiometricUnlock != null) {
                        Surface(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !inCooldown) {
                                    errorText = null
                                    onRequestBiometricUnlock { msg ->
                                        if (!msg.isNullOrBlank()) {
                                            errorText = msg
                                        }
                                    }
                                }
                                .testTag("biometric_unlock_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Fingerprint,
                                    contentDescription = "指纹或面容解锁",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                    } else if (lockState.hint.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .clickable { showHint = !showHint },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "提示",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(74.dp))
                    }

                    PinKeyButton(
                        label = "0",
                        enabled = !inCooldown,
                        onClick = { appendDigit('0') },
                    )

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .clickable(enabled = enteredPin.isNotEmpty()) {
                                if (enteredPin.isNotEmpty()) {
                                    enteredPin = enteredPin.dropLast(1)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                            contentDescription = "退格",
                            tint = if (enteredPin.isNotEmpty()) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        )
                    }
                }

                if (cloudAccountName != null && onVerifyCloudPasswordAndReset != null) {
                    TextButton(onClick = { showCloudResetDialog = true }) {
                        Text("忘记密码？验证云端账号重置")
                    }
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("pin_key_$label"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            )
        }
    }
}

@Composable
private fun CloudResetLockDialog(
    account: String,
    onDismiss: () -> Unit,
    onVerifyAndReset: suspend (String) -> Boolean,
) {
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = { if (!busy) onDismiss() }) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("验证云端账号重置密码锁", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("账号：$account", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("云端登录密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss, enabled = !busy) { Text("取消") }
                    Button(
                        enabled = !busy && password.isNotBlank(),
                        onClick = {
                            busy = true
                            scope.launch {
                                val ok = onVerifyAndReset(password)
                                busy = false
                                if (ok) {
                                    onDismiss()
                                } else {
                                    error = "云端密码验证失败，请检查网络或密码"
                                }
                            }
                        },
                    ) {
                        Text("验证并关闭密码锁")
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockSetupDialog(
    requireCurrentPin: Boolean,
    onVerifyCurrentPin: (String) -> Boolean,
    onConfirmNewPin: (pin: String, hint: String) -> Boolean,
    onDismiss: () -> Unit,
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (requireCurrentPin) "修改应用密码锁" else "设置应用密码锁",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "开启后进入应用将需要验证数字密码，保护记事、账目与排盘隐私。",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (requireCurrentPin) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { currentPin = it.filter(Char::isDigit).take(6); error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("当前数字密码") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(4); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("lock_new_pin"),
                    label = { Text("4位数字密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it.filter(Char::isDigit).take(4); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("lock_confirm_pin"),
                    label = { Text("再次输入4位密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it.take(20) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("密码提示（选填，切勿直接写密码）") },
                    singleLine = true,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(
                        onClick = {
                            when {
                                requireCurrentPin && !onVerifyCurrentPin(currentPin) -> error = "当前密码不正确"
                                newPin.length != 4 -> error = "请输入4位数字密码"
                                newPin != confirmPin -> error = "两次输入的密码不一致"
                                hint.trim() == newPin -> error = "密码提示不能与密码相同"
                                !onConfirmNewPin(newPin, hint) -> error = "密码保存失败，请重试"
                                else -> onDismiss()
                            }
                        },
                    ) {
                        Text("保存")
                    }
                }
            }
        }
    }
}

@Composable
fun AppLockDisableDialog(
    onVerifyCurrentPin: (String) -> Boolean,
    onDisableConfirmed: () -> Unit,
    onDismiss: () -> Unit,
) {
    var currentPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("关闭应用密码锁", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("请输入当前密码确认关闭密码锁。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { currentPin = it.filter(Char::isDigit).take(6); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("当前数字密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Button(
                        onClick = {
                            if (onVerifyCurrentPin(currentPin)) {
                                onDisableConfirmed()
                                onDismiss()
                            } else {
                                error = "密码不正确"
                            }
                        },
                    ) {
                        Text("确认关闭")
                    }
                }
            }
        }
    }
}
