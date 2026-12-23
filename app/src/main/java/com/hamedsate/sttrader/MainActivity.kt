package com.hamedsate.sttrader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.Locale
import kotlin.math.abs

internal val Navy = Color(0xFF102B50)
internal val Green = Color(0xFF08A66A)
internal val GreenDark = Color(0xFF078653)
internal val CanvasBg = Color(0xFFF4F6F9)
internal val Muted = Color(0xFF8793A3)
internal val Ink = Color(0xFF18283D)
internal val SoftGreen = Color(0xFFE9F7F0)
internal val SoftBlue = Color(0xFFEEF3FA)
internal val White = Color.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyImmersiveMode()
        setContent { STTraderApp() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode()
    }

    @Suppress("DEPRECATION")
    private fun applyImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

private enum class TraderTab(val label: String) {
    HOME("Home"), MARKETS("Markets"), TOOLS("Tools"), JOURNAL("Journal"), ACCOUNT("Account")
}

private enum class AccountState { RESTORING, SIGNED_OUT, AUTHENTICATED, GUEST }
private enum class AppDestination { WELCOME, RESTORING, AUTHENTICATION, ACCOUNT_APP, GUEST_APP }

@Composable
private fun STTraderApp() {
    var started by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(TraderTab.HOME) }
    var accountState by remember { mutableStateOf(AccountState.RESTORING) }
    var accountLabel by remember { mutableStateOf("Signed-in account") }
    var showExitDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        accountState = if (SupabaseAuthRepository.restoreSession()) {
            AccountState.AUTHENTICATED
        } else {
            AccountState.SIGNED_OUT
        }
    }

    val destination = when {
        !started -> AppDestination.WELCOME
        accountState == AccountState.RESTORING -> AppDestination.RESTORING
        accountState == AccountState.SIGNED_OUT -> AppDestination.AUTHENTICATION
        accountState == AccountState.GUEST -> AppDestination.GUEST_APP
        else -> AppDestination.ACCOUNT_APP
    }

    val goBack = {
        if (selectedTab != TraderTab.HOME) selectedTab = TraderTab.HOME
        else showExitDialog = true
    }

    BackHandler {
        if (showExitDialog) {
            showExitDialog = false
        } else if (!started) {
            showExitDialog = true
        } else {
            when (accountState) {
                AccountState.RESTORING -> showExitDialog = true
                AccountState.SIGNED_OUT -> started = false
                AccountState.AUTHENTICATED, AccountState.GUEST -> goBack()
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = White,
            secondary = Navy,
            background = CanvasBg,
            surface = White,
            onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = CanvasBg) {
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(420)) { it / 12 }) togetherWith
                        (fadeOut(tween(260)) + slideOutHorizontally(tween(260)) { -it / 16 })
                },
                label = "root_destination_transition"
            ) { screen ->
                when (screen) {
                    AppDestination.WELCOME -> WelcomeScreen(onStart = { started = true })
                    AppDestination.RESTORING -> AuthLoadingScreen()
                    AppDestination.AUTHENTICATION -> AuthenticationScreen(
                        onBack = { started = false },
                        onAuthenticated = { identifier ->
                            accountLabel = identifier
                            accountState = AccountState.AUTHENTICATED
                            selectedTab = TraderTab.HOME
                        },
                        onGuest = {
                            accountLabel = "Guest session"
                            accountState = AccountState.GUEST
                            selectedTab = TraderTab.HOME
                        }
                    )
                    AppDestination.ACCOUNT_APP, AppDestination.GUEST_APP -> AppShell(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it },
                        onBack = goBack,
                        isGuest = accountState == AccountState.GUEST,
                        accountLabel = accountLabel,
                        onAccountAction = {
                            if (accountState == AccountState.AUTHENTICATED) {
                                scope.launch { runCatching { SupabaseAuthRepository.signOut() } }
                            }
                            accountState = AccountState.SIGNED_OUT
                            accountLabel = ""
                            selectedTab = TraderTab.HOME
                        }
                    )
                }
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = { Text("Leave ST Trader?", color = Navy, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to close the app?", color = Muted) },
                confirmButton = {
                    TextButton(onClick = {
                        showExitDialog = false
                        (context as? ComponentActivity)?.finish()
                    }) {
                        Text("Exit", color = GreenDark, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("Stay", color = Muted)
                    }
                },
                containerColor = White,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Composable
private fun AuthLoadingScreen() {
    Box(Modifier.fillMaxSize().background(CanvasBg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Green)
            Spacer(Modifier.height(12.dp))
            Text("Restoring your account…", color = Navy, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun WelcomeScreen(onStart: () -> Unit) {
    var reveal by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { reveal = true }
    val logoScale by animateFloatAsState(
        targetValue = if (reveal) 1f else 0.78f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 90f),
        label = "logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (reveal) 1f else 0f,
        animationSpec = tween(850, easing = FastOutSlowInEasing),
        label = "logo_fade"
    )

    Box(
        modifier = Modifier.fillMaxSize().background(CanvasBg).padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.st_trader_logo),
                contentDescription = "ST Trader logo",
                modifier = Modifier.size(170.dp).scale(logoScale).alpha(logoAlpha)
            )
            Spacer(Modifier.height(24.dp))
            AnimatedVisibility(visible = reveal, enter = fadeIn(tween(650, delayMillis = 180))) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Welcome to", fontSize = 19.sp, color = Muted, fontWeight = FontWeight.Medium)
                    Text("ST Trader", fontSize = 36.sp, color = Navy, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "Your smarter trading companion.",
                        color = Muted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(34.dp))
            AnimatedVisibility(visible = reveal, enter = fadeIn(tween(700, delayMillis = 320))) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Default.TrendingUp, contentDescription = null)
                }
            }
        }

        Text(
            "Created by Hamed Sate",
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp)
        )
    }
}

