package com.example.huangli.ui.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.huangli.data.remote.BackendRepository
import com.example.huangli.data.remote.CloudBackup
import com.example.huangli.data.remote.CloudDevice
import com.example.huangli.domain.model.BaziGender
import com.example.huangli.ui.i18n.I18nText as Text
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudAccountScreen(
    repository: BackendRepository,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
) {
    val state by repository.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var account by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordAgain by remember { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var genderName by rememberSaveable { mutableStateOf("") }
    var birthYearText by rememberSaveable { mutableStateOf("") }
    var birthMonth by rememberSaveable { mutableIntStateOf(0) }
    var occupation by rememberSaveable { mutableStateOf("") }
    var selectedHobbiesCsv by rememberSaveable { mutableStateOf("") }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var registerMode by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var backups by remember { mutableStateOf<List<CloudBackup>>(emptyList()) }
    var devices by remember { mutableStateOf<List<CloudDevice>>(emptyList()) }
    var restoring by remember { mutableStateOf<CloudBackup?>(null) }
    var confirmingEmptyBackup by remember { mutableStateOf(false) }
    var accountAction by remember { mutableStateOf<AccountAction?>(null) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newPasswordAgain by remember { mutableStateOf("") }

    fun runAction(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = null
        scope.launch {
            try {
                action()
                messageIsError = false
            } catch (error: Exception) {
                message = error.message ?: "操作失败，请稍后重试"
                messageIsError = true
            } finally {
                busy = false
            }
        }
    }

    suspend fun reloadBackups() {
        backups = repository.listBackups()
    }

    suspend fun reloadDevices() {
        devices = repository.listDevices()
    }

    LaunchedEffect(state.user?.id) {
        if (state.isLoggedIn) {
            runCatching { reloadBackups() }
            runCatching { reloadDevices() }
        } else {
            backups = emptyList()
            devices = emptyList()
        }
    }

    accountAction?.let { action ->
        AlertDialog(
            onDismissRequest = { if (!busy) accountAction = null },
            title = {
                Text(
                    text = if (action == AccountAction.CHANGE_PASSWORD) "修改密码" else "注销云端账号",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (action == AccountAction.DELETE_ACCOUNT) {
                        Text(
                            text = "注销后，云端账号、设备和所有云备份会被清除，无法恢复。手机本地数据不会删除。",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text(if (action == AccountAction.CHANGE_PASSWORD) "原密码" else "输入密码确认") },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                    )
                    if (action == AccountAction.CHANGE_PASSWORD) {
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("新密码（至少12位）") },
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = newPasswordAgain,
                            onValueChange = { newPasswordAgain = it },
                            label = { Text("再次输入新密码") },
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (oldPassword.isBlank()) {
                            message = "请输入密码"
                            messageIsError = true
                        } else if (action == AccountAction.CHANGE_PASSWORD && (newPassword.length < 12 || newPassword != newPasswordAgain)) {
                            message = "新密码至少12位，并且两次输入必须一致"
                            messageIsError = true
                        } else {
                            runAction {
                                if (action == AccountAction.CHANGE_PASSWORD) {
                                    repository.changePassword(oldPassword, newPassword)
                                    message = "密码修改成功，请使用新密码重新登录"
                                } else {
                                    repository.deleteAccount(oldPassword)
                                    message = "云端账号已经注销"
                                }
                                accountAction = null
                                oldPassword = ""
                                newPassword = ""
                                newPasswordAgain = ""
                            }
                        }
                    },
                    colors = if (action == AccountAction.DELETE_ACCOUNT) {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                ) { Text(if (action == AccountAction.CHANGE_PASSWORD) "确认修改" else "确认注销") }
            },
            dismissButton = { TextButton(onClick = { accountAction = null }) { Text("取消") } },
        )
    }

    if (showMonthPicker) {
        AlertDialog(
            onDismissRequest = { showMonthPicker = false },
            title = { Text("选择出生月份", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..12).chunked(3).forEach { rowMonths ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowMonths.forEach { m ->
                                val picked = birthMonth == m
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .clickable {
                                            birthMonth = m
                                            showMonthPicker = false
                                        },
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                    border = if (picked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Text(
                                        text = "${m}月",
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        textAlign = TextAlign.Center,
                                        fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                        color = if (picked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMonthPicker = false }) { Text("关闭") } },
        )
    }

    if (confirmingEmptyBackup) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmingEmptyBackup = false },
            title = { Text("本机暂无业务数据", fontWeight = FontWeight.Bold) },
            text = {
                Text("当前本机还没有记事、记账或收藏记录，但云端已有历史备份。继续上传空备份会占用 1 个历史名额，建议先从下方列表恢复历史备份。确认仍要备份吗？")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmingEmptyBackup = false
                        runAction {
                            repository.backupNow("MANUAL")
                            reloadBackups()
                            message = "立即备份完成"
                        }
                    },
                ) { Text("仍要备份") }
            },
            dismissButton = { TextButton(onClick = { confirmingEmptyBackup = false }) { Text("取消") } },
        )
    }

    restoring?.let { backup ->
        AlertDialog(
            onDismissRequest = { if (!busy) restoring = null },
            title = { Text("恢复这份云备份？", fontWeight = FontWeight.Bold) },
            text = { Text("恢复后，本机的出生资料、收藏、提醒、日历记事和账目会替换为这份备份中的内容。") },
            confirmButton = {
                Button(
                    onClick = {
                        runAction {
                            repository.restoreBackup(backup.id)
                            restoring = null
                            message = "恢复完成，数据完整性校验已通过"
                        }
                    },
                ) { Text("确认恢复") }
            },
            dismissButton = { TextButton(onClick = { restoring = null }) { Text("取消") } },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        // 1. Neo-Chinese Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回我的")
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "账号与云备份",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = "加密同步 · 自动保留最新 7 份快照",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (busy) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                )
            }
        }

        message?.let { text ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (messageIsError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (messageIsError) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Icon(
                            imageVector = if (messageIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                            contentDescription = null,
                            tint = if (messageIsError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = text,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (messageIsError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                        )
                    }
                }
            }
        }

        if (!state.isLoggedIn) {
            // Logged-out Hero Intro Banner
            item {
                CloudWelcomeBanner()
            }

            // Logged-out Segmented Login / Register Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(13.dp),
                    ) {
                        // Neo-Chinese Segmented Switcher (Login / Register)
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                AuthModeSegment(
                                    label = "登录",
                                    selected = !registerMode,
                                    onClick = { registerMode = false },
                                    modifier = Modifier.weight(1f),
                                )
                                AuthModeSegment(
                                    label = "注册",
                                    selected = registerMode,
                                    onClick = { registerMode = true },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        )

                        OutlinedTextField(
                            value = account,
                            onValueChange = { account = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("账号") },
                            leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null, modifier = Modifier.size(19.dp)) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            singleLine = true,
                        )

                        if (registerMode) {
                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("称呼（选填）") },
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                singleLine = true,
                            )

                            // 性别（必填）
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "性别（必填）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    BaziGender.entries.forEach { option ->
                                        val selected = genderName == option.name
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { genderName = option.name },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                        ) {
                                            Text(
                                                text = option.displayName,
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                textAlign = TextAlign.Center,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }

                            // 出生年月（必填）
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "出生年月（必填 · 公历）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = birthYearText,
                                        onValueChange = { birthYearText = it.filter(Char::isDigit).take(4) },
                                        modifier = Modifier.weight(1.15f),
                                        label = { Text("出生年份") },
                                        placeholder = { Text("例如 1990") },
                                        leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        singleLine = true,
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .height(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showMonthPicker = true },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (birthMonth in 1..12) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (birthMonth in 1..12) "${birthMonth}月" else "选择月份",
                                                fontWeight = if (birthMonth in 1..12) FontWeight.Bold else FontWeight.Normal,
                                                color = if (birthMonth in 1..12) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "用于匹配个人黄历与统计服务，注册后可随时补充详细日期与时辰",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            // 职业（必填）
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "职业（必填）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    REGISTER_OCCUPATIONS.forEach { item ->
                                        val picked = occupation == item
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { occupation = item },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                width = if (picked) 1.5.dp else 1.dp,
                                                color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                        ) {
                                            Text(
                                                text = item,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                                color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }

                            // 兴趣爱好（必填，多选）
                            val selectedHobbies = remember(selectedHobbiesCsv) {
                                selectedHobbiesCsv.split("|").filter { it.isNotBlank() }.toSet()
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "兴趣爱好（必填 · 可多选）",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    REGISTER_HOBBIES.forEach { item ->
                                        val picked = item in selectedHobbies
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    val next = if (picked) {
                                                        selectedHobbies - item
                                                    } else if (selectedHobbies.size < 5) {
                                                        selectedHobbies + item
                                                    } else {
                                                        selectedHobbies
                                                    }
                                                    selectedHobbiesCsv = next.joinToString("|")
                                                },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (picked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                width = if (picked) 1.5.dp else 1.dp,
                                                color = if (picked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                        ) {
                                            Text(
                                                text = item,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                                                color = if (picked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (registerMode) "密码（至少12位）" else "密码") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(19.dp)) },
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            singleLine = true,
                        )

                        if (registerMode) {
                            OutlinedTextField(
                                value = passwordAgain,
                                onValueChange = { passwordAgain = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("再次输入密码") },
                                leadingIcon = { Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(19.dp)) },
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                singleLine = true,
                            )
                        }

                        Button(
                            onClick = {
                                val parsedGender = BaziGender.entries.firstOrNull { it.name == genderName }
                                val parsedYear = birthYearText.toIntOrNull()
                                val maxYear = LocalDate.now().year
                                val hobbiesList = selectedHobbiesCsv.split("|").filter { it.isNotBlank() }
                                if (account.isBlank() || password.isBlank()) {
                                    message = "请输入账号和密码"
                                    messageIsError = true
                                } else if (registerMode && parsedGender == null) {
                                    message = "请选择性别"
                                    messageIsError = true
                                } else if (registerMode && (parsedYear == null || parsedYear !in 1920..maxYear)) {
                                    message = "请填写有效的出生年份"
                                    messageIsError = true
                                } else if (registerMode && birthMonth !in 1..12) {
                                    message = "请选择出生月份"
                                    messageIsError = true
                                } else if (registerMode && occupation.isBlank()) {
                                    message = "请选择您的职业"
                                    messageIsError = true
                                } else if (registerMode && hobbiesList.isEmpty()) {
                                    message = "请至少选择一项兴趣爱好"
                                    messageIsError = true
                                } else if (registerMode && password.length < 12) {
                                    message = "注册密码至少需要12位"
                                    messageIsError = true
                                } else if (registerMode && password != passwordAgain) {
                                    message = "两次输入的密码不一致"
                                    messageIsError = true
                                } else {
                                    runAction {
                                        if (registerMode) {
                                            repository.register(
                                                account = account,
                                                password = password,
                                                displayName = displayName,
                                                gender = parsedGender,
                                                birthYear = parsedYear,
                                                birthMonth = birthMonth,
                                                occupation = occupation,
                                                hobbies = hobbiesList,
                                            )
                                            repository.backupNow("MANUAL")
                                            reloadBackups()
                                            reloadDevices()
                                            password = ""
                                            passwordAgain = ""
                                            message = "注册成功，首份云备份已完成"
                                        } else {
                                            repository.login(account, password)
                                            val latestBackups = repository.listBackups()
                                            backups = latestBackups
                                            reloadDevices()
                                            password = ""
                                            passwordAgain = ""
                                            if (!repository.hasMeaningfulLocalData() && latestBackups.isNotEmpty()) {
                                                restoring = latestBackups.firstOrNull { it.byteSize > 1024L } ?: latestBackups.first()
                                                message = "登录成功！检测到云端已有历史备份，可直接恢复到本机"
                                            } else {
                                                message = "登录成功，已同步云端备份列表"
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            enabled = !busy,
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (registerMode) "注册并备份" else "登录账号",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        } else {
            // 1. Logged-in Palace Vermilion Cloud Vault Hero Card
            item {
                CloudVaultHeroCard(
                    userTitle = state.user?.displayName?.ifBlank { state.user?.account.orEmpty() }.orEmpty(),
                    accountName = state.user?.account.orEmpty(),
                    snapshotCount = backups.size,
                    maxSnapshots = BackendRepository.MAX_CLOUD_BACKUPS,
                    lastBackupText = state.lastBackupAt?.replace('T', ' ')?.take(16) ?: "暂无",
                    busy = busy,
                    onBackupNow = {
                        if (!repository.hasMeaningfulLocalData() && backups.any { it.byteSize > 1024L }) {
                            confirmingEmptyBackup = true
                        } else {
                            runAction {
                                repository.backupNow("MANUAL")
                                reloadBackups()
                                message = "立即备份完成"
                            }
                        }
                    },
                    onRefresh = {
                        runAction {
                            reloadBackups()
                            reloadDevices()
                            message = "备份列表已刷新"
                        }
                    },
                )
            }

            // 2. Latest 7 Backups Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "最新 7 份云备份",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "${backups.size} / ${BackendRepository.MAX_CLOUD_BACKUPS}",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = "超出自动覆盖旧快照",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            if (backups.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudQueue,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = "云端还没有备份。",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(backups, key = { _, item -> item.id }) { index, backup ->
                    CloudBackupItemCard(
                        backup = backup,
                        isLatest = index == 0,
                        busy = busy,
                        onRestore = { restoring = backup },
                        onDelete = {
                            runAction {
                                repository.deleteBackup(backup.id)
                                reloadBackups()
                                message = "云端备份已删除"
                            }
                        },
                    )
                }
            }

            // 3. Signed-in Devices Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "登录设备",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (devices.isNotEmpty()) {
                        Text(
                            text = "${devices.size} 台",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (devices.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "暂时没有设备记录。",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            } else {
                items(devices, key = { "device:${it.id}" }) { device ->
                    CloudDeviceItemCard(
                        device = device,
                        busy = busy,
                        onRemove = {
                            runAction {
                                repository.removeDevice(device.id)
                                reloadDevices()
                                message = "设备已移除"
                            }
                        },
                    )
                }
            }

            // 4. Account Security & Session Management Card
            item {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "账号安全管理",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 0.5.dp,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SecurityActionRow(
                                icon = Icons.Outlined.Key,
                                iconTint = MaterialTheme.colorScheme.primary,
                                title = "修改密码",
                                subtitle = "更新云端登录密码",
                                enabled = !busy,
                                onClick = { accountAction = AccountAction.CHANGE_PASSWORD },
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 54.dp, end = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            SecurityActionRow(
                                icon = Icons.AutoMirrored.Outlined.Logout,
                                iconTint = MaterialTheme.colorScheme.secondary,
                                title = "退出登录",
                                subtitle = "保留本机数据，暂停自动云同步",
                                enabled = !busy,
                                onClick = {
                                    runAction {
                                        repository.logout()
                                        message = "已退出云端账号"
                                    }
                                },
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 54.dp, end = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            SecurityActionRow(
                                icon = Icons.Outlined.PersonOff,
                                iconTint = MaterialTheme.colorScheme.error,
                                title = "注销账号",
                                subtitle = "永久清除云端账号与全部快照",
                                titleColor = MaterialTheme.colorScheme.error,
                                enabled = !busy,
                                onClick = { accountAction = AccountAction.DELETE_ACCOUNT },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudWelcomeBanner() {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF72241D), Color(0xFF963228), Color(0xFFAD4335)),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFFE5BE86).copy(alpha = 0.42f)),
        shadowElevation = 2.dp,
        color = Color(0xFF832A22),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 22.dp, y = (-20).dp)
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE5B8).copy(alpha = 0.08f)),
            )
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE5B8).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFFFFE5B8).copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = Color(0xFFFFE6B5),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "黄历云账号",
                            color = Color(0xFFFFFBF2),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "排盘档案、日程记事与收支台账跨机加密备份",
                            color = Color(0xFFFFDFAD),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("SHA-256 完整性校验", "保留最新 7 份快照", "换机一键恢复").forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = tag,
                                color = Color(0xFFFFF3DC),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
        )
    }
}

