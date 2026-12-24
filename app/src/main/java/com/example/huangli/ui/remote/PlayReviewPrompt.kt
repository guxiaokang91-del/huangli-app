package com.example.huangli.ui.remote

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.huangli.ui.i18n.I18nText as Text
import kotlin.random.Random

/**
 * Non-fixed (organic randomized) Google Play review prompt scheduling policy.
 * Only active on the Google Play flavor; never interrupts first launches or spams users.
 */
data class PlayReviewState(
    val firstSeenAtMs: Long = 0L,
    val launchCount: Int = 0,
    val nextLaunchTarget: Int = 0,
    val nextEarliestAtMs: Long = 0L,
    val promptCount: Int = 0,
    val completedOrOptOut: Boolean = false,
)

object PlayReviewPolicy {
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    const val MAX_LIFETIME_PROMPTS = 3

    fun recordLaunch(
        current: PlayReviewState,
        nowMs: Long,
        random: Random = Random.Default,
    ): PlayReviewState {
        val firstSeen = if (current.firstSeenAtMs > 0L) current.firstSeenAtMs else nowMs
        val launches = current.launchCount + 1
        val targetLaunch = if (current.nextLaunchTarget > 0) {
            current.nextLaunchTarget
        } else {
            // Non-fixed initial trigger: random 3..5 launches
            random.nextInt(3, 6)
        }
        val earliestMs = if (current.nextEarliestAtMs > 0L) {
            current.nextEarliestAtMs
        } else {
            // Wait at least 1..2 days since first install before asking
            firstSeen + random.nextInt(1, 3) * DAY_MS
        }
        return current.copy(
            firstSeenAtMs = firstSeen,
            launchCount = launches,
            nextLaunchTarget = targetLaunch,
            nextEarliestAtMs = earliestMs,
        )
    }

    fun shouldPrompt(
        state: PlayReviewState,
        nowMs: Long,
        isPlayChannel: Boolean,
    ): Boolean {
        if (!isPlayChannel) return false
        if (state.completedOrOptOut) return false
        if (state.promptCount >= MAX_LIFETIME_PROMPTS) return false
        if (state.launchCount < state.nextLaunchTarget) return false
        if (nowMs < state.nextEarliestAtMs) return false
        return true
    }

    fun randomShowDelayMs(random: Random = Random.Default): Long =
        random.nextLong(8_000L, 18_000L)

    fun onDeferred(
        state: PlayReviewState,
        nowMs: Long,
        random: Random = Random.Default,
    ): PlayReviewState {
        val nextCount = state.promptCount + 1
        val nextLaunch = state.launchCount + random.nextInt(5, 10)
        val nextTime = nowMs + random.nextInt(10, 22) * DAY_MS
        return state.copy(
            promptCount = nextCount,
            nextLaunchTarget = nextLaunch,
            nextEarliestAtMs = nextTime,
        )
    }

    fun onRatedOrOptOut(state: PlayReviewState): PlayReviewState =
        state.copy(
            promptCount = state.promptCount + 1,
            completedOrOptOut = true,
        )
}

object PlayReviewStore {
    private const val PREFS_NAME = "play_review_prompt"
    private const val KEY_FIRST_SEEN = "first_seen_at_ms"
    private const val KEY_LAUNCHES = "launch_count"
    private const val KEY_NEXT_LAUNCH = "next_launch_target"
    private const val KEY_NEXT_TIME = "next_earliest_at_ms"
    private const val KEY_PROMPT_COUNT = "prompt_count"
    private const val KEY_DONE = "completed_or_opt_out"

    fun load(context: Context): PlayReviewState {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PlayReviewState(
            firstSeenAtMs = p.getLong(KEY_FIRST_SEEN, 0L),
            launchCount = p.getInt(KEY_LAUNCHES, 0),
            nextLaunchTarget = p.getInt(KEY_NEXT_LAUNCH, 0),
            nextEarliestAtMs = p.getLong(KEY_NEXT_TIME, 0L),
            promptCount = p.getInt(KEY_PROMPT_COUNT, 0),
            completedOrOptOut = p.getBoolean(KEY_DONE, false),
        )
    }

    fun save(context: Context, state: PlayReviewState) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putLong(KEY_FIRST_SEEN, state.firstSeenAtMs)
            putInt(KEY_LAUNCHES, state.launchCount)
            putInt(KEY_NEXT_LAUNCH, state.nextLaunchTarget)
            putLong(KEY_NEXT_TIME, state.nextEarliestAtMs)
            putInt(KEY_PROMPT_COUNT, state.promptCount)
            putBoolean(KEY_DONE, state.completedOrOptOut)
        }
    }

    fun openGooglePlayListing(context: Context) {
        val pkg = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }
}

@Composable
fun PlayReviewPromptDialog(
    onRateNow: () -> Unit,
    onLater: () -> Unit,
    onNever: () -> Unit,
) {
    val context = LocalContext.current
    val starGold = Color(0xFFE09F1F)
    AlertDialog(
        onDismissRequest = onLater,
        icon = {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = starGold.copy(alpha = 0.14f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = starGold,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        },
        title = {
            Text(
                text = "喜欢每日黄历吗？",
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "我们坚持纯净无广告、本地历法离线秒开。如果每日黄历对您的生活有帮助，欢迎前往 Google Play 给我们点个五星好评，您的鼓励是我们持续打磨的最大动力！",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 21.sp,
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Button(
                    onClick = {
                        onRateNow()
                        PlayReviewStore.openGooglePlayListing(context)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("去 Google Play 评分", fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(onClick = onNever) {
                        Text(
                            text = "不再提示",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                        )
                    }
                    TextButton(onClick = onLater) {
                        Text(
                            text = "稍后再说",
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        },
        dismissButton = {},
    )
}