@Composable
private fun AppShell(
    selectedTab: TraderTab,
    onTabSelected: (TraderTab) -> Unit,
    onBack: () -> Unit,
    isGuest: Boolean,
    accountLabel: String,
    onAccountAction: () -> Unit
) {
    var openedInstrument by remember { mutableStateOf<MarketInstrument?>(null) }
    val context = LocalContext.current
    val watchlistPrefs = remember(context) {
        context.getSharedPreferences("st_trader_preferences", android.content.Context.MODE_PRIVATE)
    }
    var watchlist by remember {
        mutableStateOf(watchlistPrefs.getStringSet("watchlist_symbols", emptySet()).orEmpty().toSet())
    }
    val toggleWatchlist: (String) -> Unit = { symbol ->
        val updated = watchlist.toMutableSet().apply {
            if (contains(symbol)) remove(symbol) else add(symbol)
        }.toSet()
        watchlist = updated
        watchlistPrefs.edit().putStringSet("watchlist_symbols", updated).apply()
    }

    BackHandler(enabled = openedInstrument != null) {
        openedInstrument = null
    }

    Column(Modifier.fillMaxSize().background(CanvasBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (openedInstrument != null) openedInstrument = null else onBack()
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Navy)
            }
            Column(Modifier.weight(1f)) {
                Text("ST Trader", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(openedInstrument?.symbol ?: selectedTab.label, color = Muted, fontSize = 11.sp)
            }
            Surface(color = if (isGuest) SoftBlue else SoftGreen, shape = CircleShape) {
                Text(
                    if (isGuest) "GUEST" else "ACCOUNT",
                    color = if (isGuest) Navy else GreenDark,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }
        }

        AnimatedContent(
            targetState = openedInstrument to selectedTab,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 16 }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 20 })
            },
            label = "screen_transition"
        ) { screen ->
            val instrument = screen.first
            val tab = screen.second
            if (instrument != null) {
                MarketDetailScreen(
                    instrument = instrument,
                    isWatchlisted = instrument.symbol in watchlist,
                    onToggleWatchlist = { toggleWatchlist(instrument.symbol) },
                    onBack = { openedInstrument = null }
                )
            } else {
                when (tab) {
                    TraderTab.HOME -> HomeScreen(
                        watchlistSymbols = watchlist,
                        onOpenMarkets = { onTabSelected(TraderTab.MARKETS) },
                        onInstrumentSelected = { openedInstrument = it }
                    )
                    TraderTab.MARKETS -> MarketsScreen(
                        onInstrumentSelected = { openedInstrument = it }
                    )
                    TraderTab.TOOLS -> ToolsScreen()
                    TraderTab.JOURNAL -> JournalScreen()
                    TraderTab.ACCOUNT -> AccountScreen(
                        isGuest = isGuest,
                        accountLabel = accountLabel,
                        onAccountAction = onAccountAction
                    )
                }
            }
        }

        NavigationBar(containerColor = White, tonalElevation = 0.dp) {
            NavigationBarItem(
                selected = selectedTab == TraderTab.HOME,
                onClick = { onTabSelected(TraderTab.HOME) },
                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                label = { Text("Home") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenDark, indicatorColor = SoftGreen)
            )
            NavigationBarItem(
                selected = selectedTab == TraderTab.MARKETS,
                onClick = { onTabSelected(TraderTab.MARKETS) },
                icon = { Icon(Icons.Default.ShowChart, contentDescription = null) },
                label = { Text("Markets") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenDark, indicatorColor = SoftGreen)
            )
            NavigationBarItem(
                selected = selectedTab == TraderTab.TOOLS,
                onClick = { onTabSelected(TraderTab.TOOLS) },
                icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                label = { Text("Tools") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenDark, indicatorColor = SoftGreen)
            )
            NavigationBarItem(
                selected = selectedTab == TraderTab.JOURNAL,
                onClick = { onTabSelected(TraderTab.JOURNAL) },
                icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                label = { Text("Journal") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenDark, indicatorColor = SoftGreen)
            )
            NavigationBarItem(
                selected = selectedTab == TraderTab.ACCOUNT,
                onClick = { onTabSelected(TraderTab.ACCOUNT) },
                icon = { Icon(Icons.Default.Person, contentDescription = null) },
                label = { Text("Account") },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = GreenDark, indicatorColor = SoftGreen)
            )
        }
    }
}

