package com.kodequest.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.kodequest.app.audio.GameAudio
import com.kodequest.app.audio.NoAudio
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.I18n
import com.kodequest.app.data.Lang
import com.kodequest.app.data.ProgressStore
import com.kodequest.app.data.tr
import com.kodequest.app.ui.pixel.Pal
import com.kodequest.app.ui.pixel.PixelImage
import com.kodequest.app.ui.pixel.Sprites
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.key
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind
import com.kodequest.app.platform.PlatformBackHandler
import com.kodequest.app.ui.screens.AboutScreen
import com.kodequest.app.ui.kingdom.BattleScreen
import com.kodequest.app.ui.kingdom.KingdomScreen
import com.kodequest.app.ui.screens.ChallengeScreen
import com.kodequest.app.ui.screens.HomeScreen
import com.kodequest.app.ui.screens.LabScreen
import com.kodequest.app.ui.screens.LabsScreen
import com.kodequest.app.ui.screens.LessonScreen
import com.kodequest.app.ui.screens.ProfileScreen
import com.kodequest.app.ui.screens.TrackScreen
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.KodeQuestTheme
import kotlinx.coroutines.delay

/** Rute sederhana berbasis string supaya mudah disimpan di rememberSaveable. */
sealed interface Route {
    val key: String
    data object Home : Route { override val key = "home" }
    data object Labs : Route { override val key = "labs" }
    data object Kingdom : Route { override val key = "kingdom" }
    data object Battle : Route { override val key = "battle" }
    data object Profile : Route { override val key = "profile" }
    data object About : Route { override val key = "about" }
    data class TrackR(val id: TrackId) : Route { override val key = "track/${id.name}" }
    data class LessonR(val id: String) : Route { override val key = "lesson/$id" }
    data class ChallengeR(val id: String) : Route { override val key = "challenge/$id" }
    data class LabR(val kind: VisualKind) : Route { override val key = "lab/${kind.name}" }

    companion object {
        fun parse(key: String): Route {
            val arg = key.substringAfter('/', "")
            return when (key.substringBefore('/')) {
                "labs" -> Labs
                "kingdom" -> Kingdom
                "battle" -> Battle
                "profile" -> Profile
                "about" -> About
                "track" -> TrackR(TrackId.valueOf(arg))
                "lesson" -> LessonR(arg)
                "challenge" -> ChallengeR(arg)
                "lab" -> LabR(VisualKind.valueOf(arg))
                else -> Home
            }
        }
    }
}

class Navigator(initial: List<String>) {
    var stack by mutableStateOf(initial)
        private set
    var forward by mutableStateOf(true)
        private set
    val current: Route get() = Route.parse(stack.last())

    fun push(r: Route) { forward = true; stack = stack + r.key }
    fun replace(r: Route) { forward = true; stack = stack.dropLast(1) + r.key }
    fun pop(): Boolean { if (stack.size <= 1) return false; forward = false; stack = stack.dropLast(1); return true }
    fun switchTab(r: Route) { forward = true; stack = listOf(r.key) }
}

private val tabs get() = listOf(
    Triple(Route.Home, tr("Beranda", "Home"), Sprites.ICON_HOME),
    Triple(Route.Kingdom, tr("Kerajaan", "Kingdom"), Sprites.ICON_CASTLE),
    Triple(Route.Labs, "Lab", Sprites.ICON_POTION),
    Triple(Route.Profile, tr("Prestasi", "Progress"), Sprites.ICON_CROWN),
    Triple(Route.About, tr("Sumber", "Sources"), Sprites.ICON_SCROLL),
)

/** Audio game yang bisa diakses dari layar mana pun. */
val LocalGameAudio = staticCompositionLocalOf<GameAudio> { NoAudio }

