package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Medicine
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.Outline
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceVariant

data class CalendarDay(
    val dayOfWeek: String,
    val dayNumber: Int,
    val isToday: Boolean = false
)

@Composable
fun ScheduleTimelineScreen(
    medicines: List<Medicine>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onAddDoseClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val weekDays = listOf(
        CalendarDay("M", 22),
        CalendarDay("T", 23),
        CalendarDay("W", 24, isToday = true),
        CalendarDay("T", 25),
        CalendarDay("F", 26),
        CalendarDay("S", 27),
        CalendarDay("S", 28)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("schedule_timeline_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp).testTag("back_to_today_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Schedule Calendar",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onAddDoseClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = OnPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("add_dose_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Dose",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Dose",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Weekly Date Strip
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_date_strip"),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(weekDays) { day ->
                    val isSelected = selectedDay == day.dayNumber
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) PrimaryBlue else SurfaceContainerLow)
                            .clickable { onSelectDay(day.dayNumber) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.dayOfWeek,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (isSelected) OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${day.dayNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = if (isSelected) OnPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Timeline Time Slots
        item {
            Text(
                text = "Time Slots Timeline",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Timeline items
        item {
            TimelineSlotItem(
                slotLabel = "MORNING • 08:00 AM",
                slotColor = PrimaryBlue,
                medicineName = "Paracetamol",
                medicineDetail = "500mg • 1 Tablet • After Food",
                isLast = false
            )
        }

        item {
            TimelineSlotItem(
                slotLabel = "AFTERNOON • 01:00 PM",
                slotColor = SecondaryTeal,
                medicineName = "Vitamin D3",
                medicineDetail = "1000 IU • 1 Capsule • With Breakfast",
                isLast = false
            )
        }

        item {
            TimelineSlotItem(
                slotLabel = "EVENING • 08:00 PM",
                slotColor = Outline,
                medicineName = "Magnesium Glycinate",
                medicineDetail = "200mg • 1 Tablet • Before Bed",
                isLast = false
            )
        }

        item {
            TimelineSlotItem(
                slotLabel = "NIGHT • 09:00 PM",
                slotColor = Outline,
                medicineName = "Aspirin",
                medicineDetail = "81mg • 1 Tablet • With Water",
                isLast = true
            )
        }

        // Custom added medicines in timeline
        val extraMeds = medicines.filter { it.id > 4 }
        if (extraMeds.isNotEmpty()) {
            items(extraMeds) { med ->
                TimelineSlotItem(
                    slotLabel = "${med.timeSlot} • ${med.scheduledTime}",
                    slotColor = PrimaryBlue,
                    medicineName = med.name,
                    medicineDetail = "${med.dosage} • ${med.instructions}",
                    isLast = false
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TimelineSlotItem(
    slotLabel: String,
    slotColor: Color,
    medicineName: String,
    medicineDetail: String,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Indicator column with line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(slotColor)
                    .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(90.dp)
                        .background(PrimaryBlue.copy(alpha = 0.25f))
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = slotLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = slotColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceContainerLowest)
                    .border(
                        1.dp,
                        SurfaceVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = medicineName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = medicineDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
