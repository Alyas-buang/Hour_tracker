package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.WorkLog
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// Custom Clean Minimalism palette styled as per Material You violet guidelines
object WorkTheme {
    val SlateBackground = Color(0xFFFDFBFF) // bg-[#FDFBFF]
    val SlateSurface = Color(0xFFF3F3F9)    // bg-[#F3F3F9]
    val SlateBorder = Color(0xFFE3E2E6)     // border-[#E3E2E6]
    val TextPrimary = Color(0xFF1C1B1F)     // text-[#1C1B1F]
    val TextSecondary = Color(0xFF44474E)   // text-[#44474E]
    val BlueAccent = Color(0xFF6750A4)      // primary purple/violet indicator
    val YellowAccent = Color(0xFF825500)    // bronze-gold AM status text
    val IndigoAccent = Color(0xFF4F378B)    // deep purple PM status text
    val GreenAccent = Color(0xFF006D44)     // clean emerald contrast
    val RedAccent = Color(0xFFBA1A1A)       // error / action red
    
    // Theme-specific Clean Minimalism colors
    val LightPurpleBg = Color(0xFFEADDFF)   // bg-[#EADDFF]
    val DeepPurpleText = Color(0xFF21005D)  // text-[#21005D]
    val InnerBorder = Color(0xFFCAC4D0)     // border-[#CAC4D0]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkLogScreen(
    viewModel: WorkLogViewModel,
    modifier: Modifier = Modifier
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val activeLog by viewModel.activeWorkLog.collectAsStateWithLifecycle()
    val allLogs by viewModel.allWorkLogs.collectAsStateWithLifecycle()

