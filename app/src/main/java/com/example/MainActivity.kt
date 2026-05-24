package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.InvestmentEntity
import com.example.data.RiskAlertEntity
import com.example.data.TraderEntity
import com.example.ui.SmartFundScreen
import com.example.ui.SmartFundViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: SmartFundViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Edge-to-Edge is mandatory as per guidelines
        
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundPitch
                ) {
                    SmartFundMainApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartFundMainApp(viewModel: SmartFundViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val menuItems = listOf(
        Triple("Landing Workspace", SmartFundScreen.LANDING, Icons.Default.Home),
        Triple("Trader Workspace (Prop)", SmartFundScreen.TRADER_DASHBOARD, Icons.Default.QueryStats),
        Triple("Investor Allocations", SmartFundScreen.INVESTOR_DASHBOARD, Icons.Default.PieChart),
        Triple("Trader Marketplace", SmartFundScreen.MARKETPLACE, Icons.AutoMirrored.Filled.TrendingUp),
        Triple("AI Risk Engine", SmartFundScreen.RISK_ENGINE, Icons.Default.Shield),
        Triple("AI Copilot Terminal", SmartFundScreen.AI_COPILOT, Icons.Default.Psychology),
        Triple("KYC Verification Check", SmartFundScreen.KYC_VERIFICATION, Icons.Default.VerifiedUser),
        Triple("Stripe Vault Balance", SmartFundScreen.WALLET_MGMT, Icons.Default.AccountBalanceWallet)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = NavyDark,
                drawerContentColor = TextWhite
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(SurfaceCarbon, NavyDark)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timeline,
                                contentDescription = "Logo",
                                tint = NeonCyan,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "SmartFund",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                        Text(
                            text = "Copiled Risk Systems v1.0",
                            fontSize = 11.sp,
                            color = TextGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = SurfaceCarbon, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.padding(horizontal = 12.dp)) {
                    items(menuItems) { (label, screen, icon) ->
                        NavigationDrawerItem(
                            icon = { Icon(icon, contentDescription = null, tint = if (currentScreen == screen) NeonCyan else TextGray) },
                            label = { Text(label, fontWeight = FontWeight.Medium, color = if (currentScreen == screen) TextWhite else TextGray) },
                            selected = currentScreen == screen,
                            onClick = {
                                viewModel.navigateTo(screen)
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SurfaceCarbon,
                                unselectedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("nav_item_${screen.name.lowercase()}")
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.padding(24.dp)) {
                    Button(
                        onClick = { viewModel.resetSandbox() },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed.copy(alpha = 0.2f), contentColor = CrimsonRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_sandbox_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset Sandbox Balances", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = when (currentScreen) {
                                    SmartFundScreen.LANDING -> "SmartFund Platform"
                                    SmartFundScreen.TRADER_DASHBOARD -> "Trader Evaluation Workstation"
                                    SmartFundScreen.INVESTOR_DASHBOARD -> "Investor ROI Matrix"
                                    SmartFundScreen.MARKETPLACE -> "Prop Funding Marketplace"
                                    SmartFundScreen.RISK_ENGINE -> "AI Volatility Risk Engine"
                                    SmartFundScreen.AI_COPILOT -> "SaaS AI Copilot Terminal"
                                    SmartFundScreen.KYC_VERIFICATION -> "Compliance Verification"
                                    SmartFundScreen.WALLET_MGMT -> "Secure Liquidity Vault"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWhite
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("drawer_menu_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = NeonCyan)
                        }
                    },
                    actions = {
                        wallet?.let { w ->
                            // Fast workspace switcher
                            Row(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .clip(RoundedCornerShape(32.dp))
                                    .background(SurfaceCarbon)
                                    .clickable { viewModel.toggleTraderInvestorWorkspace() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (w.isTraderMode) Icons.Default.QueryStats else Icons.Default.PieChart,
                                    contentDescription = "Mode",
                                    tint = if (w.isTraderMode) ToxicGreen else NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (w.isTraderMode) "Trader Mode" else "Investor Mode",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BackgroundPitch,
                        titleContentColor = TextWhite
                    )
                )
            },
            bottomBar = {
                // Adaptive / Mobile premium bottom navigation rail
                NavigationBar(
                    containerColor = NavyDark,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars, // Respect guidelines to prevent overlaps with gestures
                    modifier = Modifier.height(72.dp)
                ) {
                    val items = listOf(
                        Quadruple("Explore", SmartFundScreen.LANDING, Icons.Default.Explore, "bottom_explore"),
                        Quadruple("Trader Work", SmartFundScreen.TRADER_DASHBOARD, Icons.Default.QueryStats, "bottom_trader"),
                        Quadruple("Invest", SmartFundScreen.INVESTOR_DASHBOARD, Icons.Default.PieChart, "bottom_invest"),
                        Quadruple("Market", SmartFundScreen.MARKETPLACE, Icons.AutoMirrored.Filled.TrendingUp, "bottom_market")
                    )
                    items.forEach { quad ->
                        val label = quad.first
                        val screen = quad.second
                        val icon = quad.third
                        val badge = quad.fourth

                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp)) },
                            label = { Text(label, fontSize = 11.sp) },
                            selected = currentScreen == screen,
                            onClick = { viewModel.navigateTo(screen) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = SurfaceCarbon,
                                unselectedIconColor = TextGray,
                                unselectedTextColor = TextGray
                            ),
                            modifier = Modifier.testTag(badge)
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(
                        Brush.verticalGradient(
                            listOf(BackgroundPitch, NavyDark)
                        )
                    )
            ) {
                // Crossfade screen router for professional SaaS animation feel
                Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                    when (screen) {
                        SmartFundScreen.LANDING -> LandingScreen(viewModel = viewModel)
                        SmartFundScreen.TRADER_DASHBOARD -> TraderDashboardScreen(viewModel = viewModel)
                        SmartFundScreen.INVESTOR_DASHBOARD -> InvestorDashboardScreen(viewModel = viewModel)
                        SmartFundScreen.MARKETPLACE -> MarketplaceScreen(viewModel = viewModel)
                        SmartFundScreen.RISK_ENGINE -> RiskEngineScreen(viewModel = viewModel)
                        SmartFundScreen.AI_COPILOT -> AiCopilotScreen(viewModel = viewModel)
                        SmartFundScreen.KYC_VERIFICATION -> KycVerificationScreen(viewModel = viewModel)
                        SmartFundScreen.WALLET_MGMT -> WalletManagementScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

// Sparkline graph drawing using Canvas brush gradients
@Composable
fun SparklineChart(pnlString: String, color: Color, modifier: Modifier = Modifier) {
    val points = remember(pnlString) {
        pnlString.split(",").mapNotNull { it.trim().toFloatOrNull() }
    }
    
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minX = 0f
        val maxX = (points.size - 1).toFloat()
        val minY = points.minOrNull() ?: 0f
        val maxY = points.maxOrNull() ?: 100f
        val rangeY = (maxY - minY).coerceAtLeast(0.1f)

        val strokePath = Path()
        val fillPath = Path()

        for (i in points.indices) {
            val cx = size.width * (i.toFloat() / maxX)
            val normalizedY = (points[i] - minY) / rangeY
            val cy = size.height - (size.height * normalizedY)

            if (i == 0) {
                strokePath.moveTo(cx, cy)
                fillPath.moveTo(cx, cy)
            } else {
                strokePath.lineTo(cx, cy)
                fillPath.lineTo(cx, cy)
            }
            if (i == points.size - 1) {
                fillPath.lineTo(cx, size.height)
                fillPath.lineTo(0f, size.height)
                fillPath.close()
            }
        }

        // Render ambient glowing shadow backfills
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.25f), Color.Transparent)
            )
        )
        drawPath(
            path = strokePath,
            color = color,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

// Live interactive chart animator taking tick coordinates
@Composable
fun MarketTickerChart(livePrice: Double, modifier: Modifier = Modifier) {
    var history by remember { mutableStateOf(listOf<Float>()) }
    
    // Accumulate points over updates
    LaunchedEffect(livePrice) {
        history = (history + livePrice.toFloat()).takeLast(30)
    }

    Canvas(modifier = modifier) {
        if (history.size < 2) return@Canvas
        val minX = 0f
        val maxX = (history.size - 1).toFloat()
        val minY = history.minOrNull() ?: 0f
        val maxY = history.maxOrNull() ?: 100f
        val deltaY = (maxY - minY).coerceAtLeast(0.1f)

        val strokePath = Path()
        val fillPath = Path()

        for (i in history.indices) {
            val x = size.width * (i.toFloat() / maxX)
            val normY = (history[i] - minY) / deltaY
            val y = size.height - (size.height * normY)

            if (i == 0) {
                strokePath.moveTo(x, y)
                fillPath.moveTo(x, y)
            } else {
                strokePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            if (i == history.size - 1) {
                fillPath.lineTo(x, size.height)
                fillPath.lineTo(0f, size.height)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.3f), Color.Transparent)
            )
        )
        drawPath(
            path = strokePath,
            color = NeonCyan,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw active pulse dot
        val lastX = size.width
        val lastNormY = (history.last() - minY) / deltaY
        val lastY = size.height - (size.height * lastNormY)
        drawCircle(
            color = NeonCyan,
            radius = 6.dp.toPx(),
            center = Offset(lastX, lastY)
        )
        drawCircle(
            color = NeonCyan.copy(alpha = 0.4f),
            radius = 12.dp.toPx(),
            center = Offset(lastX, lastY)
        )
    }
}

// Portfolio allocation visualizer
@Composable
fun AllocationPieChart(investments: List<InvestmentEntity>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (investments.isEmpty()) {
            drawCircle(
                color = SurfaceMuted,
                radius = size.minDimension / 2.5f,
                style = Stroke(width = 24.dp.toPx())
            )
            return@Canvas
        }

        val total = investments.sumOf { it.amount }
        var currentStartAngle = 0f
        val colors = listOf(NeonCyan, ToxicGreen, ElectricPurple, CrimsonRed, DeepBlueText)

        investments.forEachIndexed { i, inv ->
            val sweepAngle = ((inv.amount / total) * 360f).toFloat()
            val color = colors[i % colors.size]

            drawArc(
                color = color,
                startAngle = currentStartAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 24.dp.toPx()),
                size = Size(size.minDimension / 1.5f, size.minDimension / 1.5f),
                topLeft = Offset(
                    (size.width - size.minDimension / 1.5f) / 2,
                    (size.height - size.minDimension / 1.5f) / 2
                )
            )
            currentStartAngle += sweepAngle
        }
    }
}

// UI helper to draw colorful, unique styled generic trader avatars instead of network images
@Composable
fun TraderAvatar(seed: String, modifier: Modifier = Modifier) {
    val char = seed.firstOrNull()?.uppercase() ?: "T"
    val backgroundBrush = remember(seed) {
        val color = when (seed.lowercase()) {
            "alpha" -> NeonCyan
            "elena" -> ElectricPurple
            "quant" -> ToxicGreen
            "cyber" -> DeepBlueText
            else -> CrimsonRed
        }
        Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0.5f))
        )
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            color = Color.Black,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==================== SCREEN COMPONENTS ====================

// --- 1. LANDING SCREEN ---
@Composable
fun LandingScreen(viewModel: SmartFundViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Section Callout
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(32.dp))
                    .background(SurfaceCarbon)
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(32.dp))
                            .background(ToxicGreen.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ToxicGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI AUDITED FUNDING IS ACTIVE", color = ToxicGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Turn Talent Into Opportunity.",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 36.sp,
                        color = TextWhite
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SmartFund bridges premium investors seeking superior returns with high-performance funded prop traders.",
                        fontSize = 14.sp,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.navigateTo(SmartFundScreen.TRADER_DASHBOARD) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("landing_get_funded_btn")
                        ) {
                            Icon(Icons.Default.QueryStats, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Get Funded", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        
                        Button(
                            onClick = { viewModel.navigateTo(SmartFundScreen.MARKETPLACE) },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceMuted),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SurfaceGlassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("landing_invest_btn")
                        ) {
                            Icon(Icons.Default.DoubleArrow, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Invest Pool", color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Animated platform metric tickers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                        .background(SurfaceCarbon)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("PROP ALLOCATED", fontSize = 10.sp, color = TextGray)
                    Text("$48.29M", fontSize = 20.sp, fontWeight = FontWeight.Black, color = NeonCyan)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                        .background(SurfaceCarbon)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ACTIVE TRADERS", fontSize = 10.sp, color = TextGray)
                    Text("12,840+", fontSize = 20.sp, fontWeight = FontWeight.Black, color = ToxicGreen)
                }
            }
        }

        // Risk engine teaser banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                    .background(SurfaceCarbon)
                    .clickable { viewModel.navigateTo(SmartFundScreen.RISK_ENGINE) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = "Security", tint = ToxicGreen, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("AI Fraud & Volatility Monitor", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text("Learn how SmartFund safeguards allocations", fontSize = 11.sp, color = TextGray)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
                }
            }
        }

        // FAQs / Funding plans
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("INTELLIGENT EVALUATION TIERS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SurfaceGlassBorder),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("10K USD Challenge", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextWhite)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("FREE TESTNET", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Verify your technical trading limits. Pass +10% target with zero maximum 5% daily dropdown breach to secure fully backed funding.", fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

// --- 2. TRADER DASHBOARD (Evaluation Sandbox) ---
@Composable
fun TraderDashboardScreen(viewModel: SmartFundViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val simBalance by viewModel.currentSimBalance.collectAsStateWithLifecycle()
    val livePrice by viewModel.simulatedMarketPrice.collectAsStateWithLifecycle()
    val activeTrade by viewModel.activeTrade.collectAsStateWithLifecycle()
    val challengeMessage by viewModel.challengeMessage.collectAsStateWithLifecycle()
    var lotSize by remember { mutableStateOf(1.0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Profile & Prop Mode header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                    .background(SurfaceCarbon)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TraderAvatar(seed = "user", modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Sandbox Candidate #8490", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text(
                            text = when (wallet?.evaluationPhase) {
                                1 -> "Verification Status: CHALLENGE IN PROGRESS"
                                2 -> "Verification Status: PRO APPROVED & FUNDED"
                                else -> "Verification Status: COMPLETED KYC / DELEGATED"
                            },
                            fontSize = 11.sp,
                            color = when (wallet?.evaluationPhase) {
                                1 -> NeonCyan
                                2 -> ToxicGreen
                                else -> TextGray
                            }
                        )
                    }
                }
            }
        }

        // Simulated Ticker & Graph
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon),
                border = BorderStroke(1.dp, SurfaceGlassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("BTC / USD LIVE TRACKER", fontSize = 10.sp, color = TextGray)
                            Text("$${"%,.2f".format(livePrice)}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = NeonCyan)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ToxicGreen.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("LEVERAGE 100x", color = ToxicGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    MarketTickerChart(
                        livePrice = livePrice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                }
            }
        }

        // Active simulator challenge console
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon),
                border = BorderStroke(1.dp, SurfaceGlassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("CHALLENGE SCOREBOARD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SIM ACCOUNT BALANCE", fontSize = 9.sp, color = TextGray)
                            Text("$${"%,.2f".format(simBalance)}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = TextWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TARGET GOAL (10%)", fontSize = 9.sp, color = TextGray)
                            Text("$11,000.00", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ToxicGreen)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DRAWDOWN CAP (5%)", fontSize = 9.sp, color = TextGray)
                            Text("$9,500.00", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CrimsonRed)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { ((simBalance - 9500.0) / 1500.0).toFloat().coerceIn(0.0f, 1.0f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonCyan,
                        trackColor = SurfaceMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = challengeMessage,
                        fontSize = 11.sp,
                        color = TextGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (wallet?.evaluationPhase == 0) {
                        Button(
                            onClick = { viewModel.startChallenge() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_challenge_button")
                        ) {
                            Text("Unlock Free evaluation account", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Position entry tools
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Order Lot Size:", fontSize = 11.sp, color = TextWhite)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (lotSize > 0.5) lotSize -= 0.5 },
                                        modifier = Modifier.size(32.dp).testTag("decrement_lots_btn")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "-", tint = NeonCyan)
                                    }
                                    Text(
                                        text = "$lotSize",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (lotSize < 10.0) lotSize += 0.5 },
                                        modifier = Modifier.size(32.dp).testTag("increment_lots_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "+", tint = NeonCyan)
                                    }
                                }
                            }

                            if (activeTrade != null) {
                                val trade = activeTrade!!
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SurfaceMuted)
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text(
                                                text = "${trade.type} ${trade.size} LOTS BTC/USD",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (trade.type == "BUY") ToxicGreen else CrimsonRed
                                            )
                                            Text("Entry Price: $${"%,.2f".format(trade.entryPrice)}", fontSize = 10.sp, color = TextGray)
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "$${"%,.2f".format(trade.unrealizedPnL)}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (trade.unrealizedPnL >= 0) ToxicGreen else CrimsonRed
                                            )
                                            Text("Unrealized PnL", fontSize = 9.sp, color = TextGray)
                                        }
                                    }
                                }
                                Button(
                                    onClick = { viewModel.closeSimPosition() },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("close_trade_btn")
                                ) {
                                    Text("CLOSE ACTIVE POSITION", fontWeight = FontWeight.ExtraBold)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = { viewModel.openSimPosition("BUY", lotSize) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ToxicGreen),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("buy_order_btn")
                                    ) {
                                        Text("BUY LONG", color = Color.Black, fontWeight = FontWeight.Black)
                                    }
                                    Button(
                                        onClick = { viewModel.openSimPosition("SELL", lotSize) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("sell_order_btn")
                                    ) {
                                        Text("SELL SHORT", color = Color.White, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 3. INVESTOR DASHBOARD SCREEN ---
@Composable
fun InvestorDashboardScreen(viewModel: SmartFundViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val investments by viewModel.investments.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Portfolio summary card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                    .background(SurfaceCarbon)
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("TOTAL LIQUID BALANCE", fontSize = 11.sp, color = TextGray)
                        Text("$${"%,.2f".format(wallet?.accountBalance ?: 0.0)}", fontSize = 28.sp, fontWeight = FontWeight.Black, color = NeonCyan)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Active Allocated Equity: $${"%,.2f".format(wallet?.investorEquityLocked ?: 0.0)}",
                            fontSize = 12.sp,
                            color = TextWhite
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    // Mini Donut Chart
                    AllocationPieChart(
                        investments = investments,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }
        }

        // Active Allocations list
        item {
            Text("YOUR ACTIVE INVESTMENTS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        }

        if (investments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(24.dp))
                        .background(SurfaceCarbon)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CardTravel, contentDescription = null, tint = TextGray, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active trader investments indexed.", color = TextGray, fontSize = 12.sp)
                        TextButton(
                            onClick = { viewModel.navigateTo(SmartFundScreen.MARKETPLACE) },
                            modifier = Modifier.testTag("go_marketplace_link")
                        ) {
                            Text("Browse Top Traders", color = NeonCyan, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            items(investments) { inv ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SurfaceGlassBorder),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TraderAvatar(seed = inv.traderName, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(inv.traderName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Text("Allocated Capital: $${"%,.2f".format(inv.amount)}", fontSize = 10.sp, color = TextGray)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+$${"%,.2f".format(inv.profitEarned)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ToxicGreen
                                )
                                Text("ROI: +${inv.roiCurrent}%", fontSize = 9.sp, color = ToxicGreen)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.withdrawAllocation(inv.id, inv.amount, inv.profitEarned) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed.copy(alpha = 0.15f), contentColor = CrimsonRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("withdraw_investment_${inv.id}")
                        ) {
                            Text("Withdraw with Profit", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Smart Recommendations card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(SmartFundScreen.AI_COPILOT) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon),
                border = BorderStroke(1.dp, SurfaceGlassBorder)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Psychology, contentDescription = "AI Recommender", tint = ToxicGreen, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Get Smart AI Recommendations", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text("Generative models analyze optimum allocations based on dynamic volatility.", fontSize = 11.sp, color = TextGray)
                    }
                }
            }
        }
    }
}

// --- 4. TRADER MARKETPLACE ---
@Composable
fun MarketplaceScreen(viewModel: SmartFundViewModel) {
    val traders by viewModel.traders.collectAsStateWithLifecycle()
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    var selectedTrader by remember { mutableStateOf<TraderEntity?>(null) }
    var allocateAmount by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PROP FUNDING MARKETPLACE", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Text("Allocate funds directly to automated & checked experts", fontSize = 11.sp, color = TextGray)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(traders) { trader ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTrader = trader },
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, SurfaceGlassBorder),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TraderAvatar(seed = trader.avatarSeed, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(trader.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                        if (trader.verified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = NeonCyan, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(trader.strategyType, fontSize = 11.sp, color = TextGray)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${trader.roi}%",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ToxicGreen
                                    )
                                    Text("MONTHLY ROI", fontSize = 9.sp, color = TextGray)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("MAX DRAWDOWN", fontSize = 9.sp, color = TextGray)
                                    Text("${trader.maxDrawdown}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrimsonRed)
                                }
                                Column {
                                    Text("WIN RATE", fontSize = 9.sp, color = TextGray)
                                    Text("${trader.winRate}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                }
                                Column {
                                    Text("AI TRUST SCORE", fontSize = 9.sp, color = TextGray)
                                    Text("${trader.trustScore}/100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                                }
                                SparklineChart(
                                    pnlString = trader.pnlHistoryJson,
                                    color = if (trader.roi >= 15f) ToxicGreen else NeonCyan,
                                    modifier = Modifier
                                        .width(72.dp)
                                        .height(30.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dedicated Glassmorphic Investment Sheet dialog when card gets selected
        if (selectedTrader != null) {
            val t = selectedTrader!!
            AlertDialog(
                onDismissRequest = { selectedTrader = null },
                containerColor = NavyDark,
                modifier = Modifier.testTag("investment_dialog"),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TraderAvatar(seed = t.avatarSeed, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Allocate to ${t.name}", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "You are investing directly into the proprietary trading account of ${t.name}. A management commission of 15% on earned profit applies.",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                        OutlinedTextField(
                            value = allocateAmount,
                            onValueChange = { allocateAmount = it },
                            label = { Text("Allocation Amount ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = SurfaceMuted,
                                focusedLabelColor = NeonCyan,
                                unfocusedLabelColor = TextGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("allocate_amount_input")
                        )
                        
                        val balanceValue = wallet?.accountBalance ?: 0.0
                        Text("Available cash: $${"%,.2f".format(balanceValue)}", color = TextGray, fontSize = 10.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amt = allocateAmount.toDoubleOrNull() ?: 0.0
                            if (amt > 0 && amt <= (wallet?.accountBalance ?: 0.0)) {
                                viewModel.investInTrader(t.id, t.name, amt)
                                selectedTrader = null
                                allocateAmount = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            disabledContainerColor = SurfaceMuted
                        ),
                        modifier = Modifier.testTag("submit_allocation_btn")
                    ) {
                        Text("Confirm Asset allocation", color = Color.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedTrader = null }) {
                        Text("Cancel", color = TextGray)
                    }
                }
            )
        }
    }
}

// --- 5. RISK ENGINE DASHBOARD ---
@Composable
fun RiskEngineScreen(viewModel: SmartFundViewModel) {
    val alerts by viewModel.riskAlerts.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon),
                border = BorderStroke(1.dp, SurfaceGlassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("AI VOLATILITY PROTECTION ACTIVE", fontSize = 11.sp, color = ToxicGreen, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("SmartFund Safety Fuses", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextWhite)
                    Text("We run continuous machine learning auditing over active risk ratios across all trade logs to guarantee user funds remain insulated.", fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("FRAUD DETECTION", fontSize = 9.sp, color = TextGray)
                            Text("100% SECURE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ToxicGreen)
                        }
                        Column {
                            Text("VOLATILITY MULTIPLIER", fontSize = 9.sp, color = TextGray)
                            Text("0.85x NORMAL", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                        }
                        Column {
                            Text("PLATFORM RISK SCORE", fontSize = 9.sp, color = TextGray)
                            Text("4.8 / 100", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                        }
                    }
                }
            }
        }

        item {
            Text("AI REAL-TIME DIAGNOSTIC REPORTS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        }

        if (alerts.isEmpty()) {
            item {
                Text("No risk alerts logged in this session.", color = TextGray, fontSize = 12.sp)
            }
        } else {
            items(alerts) { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SurfaceGlassBorder),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (alert.alertType) {
                                            "CRITICAL" -> CrimsonRed
                                            "WARNING" -> Color.Yellow
                                            else -> NeonCyan
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(alert.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(alert.description, fontSize = 11.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        val formattedTime = remember(alert.timestamp) {
                            java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(alert.timestamp))
                        }
                        Text("Timestamp: $formattedTime UTC", fontSize = 9.sp, color = TextMuted)
                    }
                }
            }
        }
    }
}

// --- 6. AI COPILOT PORTFOLIO THERMALS ---
@Composable
fun AiCopilotScreen(viewModel: SmartFundViewModel) {
    val messages by viewModel.copilotMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isCopilotLoading.collectAsStateWithLifecycle()
    var inputMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Auto-scroll on new chats
    LaunchedEffect(messages) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("AI RISK & ALLOCATION CO-PILOT", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Text("Ask questions or acquire custom trader blueprints", fontSize = 11.sp, color = TextGray)

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
                messages.forEach { (text, isUser) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isUser) 16.dp else 4.dp,
                                        bottomEnd = if (isUser) 4.dp else 16.dp
                                    )
                                )
                                .then(
                                    if (isUser) Modifier.background(NeonCyan)
                                    else Modifier
                                        .border(
                                            1.dp,
                                            SurfaceGlassBorder,
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = 4.dp,
                                                bottomEnd = 16.dp
                                            )
                                        )
                                        .background(SurfaceCarbon)
                                )
                                .padding(12.dp)
                                .widthIn(max = 280.dp)
                        ) {
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                color = if (isUser) Color.Black else TextWhite
                            )
                        }
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text("AI analysis algorithms checking market risk vectors...", color = NeonCyan, fontSize = 12.sp, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Input controllers
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Recommendation helper quickchips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Recommend top traders",
                    "How do I pass evaluation?",
                    "What is platform safety score?"
                ).forEach { chipText ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, SurfaceGlassBorder, RoundedCornerShape(16.dp))
                            .background(SurfaceCarbon)
                            .clickable { viewModel.sendCopilotMessage(chipText) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(chipText, fontSize = 10.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Query AI Co-Pilot...", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = SurfaceMuted,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_copilot_input")
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = {
                        if (inputMessage.isNotEmpty()) {
                            viewModel.sendCopilotMessage(inputMessage)
                            inputMessage = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NeonCyan)
                        .testTag("ai_copilot_send_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                }
            }
        }
    }
}

// --- 7. KYC COMPLIANCE VERIFICATION CHECKLIST ---
@Composable
fun KycVerificationScreen(viewModel: SmartFundViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("KYC AML Compliance Checks", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextWhite)
            Text("SmartFund connects with global regulators to guarantee compliance. Run this checklist to settle unlimited funding status.", fontSize = 12.sp, color = TextGray, textAlign = TextAlign.Center)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SurfaceGlassBorder),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    KycRowItem("1. Verify National Identification Card", isDone = wallet?.kycStatus == "PENDING" || wallet?.kycStatus == "APPROVED")
                    KycRowItem("2. Settle Face Biometric Selfie", isDone = wallet?.kycStatus == "APPROVED")
                    KycRowItem("3. OFAC / AML Sanctions Clearance Scan", isDone = wallet?.kycStatus == "APPROVED")
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                val status = wallet?.kycStatus ?: "NOT_STARTED"
                if (status == "APPROVED") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ToxicGreen.copy(alpha = 0.3f)),
                        colors = CardDefaults.cardColors(containerColor = ToxicGreen.copy(alpha = 0.15f))
                    ) {
                        Text("🎉 CERTIFIED COMPLIANT: Your account is verified compliant for global prop trading withdrawals.", color = ToxicGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                    }
                } else if (status == "PENDING") {
                    Text("Uploading document hashes onto safe checknet. Stand by...", color = NeonCyan, fontSize = 13.sp)
                } else {
                    Button(
                        onClick = { viewModel.runKycSubmit() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_kyc_flow_btn")
                    ) {
                        Text("Run Biometric Integration Scan", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KycRowItem(title: String, isDone: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isDone) ToxicGreen else TextGray
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, fontSize = 13.sp, color = if (isDone) TextWhite else TextGray)
    }
}

// --- 8. LIQUID STRIPE / WALLET MANAGEMENT ---
@Composable
fun WalletManagementScreen(viewModel: SmartFundViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    var depositText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SurfaceGlassBorder),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SECURE LIQUID BALANCE", fontSize = 11.sp, color = TextGray)
                    Text("$${"%,.2f".format(wallet?.accountBalance ?: 0.0)}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = NeonCyan)
                    Text("These assets represent your liquid cash, which you can deposit/withdraw anytime instantly via Stripe.", fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        // Stripe simulated deposit card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SurfaceGlassBorder),
                colors = CardDefaults.cardColors(containerColor = SurfaceCarbon)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Simulated Stripe Checkout Card", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceMuted)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = "Card", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("••••  ••••  ••••  4890", fontSize = 14.sp, color = TextWhite, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("05/29", fontSize = 12.sp, color = TextGray)
                    }

                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it },
                        label = { Text("Deposit Amount ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = SurfaceMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deposit_amount_field")
                    )

                    Button(
                        onClick = {
                            val dollars = depositText.toDoubleOrNull() ?: 0.0
                            if (dollars > 0) {
                                viewModel.depositWalletFunds(dollars)
                                depositText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trigger_deposit_button")
                    ) {
                        Text("Deposit via Stripe", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Visual helpers for enums and components
data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

data class Triple<A, B, C>(
    val first: A,
    val second: B,
    val third: C
)