@Composable
fun KodeQuestApp(store: ProgressStore, audio: GameAudio = NoAudio, startRoute: String? = null, startLang: String? = null) {
    KodeQuestTheme {
      CompositionLocalProvider(LocalGameAudio provides audio) {
        val scope = rememberCoroutineScope()
        val controller = remember(store) { AppController(store, scope) }
        val settings by controller.progress.collectAsState()
        LaunchedEffect(startLang) { Lang.fromCode(startLang)?.let { controller.setLanguage(it) } }
        LaunchedEffect(settings.soundOn, settings.musicOn) { audio.setEnabled(settings.soundOn, settings.musicOn) }
        val lang = Lang.fromCode(settings.language) ?: deviceLang()
        I18n.lang = lang
      key(lang) {
        var savedStack by rememberSaveable {
            mutableStateOf(listOfNotNull(Route.Home.key, startRoute?.takeIf { it.isNotBlank() && it != Route.Home.key }))
        }
        val nav = remember { Navigator(savedStack) }
        LaunchedEffect(nav.stack) { savedStack = nav.stack }
        PlatformBackHandler(enabled = nav.stack.size > 1) { nav.pop() }

        val current = nav.current
        val isTab = tabs.any { it.first == current }

        Box(Modifier.fillMaxSize().background(KQ.Bg)) {
            Scaffold(
                containerColor = KQ.Bg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (isTab) BottomBar(current) { nav.switchTab(it) }
                },
            ) { padding ->
                AnimatedContent(
                    targetState = nav.stack.last(),
                    transitionSpec = {
                        if (nav.forward) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 6 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 6 } + fadeOut())
                        }
                    },
                    label = "nav",
                    modifier = Modifier.padding(padding),
                ) { key ->
                    when (val r = Route.parse(key)) {
                        Route.Home -> HomeScreen(
                            controller,
                            onOpenTrack = { nav.push(Route.TrackR(it)) },
                            onOpenLesson = { nav.push(Route.LessonR(it)) },
                            onOpenLab = { nav.push(Route.LabR(it)) },
                            onOpenKingdom = { nav.switchTab(Route.Kingdom) },
                        )
                        Route.Kingdom -> KingdomScreen(controller, onBattle = { nav.push(Route.Battle) })
                        Route.Battle -> BattleScreen(controller, onExit = { nav.pop() })
                        Route.Labs -> LabsScreen(controller) { nav.push(Route.LabR(it)) }
                        Route.Profile -> ProfileScreen(controller)
                        Route.About -> AboutScreen()
                        is Route.TrackR -> TrackScreen(controller, r.id, onBack = { nav.pop() }, onOpenLesson = { nav.push(Route.LessonR(it)) })
                        is Route.LessonR -> LessonScreen(
                            controller, r.id,
                            onBack = { nav.pop() },
                            onStartChallenge = { nav.push(Route.ChallengeR(r.id)) },
                            onOpenLab = { nav.push(Route.LabR(it)) },
                        )
                        is Route.ChallengeR -> ChallengeScreen(
                            controller, r.id,
                            onExit = { nav.pop() },
                            onNextLesson = { next -> nav.pop(); nav.replace(Route.LessonR(next)) },
                        )
                        is Route.LabR -> LabScreen(controller, r.kind, onBack = { nav.pop() })
                    }
                }
            }
            EventToasts(controller, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp))
        }
      }
      }
    }
}

/** Indonesian if the phone is set to Indonesian, English otherwise. */
private fun deviceLang(): Lang =
    if (java.util.Locale.getDefault().language in setOf("in", "id")) Lang.ID else Lang.EN

@Composable
private fun BottomBar(current: Route, onSelect: (Route) -> Unit) {
    NavigationBar(containerColor = KQ.Surface, tonalElevation = 0.dp) {
        tabs.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = current == route,
                onClick = { onSelect(route) },
                icon = { PixelImage(icon, Modifier.semantics { contentDescription = label }, pixel = 2.dp) },
                label = { Text(label, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Clip, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = KQ.Bg,
                    indicatorColor = Pal.c('n'),
                    selectedTextColor = Pal.c('y'),
                    unselectedIconColor = KQ.TextDim,
                    unselectedTextColor = KQ.TextDim,
                ),
            )
        }
    }
}

@Composable
private fun EventToasts(controller: AppController, modifier: Modifier) {
    var visible by remember { mutableStateOf<GameEvent?>(null) }
    LaunchedEffect(controller) {
        controller.events.collect { e ->
            visible = e
            delay(if (e is GameEvent.BadgeUnlocked) 3200 else 1800)
            visible = null
            delay(250)
        }
    }
    AnimatedVisibility(
        visible = visible != null,
        modifier = modifier,
        enter = slideInVertically { -it * 2 } + fadeIn(),
        exit = slideOutVertically { -it * 2 } + fadeOut(),
    ) {
        val e = visible
        val (icon, title, subtitle, color) = when (e) {
            is GameEvent.BadgeUnlocked -> Quad(e.badge.icon, tr("Badge terbuka: ", "Badge unlocked: ") + e.badge.title, e.badge.description, KQ.Gold)
            is GameEvent.XpGained -> Quad("⚡", "+${e.amount} XP", e.reason, KQ.Neon)
            is GameEvent.Info -> Quad(e.icon, e.title, e.subtitle, KQ.Cyan)
            null -> Quad("", "", "", KQ.Neon)
        }
        Row(
            Modifier
                .background(KQ.SurfaceHigh, RoundedCornerShape(18.dp))
                .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(icon, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KQ.TextDim)
            }
        }
    }
}

private data class Quad(val a: String, val b: String, val c: String, val d: androidx.compose.ui.graphics.Color)