    var showTimeEditDialogFor by remember { mutableStateOf<TimeSlot?>(null) }
    var noteText by remember(activeLog.dateString) { mutableStateOf(activeLog.note ?: "") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WorkTheme.SlateBackground,
        contentColor = WorkTheme.TextPrimary,
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Work Hours",
                            fontWeight = FontWeight.ExtraBold,
                            color = WorkTheme.TextPrimary,
                            style = MaterialTheme.typography.headlineLarge,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = "Auto-calculating your shift durations",
                            color = WorkTheme.TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.selectToToday() },
                        modifier = Modifier.clip(CircleShape).background(WorkTheme.SlateSurface)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = "Jump to Today",
                            tint = WorkTheme.BlueAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = WorkTheme.SlateBackground,
                    titleContentColor = WorkTheme.TextPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive Week/Date Picker
            DateNavigationRibbon(
                selectedDate = selectedDate,
                onDateSelected = { viewModel.selectDate(it) }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Feature Card: Automatic Duration Calculator
                item {
                    DurationHeroCard(workLog = activeLog)
                }

                // AM / PM Check-ins Quick Punch Cards
                item {
                    CheckInGrid(
                        workLog = activeLog,
                        onPunchAmIn = { viewModel.punchAmIn() },
                        onPunchAmOut = { viewModel.punchAmOut() },
                        onPunchPmIn = { viewModel.punchPmIn() },
                        onPunchPmOut = { viewModel.punchPmOut() },
                        onEditSlot = { showTimeEditDialogFor = it }
                    )
                }

                // Daily Note Description input
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = WorkTheme.SlateSurface,
                            contentColor = WorkTheme.TextPrimary
                        ),
                        border = BorderStroke(1.dp, WorkTheme.SlateBorder),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EditNote,
                                        contentDescription = "Notes icon",
                                        tint = WorkTheme.IndigoAccent
                                    )
                                    Text(
                                        text = "Daily Tasks & Notes",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WorkTheme.TextPrimary
                                    )
                                }
                                if (noteText.trim() != (activeLog.note ?: "").trim()) {
                                    Button(
                                        onClick = {
                                            viewModel.updateNote(noteText)
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WorkTheme.IndigoAccent,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            TextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                placeholder = {
                                    Text("E.g., Finalized UI designs, checked code updates", color = WorkTheme.TextSecondary, fontSize = 14.sp)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = WorkTheme.TextPrimary,
                                    unfocusedTextColor = WorkTheme.TextPrimary,
                                    cursorColor = WorkTheme.IndigoAccent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedPlaceholderColor = WorkTheme.TextSecondary,
                                    unfocusedPlaceholderColor = WorkTheme.TextSecondary
                                ),
                                maxLines = 3,
                                keyboardOptions = KeyboardOptions.Default.copy(
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Text
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        viewModel.updateNote(noteText)
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                    }
                                )
                            )
                        }
                    }
                }

                // Stats Dashboard Row
                item {
                    StatsDashboard(workLogs = allLogs)
                }

                // Work Log History List Title
                item {
                    Text(
                        text = "Your Working History",
                        fontWeight = FontWeight.Bold,
                        color = WorkTheme.TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Empty state or historical records
                if (allLogs.isEmpty()) {
                    item {
                        EmptyHistoryPlaceholder()
                    }
                } else {
                    items(allLogs) { log ->
                        HistoryItem(
                            log = log,
                            isSelected = log.dateString == selectedDate.toString(),
                            onSelect = {
                                try {
                                    val date = LocalDate.parse(log.dateString)
                                    viewModel.selectDate(date)
                                } catch (e: Exception) {
                                    // Fallback if parsing error
                                }
                            },
                            onDelete = { viewModel.deleteLog(log.dateString) }
                        )
                    }
                }
            }
        }
    }

    // Modal Edit Time Dialog
    showTimeEditDialogFor?.let { slot ->
        val currentTypedValue = when (slot) {
            TimeSlot.AM_IN -> activeLog.amIn
            TimeSlot.AM_OUT -> activeLog.amOut
            TimeSlot.PM_IN -> activeLog.pmIn
            TimeSlot.PM_OUT -> activeLog.pmOut
        }
        ManualTimeEditDialog(
            title = when (slot) {
                TimeSlot.AM_IN -> "Morning [AM] Time IN"
                TimeSlot.AM_OUT -> "Morning [AM] Time OUT"
                TimeSlot.PM_IN -> "Afternoon [PM] Time IN"
                TimeSlot.PM_OUT -> "Afternoon [PM] Time OUT"
            },
            initialTime = currentTypedValue,
            onDismiss = { showTimeEditDialogFor = null },
            onDelete = {
                when (slot) {
                    TimeSlot.AM_IN -> viewModel.updateAmIn(null)
                    TimeSlot.AM_OUT -> viewModel.updateAmOut(null)
                    TimeSlot.PM_IN -> viewModel.updatePmIn(null)
                    TimeSlot.PM_OUT -> viewModel.updatePmOut(null)
                }
                showTimeEditDialogFor = null
            },
            onConfirm = { newTime ->
                when (slot) {
                    TimeSlot.AM_IN -> viewModel.updateAmIn(newTime)
                    TimeSlot.AM_OUT -> viewModel.updateAmOut(newTime)
                    TimeSlot.PM_IN -> viewModel.updatePmIn(newTime)
                    TimeSlot.PM_OUT -> viewModel.updatePmOut(newTime)
                }
                showTimeEditDialogFor = null
            }
        )
    }
}

// ---------------- UI COMPONENTS ----------------

enum class TimeSlot { AM_IN, AM_OUT, PM_IN, PM_OUT }

