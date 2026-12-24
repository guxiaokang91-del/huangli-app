package com.example.huangli.ui.remote

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.huangli.data.AppContainer
import com.example.huangli.ui.i18n.AppLocalization
import com.example.huangli.ui.i18n.I18nText as Text
import com.example.huangli.ui.i18n.resolveAuto
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.huangli.data.remote.RemoteAd
import com.example.huangli.data.remote.RemoteAnnouncement
import com.example.huangli.data.remote.RemoteVersion
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun UpdatePrompt(
    version: RemoteVersion,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val canDirectInstall = remember(version.downloadUrl) {
        InAppApkUpdater.canDownloadDirectly(version.downloadUrl)
    }
    var downloading by remember { mutableStateOf(false) }
    var dlState by remember { mutableStateOf(UpdateDownloadProgress()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!version.mustUpdate && !downloading) onDismiss() },
        title = { Text(if (version.mustUpdate) "需要更新后继续使用" else "发现新版本 ${version.versionName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(version.releaseNotes.ifBlank { "修复已知问题并改善使用体验。" })
                if (version.mustUpdate) {
                    Text("这是必须安装的版本，更新完成后即可继续使用。", color = MaterialTheme.colorScheme.error)
                }
                if (downloading) {
                    if (dlState.applyingPatch) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("增量补丁下载完成，正在本地合成安装包…", style = MaterialTheme.typography.bodySmall)
                    } else if (dlState.totalBytes > 0L) {
                        val prog = (dlState.downloadedBytes.toFloat() / dlState.totalBytes.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { prog },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val pct = (prog * 100f).toInt().coerceIn(0, 100)
                        val dlMb = String.format(java.util.Locale.US, "%.1f", dlState.downloadedBytes / (1024f * 1024f))
                        val totMb = String.format(java.util.Locale.US, "%.1f", dlState.totalBytes / (1024f * 1024f))
                        val label = if (dlState.isIncrementalPatch && dlState.savedPercent > 0) {
                            "增量更新下载中：$pct%（$dlMb / $totMb MB，已省流 ${dlState.savedPercent}%）"
                        } else {
                            "正在应用内下载更新：$pct%（$dlMb / $totMb MB）"
                        }
                        Text(label, style = MaterialTheme.typography.bodySmall)
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("正在应用内下载更新…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                errorMsg?.let { err ->
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !downloading,
                onClick = {
                    if (canDirectInstall) {
                        downloading = true
                        errorMsg = null
                        dlState = UpdateDownloadProgress()
                        scope.launch {
                            val result = InAppApkUpdater.downloadAndInstall(
                                context = context,
                                downloadUrl = version.downloadUrl,
                                onProgress = { p -> dlState = p },
                            )
                            downloading = false
                            if (result.isFailure) {
                                errorMsg = "应用内下载失败，将为您打开外部链接下载"
                                openExternal(context, version.downloadUrl, "更新地址暂不可用")
                            }
                        }
                    } else {
                        openExternal(context, version.downloadUrl, "更新地址暂不可用")
                    }
                },
            ) {
                Text(if (downloading) "下载中…" else if (canDirectInstall) "立即更新" else "下载更新")
            }
        },
        dismissButton = if (version.mustUpdate || downloading) null else {
            { TextButton(onClick = onDismiss) { Text("稍后更新") } }
        },
    )
}

@Composable
fun InlineAnnouncementCard(
    announcement: RemoteAnnouncement,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(announcement.id, announcement.updatedAt) { mutableStateOf(false) }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = announcement.title.ifBlank { "公告" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (announcement.content.isNotBlank()) {
                    Text(
                        text = announcement.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "关闭公告",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun SplashAdvertisement(
    ad: RemoteAd,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var remaining by remember(ad.id) { mutableIntStateOf(ad.skipSeconds.coerceAtLeast(1)) }
    val bitmap by rememberRemoteBitmap(ad.imageUrl)
    LaunchedEffect(ad.id) {
        while (remaining > 0) {
            delay(1_000)
            remaining -= 1
        }
        onDismiss()
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF8F111A),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF7B0B13), Color(0xFFBD2528)))),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = requireNotNull(bitmap),
                    contentDescription = ad.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { openExternal(context, ad.targetUrl, "广告链接暂不可用") },
                    contentScale = ContentScale.Crop,
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8000000)))))
            }
            Text(
                text = "广告 · ${remaining}s",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 18.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.Black.copy(alpha = 0.48f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .clickable { openExternal(context, ad.targetUrl, "广告链接暂不可用") }
                    .padding(horizontal = 24.dp, vertical = 54.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                if (bitmap == null) Icon(Icons.Outlined.Campaign, null, tint = Color(0xFFFFD36A), modifier = Modifier.size(54.dp))
                Text(ad.title, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("点击查看详情", color = Color(0xFFFFDFA0))
            }
        }
    }
}

@Composable
fun FixedAdvertisement(
    ad: RemoteAd,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmap by rememberRemoteBitmap(ad.imageUrl)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable { openExternal(context, ad.targetUrl, "广告链接暂不可用") },
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = requireNotNull(bitmap),
                    contentDescription = null,
                    modifier = Modifier.size(width = 76.dp, height = 52.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Campaign, null, tint = MaterialTheme.colorScheme.primary) }
            }
            Column(Modifier.weight(1f)) {
                Text(ad.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(
                    ad.networkName?.let { "$it · 广告" } ?: "广告",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text("查看", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun rememberRemoteBitmap(url: String?) = produceState<ImageBitmap?>(initialValue = null, key1 = url) {
    value = if (url.isNullOrBlank()) null else withContext(Dispatchers.IO) { downloadBitmap(url) }
}

private fun downloadBitmap(rawUrl: String): ImageBitmap? = runCatching {
    if (rawUrl.toUri().scheme?.lowercase() != "https") return null
    val connection = URL(rawUrl).openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 8_000
        connection.readTimeout = 12_000
        connection.instanceFollowRedirects = true
        if (connection.responseCode !in 200..299) return null
        val declaredLength = connection.contentLengthLong
        if (declaredLength > MAX_IMAGE_BYTES) return null
        val output = ByteArrayOutputStream()
        connection.inputStream.use { input ->
            val buffer = ByteArray(8_192)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_IMAGE_BYTES) return null
                output.write(buffer, 0, read)
            }
        }
        BitmapFactory.decodeByteArray(output.toByteArray(), 0, output.size())?.asImageBitmap()
    } finally {
        connection.disconnect()
    }
}.getOrNull()

private fun openExternal(context: Context, url: String?, emptyMessage: String) {
    val lang = AppContainer.personalizationRepository(context).state.value.language.resolveAuto()
    val uri = url?.toUri()
    if (url.isNullOrBlank() || uri?.scheme?.lowercase() != "https") {
        Toast.makeText(context, AppLocalization.localize(emptyMessage, lang), Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { Toast.makeText(context, AppLocalization.localize("无法打开链接", lang), Toast.LENGTH_SHORT).show() }
}

private const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L
