package com.mrbachorecz.noalcohol.maincard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import com.mrbachorecz.noalcohol.medals.MedalInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mrbachorecz.noalcohol.healthimpact.HealthImpactContent
import com.mrbachorecz.noalcohol.healthimpact.HealthImpactDialog
import com.mrbachorecz.noalcohol.healthimpact.healthImpactForDays
import com.mrbachorecz.noalcohol.medals.BestMedalsDialog
import com.mrbachorecz.noalcohol.medals.MEDALS
import com.mrbachorecz.noalcohol.medals.MedalIcon
import com.mrbachorecz.noalcohol.medals.daysEligibleForMedal
import getQuoteForDay
import java.time.LocalDate
import java.util.Calendar
import kotlin.math.roundToInt


val greetings = listOf(
    "Welcome Back",
    "Hello",
    "Hey",
    "Welcome Aboard",
    "Good to See You",
    "Glad You're Here",
    "Hi there",
    "Great to Have You",
    "Stay Strong",
    "Proud of You",
    "Happy to See You",
)

val christmasTimeGreetings = listOf(
    "Merry Christmas",
    "Happy Holidays",
    "Sober & Bright",
)

const val happyNewYear = "Happy New Year"

val topAppBarHeight = 64.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCardScreen(
    storedDate: String,
    numberOfDays: Int,
    maxMedal: Int,
    onReset: () -> Unit,
    onMedalsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onConfirmBestMedal: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showHealthImpactDialog by remember { mutableStateOf(false) }
    var showBestMedalsDialog by remember { mutableStateOf(false) }
    val requestReset = { showResetDialog = true }
    val currentHealthImpact = remember(numberOfDays) { healthImpactForDays(numberOfDays) }

    val calendar = remember { Calendar.getInstance() }
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val isChristmas = month == Calendar.DECEMBER && (day == 24 || day == 25 || day == 26)
    val isNewYear = month == Calendar.JANUARY && day == 1
    val santaSeason = remember { isSantaSeason(LocalDate.now()) }

    val randomGreeting = remember {
        if (isNewYear) {
            happyNewYear
        } else if (isChristmas) {
            christmasTimeGreetings.random()
        } else {
            greetings.random()
        }
    }
    val randomQuote = remember(numberOfDays) { getQuoteForDay(numberOfDays) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset streak?") },
            text = {
                Text(
                    "This will clear your current progress and ask you to set a new last-drink date. " +
                        "Your best medal ever will be kept."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onReset()
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHealthImpactDialog) {
        HealthImpactDialog(
            impact = currentHealthImpact,
            onDismiss = { showHealthImpactDialog = false }
        )
    }

    if (showBestMedalsDialog) {
        BestMedalsDialog(
            numberOfDays = numberOfDays,
            bestMedal = maxMedal,
            onConfirm = onConfirmBestMedal,
            onMedalClick = {
                showBestMedalsDialog = false
                onMedalsClick()
            },
            onDismiss = { showBestMedalsDialog = false }
        )
    }

    if (storedDate.isNotEmpty()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = randomGreeting,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(x = (-22).dp)
                        )
                    },
                    navigationIcon = {
                        MainHamburgerMenu(onMedalsClick, onSettingsClick, requestReset)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    actions = {}
                )
            },
            bottomBar = {},
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) { innerPadding ->
            val availableScreenHeight =
                LocalConfiguration.current.screenHeightDp.dp - topAppBarHeight
            val circleSize = (availableScreenHeight.value * 0.28f).roundToInt().dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(modifier = Modifier.padding(top = 24.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            ElevatedCardWithContent(
                                text = "$numberOfDays",
                                unit = if (numberOfDays == 1) "DAY" else "DAYS",
                                circleSize = circleSize,
                                onLongPress = requestReset
                            )
                            if (santaSeason) {
                                SantaSleighEffect(circleSize = circleSize)
                            }
                        }
                    }
                    Row(modifier = Modifier.padding(top = 32.dp)) {
                        Text(
                            text = "“$randomQuote”",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .alpha(0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 32.dp,
                                start = 16.dp,
                                end = 16.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            val sortedMedals =
                                MEDALS.toList().sortedBy { (days, _) -> days }
                            val medalDays = daysEligibleForMedal(numberOfDays)
                            val confirmedMedalInfo =
                                sortedMedals.lastOrNull { maxMedal >= it.first }?.first
                            val currentMedalInfo =
                                sortedMedals.lastOrNull { medalDays >= it.first }?.first
                            val actionNeeded =
                                currentMedalInfo != null && (confirmedMedalInfo == null || currentMedalInfo > confirmedMedalInfo)
                            val redColor = Color(0xFFC62828)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showBestMedalsDialog = true },
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                border = if (actionNeeded) BorderStroke(2.dp, redColor) else null
                            ) {
                                val currentOrMaxMedal =
                                    if (maxMedal > medalDays) maxMedal else medalDays
                                val bestMedal =
                                    sortedMedals.lastOrNull { currentOrMaxMedal >= it.first }?.second
                                val currentMedal =
                                    sortedMedals.lastOrNull { medalDays >= it.first }?.second
                                MedalPagerContent(
                                    currentMedal = currentMedal,
                                    bestMedal = bestMedal
                                )
                            }
                            if (actionNeeded) {
                                Canvas(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-8).dp, y = 8.dp)
                                ) {
                                    drawCircle(color = redColor)
                                }
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                                .clickable { showHealthImpactDialog = true },
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            HealthImpactContent(
                                impact = currentHealthImpact,
                                compact = true,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shows the current medal by default; swiping reveals the best medal ever.
 * Without a current medal only the best medal page is shown (no dots).
 */
@Composable
private fun MedalPagerContent(currentMedal: MedalInfo?, bestMedal: MedalInfo?) {
    val pages = buildList {
        if (currentMedal != null) add("Current Medal" to currentMedal)
        add("Best Medal Ever" to bestMedal)
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Column(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) { page ->
            val (title, medal) = pages[page]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (medal != null) {
                    MedalIcon(medal)
                    Text(medal.message, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Welcome at Start")
                }
            }
        }
        if (pages.size > 1) {
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(pages.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (active) 0.8f else 0.25f
                                )
                            )
                    )
                }
            }
        }
    }
}
