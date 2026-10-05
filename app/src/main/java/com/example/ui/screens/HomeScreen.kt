package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Medicine
import com.example.ui.components.MedicineCard
import com.example.ui.components.NotificationBanner
import com.example.ui.components.OverviewCards
import com.example.ui.components.dashedBorder
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SurfaceContainerLow

@Composable
fun HomeScreen(
    medicines: List<Medicine>,
    totalDoses: Int,
    takenDoses: Int,
    isBannerVisible: Boolean,
    onDismissBanner: () -> Unit,
    onMarkTaken: (Medicine) -> Unit,
    onSkipDose: (Medicine) -> Unit,
    onUndoDose: (Medicine) -> Unit,
    onAddMedicineClick: () -> Unit,
    onViewAllClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("home_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Notification Banner
        if (isBannerVisible) {
            item(key = "banner") {
                NotificationBanner(
                    visible = isBannerVisible,
                    title = "Upcoming Dose in 15 mins",
                    message = "Paracetamol 500mg with water after light breakfast.",
                    onDismiss = onDismissBanner
                )
            }
        }

        // Today's Overview Statistics
        item(key = "overview") {
            OverviewCards(
                totalDoses = totalDoses,
                takenDoses = takenDoses,
                formattedDate = "Oct 24, 2023"
            )
        }

        // Today's Medicines Header
        item(key = "medicines_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Medicines",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PrimaryBlue,
                    modifier = Modifier
                        .clickable { onViewAllClick() }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                        .testTag("view_all_button")
                )
            }
        }

        // List of Medicine Cards
        items(
            items = medicines,
            key = { it.id }
        ) { medicine ->
            MedicineCard(
                medicine = medicine,
                onMarkTaken = { onMarkTaken(medicine) },
                onSkip = { onSkipDose(medicine) },
                onUndo = { onUndoDose(medicine) }
            )
        }

        // Add Medicine Quick Action Card (Dashed Border)
        item(key = "add_medicine_button") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerLow.copy(alpha = 0.5f))
                    .dashedBorder(
                        color = OutlineVariant,
                        strokeWidth = 2.dp,
                        cornerRadius = 16.dp,
                        dashLength = 8.dp,
                        gapLength = 6.dp
                    )
                    .clickable { onAddMedicineClick() }
                    .padding(vertical = 16.dp, horizontal = 16.dp)
                    .testTag("add_medicine_quick_card"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Add New Medicine",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add New Medicine",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = PrimaryBlue
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