@Composable
private fun CloudVaultHeroCard(
    userTitle: String,
    accountName: String,
    snapshotCount: Int,
    maxSnapshots: Int,
    lastBackupText: String,
    busy: Boolean,
    onBackupNow: () -> Unit,
    onRefresh: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF72241D), Color(0xFF963228), Color(0xFFAD4335)),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFFE5BE86).copy(alpha = 0.42f)),
        shadowElevation = 2.dp,
        color = Color(0xFF832A22),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-22).dp)
                    .size(98.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE5B8).copy(alpha = 0.08f)),
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE5B8).copy(alpha = 0.18f))
                            .border(1.2.dp, Color(0xFFFFE5B8).copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = Color(0xFFFFE6B5),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            androidx.compose.material3.Text(
                                text = userTitle,
                                color = Color(0xFFFFFBF2),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2E6F56),
                            ) {
                                Text(
                                    text = "自动同步",
                                    color = Color(0xFFE9FFF4),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = "账号：$accountName",
                            color = Color(0xFFFFDFAD),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // 2-Column Stat Strip inside Hero Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.15f),
                    border = BorderStroke(0.8.dp, Color(0xFFFFE5B8).copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 9.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "$snapshotCount / $maxSnapshots",
                                color = Color(0xFFFFFBF2),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                            Text(
                                text = "已存快照（最多7份）",
                                color = Color(0xFFFFE5B8),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color(0xFFFFE5B8).copy(alpha = 0.22f)),
                        )
                        Column(
                            modifier = Modifier.weight(1.3f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = lastBackupText,
                                color = Color(0xFFFFFBF2),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "最近备份时间",
                                color = Color(0xFFFFE5B8),
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Text(
                    text = "每24小时在联网且电量充足时自动加密备份，超过 7 份自动覆盖最早记录",
                    color = Color(0xFFFFDFAD).copy(alpha = 0.88f),
                    fontSize = 11.sp,
                )

                // Action Row: Primary Gold Backup Button + Secondary Refresh Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (busy) Color(0xFFFFE3B0).copy(alpha = 0.6f) else Color(0xFFFFE3B0),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !busy, onClick = onBackupNow),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudUpload,
                                contentDescription = null,
                                tint = Color(0xFF6B221B),
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "立即备份",
                                color = Color(0xFF6B221B),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFFFFE5B8).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !busy, onClick = onRefresh),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = Color(0xFFFFF6E5),
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "刷新",
                                color = Color(0xFFFFF6E5),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudBackupItemCard(
    backup: CloudBackup,
    isLatest: Boolean,
    busy: Boolean,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLatest) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        if (isLatest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    ),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLatest) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudDownload,
                        contentDescription = null,
                        tint = if (isLatest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(19.dp),
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(start = 11.dp, end = 8.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (isLatest) {
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "最新",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.5.dp),
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = if (backup.source == "AUTO") "自动备份" else "手动备份",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                            )
                        }
                        Text(
                            text = formatBytes(backup.byteSize),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(top = 1.5.dp),
                        )
                    }

                    Text(
                        text = backup.createdAt.replace('T', ' ').take(19),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = backup.deviceName.ifBlank { "当前设备" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !busy, onClick = onRestore),
                ) {
                    Text(
                        text = "恢复",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    )
                }

                IconButton(
                    onClick = onDelete,
                    enabled = !busy,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "删除云端备份",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CloudDeviceItemCard(
    device: CloudDevice,
    busy: Boolean,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Smartphone,
                    contentDescription = null,
                    tint = if (device.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(
                modifier = Modifier
                    .padding(start = 11.dp, end = 8.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = device.name,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (device.isCurrent) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Color(0xFFDDF3E5),
                        ) {
                            Text(
                                text = "本机",
                                color = Color(0xFF1F6E42),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "${device.platform} · v${device.appVersion.ifBlank { "未知" }} · ${device.lastActiveAt.replace('T', ' ').take(16)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!device.isCurrent) {
                TextButton(onClick = onRemove, enabled = !busy) {
                    Text("移除", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun SecurityActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(
            modifier = Modifier
                .padding(start = 11.dp, end = 8.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = title,
                color = titleColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(19.dp),
        )
    }
}

private enum class AccountAction { CHANGE_PASSWORD, DELETE_ACCOUNT }

private fun formatBytes(value: Long): String = when {
    value >= 1024 * 1024 -> "%.1f MB".format(Locale.US, value / 1024.0 / 1024.0)
    value >= 1024 -> "%.1f KB".format(Locale.US, value / 1024.0)
    else -> "$value B"
}

private val REGISTER_OCCUPATIONS = listOf(
    "企业职员",
    "个体经商",
    "自由职业",
    "专业技术",
    "公务员/事业",
    "教育/医疗",
    "在校学生",
    "全职家庭",
    "退休人员",
    "其他职业",
)

private val REGISTER_HOBBIES = listOf(
    "传统国学",
    "命理择吉",
    "养生保健",
    "理财记账",
    "旅行摄影",
    "美食烹饪",
    "阅读写作",
    "运动健身",
    "茶道园艺",
    "音乐影视",
    "其他爱好",
)