@Composable
fun DateNavigationRibbon(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val weekDays = remember(selectedDate) {
        (-3..3).map { selectedDate.plusDays(it.toLong()) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(WorkTheme.SlateBackground)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Simple day shift buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onDateSelected(selectedDate.minusDays(1)) },
                modifier = Modifier.size(32.dp).background(WorkTheme.SlateSurface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Day",
                    tint = WorkTheme.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            val friendlyHeader = remember(selectedDate) {
                val dayOfWeek = selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                val month = selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                val day = selectedDate.dayOfMonth
                val year = selectedDate.year
                "$dayOfWeek, $month $day $year"
            }

            Text(
                text = friendlyHeader,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = WorkTheme.TextPrimary,
                textAlign = TextAlign.Center
            )

            IconButton(
                onClick = { onDateSelected(selectedDate.plusDays(1)) },
                modifier = Modifier.size(32.dp).background(WorkTheme.SlateSurface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Day",
                    tint = WorkTheme.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Horizontal week scroller
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(weekDays) { date ->
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()
                val dayNumber = date.dayOfMonth.toString()
                val dayNameStr = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

                Column(
                    modifier = Modifier
                        .width(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when {
                                isSelected -> WorkTheme.BlueAccent
                                isToday -> WorkTheme.SlateSurface
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onDateSelected(date) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = dayNameStr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) WorkTheme.SlateBackground else WorkTheme.TextSecondary
                    )
                    Text(
                        text = dayNumber,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) WorkTheme.SlateBackground else WorkTheme.TextPrimary
                    )
                    if (isToday && !isSelected) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(WorkTheme.BlueAccent, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DurationHeroCard(workLog: WorkLog) {
    val totalMinutes = workLog.getTotalMinutes()
    val completedHours = workLog.getTotalDurationDecimal()
    val percentage = (completedHours / 8.0).coerceIn(0.0, 2.0).toFloat()
    val animatedProgress by animateFloatAsState(targetValue = percentage, label = "progress")

    // Modern card styled with Clean Minimalism lavender colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = WorkTheme.LightPurpleBg
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TOTAL WORK DURATION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WorkTheme.BlueAccent,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = workLog.getTotalDurationString(),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = WorkTheme.DeepPurpleText,
                        letterSpacing = (-0.5).sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                // Beautiful visual graphic circle representing current work day target progress
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(76.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxSize(),
                        color = WorkTheme.BlueAccent,
                        trackColor = Color.White.copy(alpha = 0.6f),
                        strokeWidth = 8.dp,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.0f%%", percentage * 100),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = WorkTheme.DeepPurpleText
                        )
                        Text(
                            text = "of 8h",
                            fontSize = 10.sp,
                            color = WorkTheme.DeepPurpleText.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Summary grid displaying hours detail
            HorizontalDivider(color = WorkTheme.DeepPurpleText.copy(alpha = 0.15f), thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(WorkTheme.YellowAccent))
                            Text("AM Shift", style = MaterialTheme.typography.bodySmall, color = WorkTheme.DeepPurpleText)
                        }
                        Text(
                            text = if (workLog.getAmMinutes() > 0) "${workLog.amIn} - ${workLog.amOut}" else "--:--",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkTheme.DeepPurpleText
                        )
                        Text(
                            text = workLog.getAmDurationString(),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            color = WorkTheme.YellowAccent
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(WorkTheme.IndigoAccent))
                            Text("PM Shift", style = MaterialTheme.typography.bodySmall, color = WorkTheme.DeepPurpleText)
                        }
                        Text(
                            text = if (workLog.getPmMinutes() > 0) "${workLog.pmIn} - ${workLog.pmOut}" else "--:--",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkTheme.DeepPurpleText
                        )
                        Text(
                            text = workLog.getPmDurationString(),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            color = WorkTheme.IndigoAccent
                        )
                    }
                }

                // Mini indicator of work progress
                if (totalMinutes > 0) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = if (percentage >= 1.0f) "Goal Reached" else "Progressing",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = WorkTheme.DeepPurpleText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckInGrid(
    workLog: WorkLog,
    onPunchAmIn: () -> Unit,
    onPunchAmOut: () -> Unit,
    onPunchPmIn: () -> Unit,
    onPunchPmOut: () -> Unit,
    onEditSlot: (TimeSlot) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Morning Card
        ShiftCard(
            title = "Morning Shift (AM)",
            icon = Icons.Filled.WbSunny,
            iconTint = WorkTheme.YellowAccent,
            inTime = workLog.amIn,
            outTime = workLog.amOut,
            onPunchIn = onPunchAmIn,
            onPunchOut = onPunchAmOut,
            onEditIn = { onEditSlot(TimeSlot.AM_IN) },
            onEditOut = { onEditSlot(TimeSlot.AM_OUT) },
            durationString = workLog.getAmDurationString()
        )

        // Afternoon Card
        ShiftCard(
            title = "Afternoon Shift (PM)",
            icon = Icons.Filled.NightsStay,
            iconTint = WorkTheme.IndigoAccent,
            inTime = workLog.pmIn,
            outTime = workLog.pmOut,
            onPunchIn = onPunchPmIn,
            onPunchOut = onPunchPmOut,
            onEditIn = { onEditSlot(TimeSlot.PM_IN) },
            onEditOut = { onEditSlot(TimeSlot.PM_OUT) },
            durationString = workLog.getPmDurationString()
        )
    }
}

@Composable
fun ShiftCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    inTime: String?,
    outTime: String?,
    onPunchIn: () -> Unit,
    onPunchOut: () -> Unit,
    onEditIn: () -> Unit,
    onEditOut: () -> Unit,
    durationString: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = WorkTheme.SlateSurface),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, WorkTheme.SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(WorkTheme.LightPurpleBg)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = WorkTheme.BlueAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = title,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkTheme.TextPrimary
                    )
                }
                Text(
                    text = durationString,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WorkTheme.BlueAccent
                )
            }

            // Puncher rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // In button
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TIME IN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WorkTheme.TextSecondary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(BorderStroke(1.dp, WorkTheme.InnerBorder), RoundedCornerShape(16.dp))
                            .clickable { onEditIn() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = inTime ?: "--:--",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = if (inTime != null) WorkTheme.TextPrimary else WorkTheme.TextSecondary
                        )
                        IconButton(
                            onClick = onPunchIn,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Punch current time in",
                                tint = WorkTheme.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Out button
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "TIME OUT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WorkTheme.TextSecondary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(BorderStroke(1.dp, WorkTheme.InnerBorder), RoundedCornerShape(16.dp))
                            .clickable { onEditOut() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = outTime ?: "--:--",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = if (outTime != null) WorkTheme.TextPrimary else WorkTheme.TextSecondary
                        )
                        IconButton(
                            onClick = onPunchOut,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Punch current time out",
                                tint = WorkTheme.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsDashboard(workLogs: List<WorkLog>) {
    val totalDays = workLogs.count { it.getTotalMinutes() > 0 }
    val totalHours = workLogs.sumOf { it.getTotalDurationDecimal() }
    val avgHours = if (totalDays > 0) totalHours / totalDays else 0.0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            title = "Days Logged",
            value = totalDays.toString(),
            icon = Icons.Default.CalendarToday,
            iconTint = WorkTheme.BlueAccent,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Total Hours",
            value = String.format("%.1f h", totalHours),
            icon = Icons.Default.Timeline,
            iconTint = WorkTheme.GreenAccent,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "Daily Average",
            value = String.format("%.1f h", avgHours),
            icon = Icons.Default.QueryStats,
            iconTint = WorkTheme.YellowAccent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = WorkTheme.SlateSurface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
                Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = WorkTheme.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = WorkTheme.TextPrimary
            )
        }
    }
}