@Composable
private fun HomeScreen(
    watchlistSymbols: Set<String>,
    onOpenMarkets: () -> Unit,
    onInstrumentSelected: (MarketInstrument) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("Market overview", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("A clear view of the markets you follow.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(17.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(Modifier.fillMaxWidth().padding(19.dp)) {
                Text("WATCHLIST SNAPSHOT", color = Color(0xFFB6C5D8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(9.dp))
                Text("Markets at a glance", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Demo preview · Prices are not live", color = Color(0xFFD4DEEA), fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                MiniChart(Modifier.fillMaxWidth().height(104.dp), lineColor = Color(0xFF55D8A2))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Explore markets", color = Color(0xFFBFEED8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFFBFEED8), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onOpenMarkets) {
                        Text("Open", color = White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(17.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("My watchlist", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("${watchlistSymbols.size} SAVED", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        if (watchlistSymbols.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("Your watchlist is empty", color = Navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Open a market and tap the star to save it here. Your list stays on this device.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    TextButton(onClick = onOpenMarkets) { Text("Explore markets", color = GreenDark) }
                }
            }
        } else {
            watchlistSymbols.sorted().forEach { symbol ->
                val savedInstrument = DemoMarkets.find(symbol)
                MarketRow(
                    savedInstrument.symbol,
                    savedInstrument.name,
                    String.format(Locale.US, "%,.2f", savedInstrument.price),
                    (if (savedInstrument.change >= 0) "+" else "") + String.format(Locale.US, "%.2f%%", savedInstrument.change)
                ) { onInstrumentSelected(savedInstrument) }
            }
        }
        Spacer(Modifier.height(17.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Popular markets", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("DEMO DATA", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(9.dp))
        MarketRow("BTC", "Bitcoin", "$67,420", "+2.40%") { onInstrumentSelected(DemoMarkets.find("BTC")) }
        MarketRow("ETH", "Ethereum", "$3,520", "+1.15%") { onInstrumentSelected(DemoMarkets.find("ETH")) }
        MarketRow("EUR/USD", "Forex", "1.0842", "-0.28%") { onInstrumentSelected(DemoMarkets.find("EUR/USD")) }
        MarketRow("XAU/USD", "Gold", "2,345.60", "+0.62%") { onInstrumentSelected(DemoMarkets.find("XAU/USD")) }
        Spacer(Modifier.height(18.dp))
        Text(
            "Demo values are for layout preview only. Connect a market-data provider before using prices in trading decisions.",
            color = Muted,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun MarketsScreen(onInstrumentSelected: (MarketInstrument) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(8.dp))
        Text("Explore markets", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Track instruments from different asset classes.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(13.dp))
        Surface(color = SoftBlue, shape = RoundedCornerShape(12.dp)) {
            Text(
                "DEMO SNAPSHOT · NOT LIVE MARKET DATA",
                color = Navy,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text("Crypto", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        MarketRow("BTC", "Bitcoin", "$67,420", "+2.40%") { onInstrumentSelected(DemoMarkets.find("BTC")) }
        MarketRow("ETH", "Ethereum", "$3,520", "+1.15%") { onInstrumentSelected(DemoMarkets.find("ETH")) }
        MarketRow("SOL", "Solana", "$142.80", "-0.74%") { onInstrumentSelected(DemoMarkets.find("SOL")) }
        Spacer(Modifier.height(12.dp))
        Text("Forex", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        MarketRow("EUR/USD", "Euro / US Dollar", "1.0842", "-0.28%") { onInstrumentSelected(DemoMarkets.find("EUR/USD")) }
        MarketRow("GBP/USD", "British Pound / US Dollar", "1.2710", "+0.18%") { onInstrumentSelected(DemoMarkets.find("GBP/USD")) }
        Spacer(Modifier.height(12.dp))
        Text("Stocks", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        MarketRow("AAPL", "Apple", "$258.30", "+0.45%") { onInstrumentSelected(DemoMarkets.find("AAPL")) }
        MarketRow("NVDA", "NVIDIA", "$194.50", "+1.20%") { onInstrumentSelected(DemoMarkets.find("NVDA")) }
        Spacer(Modifier.height(12.dp))
        Text("Commodities", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        MarketRow("XAU/USD", "Gold", "2,345.60", "+0.62%") { onInstrumentSelected(DemoMarkets.find("XAU/USD")) }
        MarketRow("WTI", "Crude Oil", "78.40", "-0.31%") { onInstrumentSelected(DemoMarkets.find("WTI")) }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MarketRow(symbol: String, name: String, price: String, change: String, onClick: (() -> Unit)? = null) {
    val positive = !change.startsWith("-")
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(if (positive) SoftGreen else SoftBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(symbol.take(1), color = if (positive) GreenDark else Navy, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(symbol, color = Navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(name, color = Muted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(price, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(change, color = if (positive) GreenDark else Color(0xFFD45B5B), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MiniChart(modifier: Modifier = Modifier, lineColor: Color = Green) {
    Canvas(modifier) {
        val points = listOf(
            0.82f to 0.68f, 0.12f to 0.55f, 0.24f to 0.64f, 0.36f to 0.37f,
            0.48f to 0.50f, 0.59f to 0.29f, 0.69f to 0.42f, 0.81f to 0.18f,
            0.96f to 0.22f
        )
        val path = Path()
        points.forEachIndexed { index, point ->
            val x = point.first * size.width
            val y = point.second * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        points.forEach { point ->
            drawCircle(lineColor.copy(alpha = 0.85f), radius = 2.4.dp.toPx(), center = Offset(point.first * size.width, point.second * size.height))
        }
    }
}

@Composable
private fun ToolsScreen() {
    var balance by remember { mutableStateOf("1000") }
    var riskPercent by remember { mutableStateOf("1") }
    var entry by remember { mutableStateOf("100") }
    var stop by remember { mutableStateOf("95") }
    var result by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(8.dp))
        Text("Trading tools", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text("Plan position size with a defined risk limit.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(SoftGreen), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = GreenDark)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Position size calculator", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Basic linear-price risk estimate", color = Muted, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(15.dp))
                NumberInput("Account balance", balance, { balance = it; result = null }, "For example 1000")
                NumberInput("Risk per trade (%)", riskPercent, { riskPercent = it; result = null }, "For example 1")
                NumberInput("Entry price", entry, { entry = it; result = null }, "Planned entry")
                NumberInput("Stop-loss price", stop, { stop = it; result = null }, "Planned stop")
                error?.let {
                    Text(it, color = Color(0xFFD04E4E), fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val b = balance.toDoubleOrNull()
                        val r = riskPercent.toDoubleOrNull()
                        val e = entry.toDoubleOrNull()
                        val s = stop.toDoubleOrNull()
                        if (b == null || r == null || e == null || s == null ||
                            b <= 0 || r <= 0 || r > 100 || e <= 0 || s <= 0 || e == s
                        ) {
                            error = "Enter valid positive numbers. Entry and stop must differ."
                            result = null
                        } else {
                            val cashRisk = b * r / 100.0
                            val quantity = cashRisk / abs(e - s)
                            result = quantity to cashRisk
                            error = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("Calculate position size", fontWeight = FontWeight.Bold)
                }
                result?.let { (quantity, cashRisk) ->
                    Spacer(Modifier.height(14.dp))
                    Surface(color = SoftGreen, shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("ESTIMATED RESULT", color = GreenDark, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 1.4.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("${String.format(Locale.US, "%.4f", quantity)} units", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Planned risk: ${String.format(Locale.US, "%.2f", cashRisk)} account currency", color = GreenDark, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "This estimate assumes a linear price move and excludes fees, slippage, leverage effects, pip value and contract specifications. Verify the formula for your instrument before use.",
            color = Muted,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun NumberInput(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Column(Modifier.padding(bottom = 10.dp)) {
        Text(label, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { input -> onValueChange(input.filter { it.isDigit() || it == '.' }) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 12.sp, color = Muted) },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
    }
}

private data class JournalTrade(
    val id: Long,
    val symbol: String,
    val side: String,
    val entry: Double,
    val exit: Double,
    val quantity: Double,
    val notes: String,
    val createdAt: Long
) {
    val pnl: Double get() = (exit - entry) * quantity * if (side == "Long") 1.0 else -1.0
}

@Composable
private fun JournalScreen() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("st_trader_journal", android.content.Context.MODE_PRIVATE) }
    fun loadTrades(): List<JournalTrade> {
        val array = runCatching { org.json.JSONArray(prefs.getString("trades", "[]")) }.getOrNull()
            ?: org.json.JSONArray()
        return (0 until array.length()).mapNotNull { index ->
            runCatching {
                val item = array.getJSONObject(index)
                JournalTrade(
                    id = item.getLong("id"),
                    symbol = item.getString("symbol"),
                    side = item.getString("side"),
                    entry = item.getDouble("entry"),
                    exit = item.getDouble("exit"),
                    quantity = item.getDouble("quantity"),
                    notes = item.optString("notes"),
                    createdAt = item.getLong("createdAt")
                )
            }.getOrNull()
        }.sortedByDescending { it.createdAt }
    }
    var trades by remember { mutableStateOf(loadTrades()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var symbol by remember { mutableStateOf("") }
    var side by remember { mutableStateOf("Long") }
    var entry by remember { mutableStateOf("") }
    var exit by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    fun persist(items: List<JournalTrade>) {
        val array = org.json.JSONArray()
        items.forEach { trade ->
            array.put(org.json.JSONObject().apply {
                put("id", trade.id); put("symbol", trade.symbol); put("side", trade.side)
                put("entry", trade.entry); put("exit", trade.exit); put("quantity", trade.quantity)
                put("notes", trade.notes); put("createdAt", trade.createdAt)
            })
        }
        prefs.edit().putString("trades", array.toString()).apply()
        trades = items.sortedByDescending { it.createdAt }
    }

    val totalPnl = trades.sumOf { it.pnl }
    val wins = trades.count { it.pnl > 0.0 }
    val losses = trades.count { it.pnl < 0.0 }
    val grossProfit = trades.filter { it.pnl > 0.0 }.sumOf { it.pnl }
    val grossLoss = -trades.filter { it.pnl < 0.0 }.sumOf { it.pnl }
    val winRate = if (trades.isNotEmpty()) wins * 100.0 / trades.size else 0.0
    val averageWin = if (wins > 0) grossProfit / wins else 0.0
    val averageLoss = if (losses > 0) grossLoss / losses else 0.0
    val profitFactor = when {
        grossLoss > 0.0 -> String.format(Locale.US, "%.2f", grossProfit / grossLoss)
        grossProfit > 0.0 -> "∞"
        else -> "—"
    }
    var runningPnl = 0.0
    var peakPnl = 0.0
    var maxDrawdown = 0.0
    trades.sortedBy { it.createdAt }.forEach { trade ->
        runningPnl += trade.pnl
        peakPnl = maxOf(peakPnl, runningPnl)
        maxDrawdown = maxOf(maxDrawdown, peakPnl - runningPnl)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Trading journal", color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Track decisions. Review performance.", color = Muted, fontSize = 12.sp)
            }
            Button(onClick = { error = ""; showAddDialog = true }, shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("＋ Add trade", fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(15.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            JournalStatCard("NET P&L", String.format(Locale.US, "%+.2f", totalPnl), totalPnl >= 0, Modifier.weight(1f))
            JournalStatCard("TRADES", trades.size.toString(), true, Modifier.weight(1f))
            JournalStatCard("W / L", "$wins / $losses", true, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        JournalAnalyticsCard(
            trades = trades,
            winRate = winRate,
            averageWin = averageWin,
            averageLoss = averageLoss,
            profitFactor = profitFactor,
            maxDrawdown = maxDrawdown
        )
        Spacer(Modifier.height(18.dp))
        Text("Trade history", color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        if (trades.isEmpty()) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = GreenDark, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No trades recorded yet", color = Navy, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Add your first closed trade to start tracking your results. Records are stored on this device.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            trades.forEach { trade ->
                val positive = trade.pnl >= 0.0
                Card(Modifier.fillMaxWidth().padding(bottom = 9.dp), shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(containerColor = White)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(trade.symbol, color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                Text("${trade.side} · ${java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date(trade.createdAt))}",
                                    color = Muted, fontSize = 10.sp)
                            }
                            Text(String.format(Locale.US, "%+.2f", trade.pnl), color = if (positive) GreenDark else Color(0xFFD45B5B),
                                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Entry ${trade.entry}  ·  Exit ${trade.exit}  ·  Size ${trade.quantity}", color = Ink, fontSize = 11.sp)
                        if (trade.notes.isNotBlank()) {
                            Spacer(Modifier.height(5.dp))
                            Text(trade.notes, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { persist(trades.filterNot { it.id == trade.id }) }) {
                                Text("Delete", color = Color(0xFFD45B5B), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("P&L is calculated as (exit − entry) × quantity for Long trades, and the inverse for Short trades. Fees, funding, leverage and currency conversion are not included.",
            color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(20.dp))
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add closed trade", color = Navy, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.height(420.dp).verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = symbol, onValueChange = { symbol = it.uppercase(Locale.US) },
                        label = { Text("Symbol (e.g. BTC/USD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Long", "Short").forEach { option ->
                            Surface(Modifier.weight(1f).clickable { side = option },
                                color = if (side == option) SoftGreen else CanvasBg, shape = RoundedCornerShape(12.dp)) {
                                Text(option, modifier = Modifier.padding(12.dp), color = if (side == option) GreenDark else Muted,
                                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = entry, onValueChange = { entry = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Entry price") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = exit, onValueChange = { exit = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Exit price") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = quantity, onValueChange = { quantity = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Quantity / units") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth(), minLines = 2)
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(7.dp))
                        Text(error, color = Color(0xFFD45B5B), fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val entryValue = entry.toDoubleOrNull()
                    val exitValue = exit.toDoubleOrNull()
                    val quantityValue = quantity.toDoubleOrNull()
                    when {
                        symbol.isBlank() -> error = "Enter a symbol."
                        entryValue == null || entryValue <= 0.0 -> error = "Enter a valid entry price."
                        exitValue == null || exitValue <= 0.0 -> error = "Enter a valid exit price."
                        quantityValue == null || quantityValue <= 0.0 -> error = "Enter a quantity greater than zero."
                        else -> {
                            persist(trades + JournalTrade(System.currentTimeMillis(), symbol.trim(), side,
                                entryValue, exitValue, quantityValue, notes.trim(), System.currentTimeMillis()))
                            symbol = ""; entry = ""; exit = ""; quantity = "1"; notes = ""; side = "Long"
                            showAddDialog = false
                        }
                    }
                }) { Text("Save trade", color = GreenDark, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = Muted) } },
            containerColor = White, shape = RoundedCornerShape(22.dp)
        )
    }
}


@Composable
private fun JournalAnalyticsCard(
    trades: List<JournalTrade>,
    winRate: Double,
    averageWin: Double,
    averageLoss: Double,
    profitFactor: String,
    maxDrawdown: Double
) {
    val chronological = trades.sortedBy { it.createdAt }
    val curve = chronological.runningFold(0.0) { total, trade -> total + trade.pnl }.drop(1)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text("Performance analytics", color = Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Calculated from recorded closed trades · before fees", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(12.dp))
            if (curve.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(112.dp), contentAlignment = Alignment.Center) {
                    Text("Your cumulative P&L chart will appear here.", color = Muted, fontSize = 11.sp)
                }
            } else {
                Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                    val minValue = minOf(0.0, curve.minOrNull() ?: 0.0)
                    val maxValue = maxOf(0.0, curve.maxOrNull() ?: 0.0)
                    val span = (maxValue - minValue).coerceAtLeast(0.01)
                    val left = 5.dp.toPx()
                    val right = size.width - 5.dp.toPx()
                    val top = 8.dp.toPx()
                    val bottom = size.height - 8.dp.toPx()
                    val zeroY = bottom - ((0.0 - minValue) / span).toFloat() * (bottom - top)
                    drawLine(Color(0xFFE8EDF1), Offset(left, zeroY), Offset(right, zeroY), strokeWidth = 1.dp.toPx())
                    val points = curve.mapIndexed { index, value ->
                        val x = if (curve.size == 1) (left + right) / 2f
                            else left + (right - left) * index / (curve.size - 1).toFloat()
                        val y = bottom - ((value - minValue) / span).toFloat() * (bottom - top)
                        Offset(x, y)
                    }
                    if (points.size == 1) {
                        drawCircle(Green, radius = 4.dp.toPx(), center = points.first())
                    } else {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, Green, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
                        drawCircle(Green, radius = 3.dp.toPx(), center = points.last())
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JournalMetric("WIN RATE", String.format(Locale.US, "%.1f%%", winRate), Modifier.weight(1f))
                JournalMetric("PROFIT FACTOR", profitFactor, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JournalMetric("AVERAGE WIN", String.format(Locale.US, "%.2f", averageWin), Modifier.weight(1f))
                JournalMetric("AVERAGE LOSS", String.format(Locale.US, "%.2f", averageLoss), Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            JournalMetric("MAX DRAWDOWN", String.format(Locale.US, "%.2f", maxDrawdown), Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun JournalMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(CanvasBg).padding(10.dp)) {
        Text(label, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Navy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun JournalStatCard(title: String, value: String, positive: Boolean, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = White)) {
        Column(Modifier.fillMaxWidth().padding(11.dp)) {
            Text(title, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(value, color = if (title == "NET P&L" && !positive) Color(0xFFD45B5B) else Navy,
                fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