@Composable
fun HistoryItem(
    log: WorkLog,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val isToday = log.dateString == LocalDate.now().toString()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        border = if (isSelected) BorderStroke(1.5.dp, WorkTheme.BlueAccent) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) WorkTheme.SlateSurface else WorkTheme.SlateSurface.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = friendlyDateString(log.dateString),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WorkTheme.TextPrimary
                    )
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(WorkTheme.BlueAccent.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Today", fontSize = 9.sp, fontWeight = FontWeight.Black, color = WorkTheme.BlueAccent)
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (log.amIn != null || log.amOut != null) {
                        Text(
                            text = "AM: ${log.amIn ?: "???"}-${log.amOut ?: "???"}",
                            fontSize = 11.sp,
                            color = WorkTheme.YellowAccent
                        )
                    }
                    if (log.pmIn != null || log.pmOut != null) {
                        Text(
                            text = "PM: ${log.pmIn ?: "???"}-${log.pmOut ?: "???"}",
                            fontSize = 11.sp,
                            color = WorkTheme.IndigoAccent
                        )
                    }
                }

                if (!log.note.isNullOrBlank()) {
                    Text(
                        text = log.note,
                        fontSize = 12.sp,
                        color = WorkTheme.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = log.getTotalDurationString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = WorkTheme.GreenAccent,
                    modifier = Modifier.padding(end = 6.dp)
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete log entry",
                        tint = WorkTheme.RedAccent.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyHistoryPlaceholder() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = WorkTheme.SlateSurface.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = null,
                tint = WorkTheme.TextSecondary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "No recorded shifts yet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = WorkTheme.TextPrimary
            )
            Text(
                text = "Punch In or IN/OUT times above to automatically create your first workday entry.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkTheme.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ManualTimeEditDialog(
    title: String,
    initialTime: String?,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val hh = initialTime?.substringBefore(":")?.toIntOrNull() ?: 8
    val mm = initialTime?.substringAfter(":")?.toIntOrNull() ?: 0

    var hour by remember { mutableStateOf(hh.coerceIn(0, 23)) }
    var minute by remember { mutableStateOf((mm / 5 * 5).coerceIn(0, 55)) } // Align step-wise defaults

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = WorkTheme.SlateSurface),
            border = BorderStroke(1.dp, WorkTheme.SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkTheme.TextPrimary
                )

                // Time selector widget
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hour selector
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { hour = (hour + 1) % 24 },
                            modifier = Modifier.background(WorkTheme.SlateBackground, CircleShape).size(36.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropUp, "Increment hour", tint = WorkTheme.BlueAccent)
                        }
                        Text(
                            text = String.format("%02d", hour),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = WorkTheme.TextPrimary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        IconButton(
                            onClick = { hour = if (hour == 0) 23 else hour - 1 },
                            modifier = Modifier.background(WorkTheme.SlateBackground, CircleShape).size(36.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropDown, "Decrement hour", tint = WorkTheme.BlueAccent)
                        }
                    }

                    Text(text = ":", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = WorkTheme.TextPrimary)

                    // Minute selector
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { minute = (minute + 5) % 60 },
                            modifier = Modifier.background(WorkTheme.SlateBackground, CircleShape).size(36.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropUp, "Increment minute", tint = WorkTheme.BlueAccent)
                        }
                        Text(
                            text = String.format("%02d", minute),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = WorkTheme.TextPrimary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        IconButton(
                            onClick = { minute = if (minute < 5) 55 else minute - 5 },
                            modifier = Modifier.background(WorkTheme.SlateBackground, CircleShape).size(36.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropDown, "Decrement minute", tint = WorkTheme.BlueAccent)
                        }
                    }
                }

                // Quick presets row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            val now = LocalTime.now()
                            hour = now.hour
                            minute = now.minute
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WorkTheme.SlateBackground),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Use Current", fontSize = 11.sp, color = WorkTheme.BlueAccent)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (initialTime != null) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(contentColor = WorkTheme.RedAccent)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Clear")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = WorkTheme.TextSecondary)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = { onConfirm(String.format("%02d:%02d", hour, minute)) },
                            colors = ButtonDefaults.buttonColors(containerColor = WorkTheme.BlueAccent, contentColor = WorkTheme.SlateBackground)
                        ) {
                            Text("Set", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------------- LOCAL HELPER ----------------
private fun friendlyDateString(dateStr: String): String {
    return try {
        val parsed = LocalDate.parse(dateStr)
        val month = parsed.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        val day = parsed.dayOfMonth
        val year = parsed.year
        "$month $day, $year"
    } catch (e: Exception) {
        dateStr
    }
}
