package com.saniya.weathersnap.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.saniya.weathersnap.data.local.entity.ReportEntity
import com.saniya.weathersnap.ui.theme.*
import com.saniya.weathersnap.viewmodel.SavedReportsViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SavedReportsScreen(
    viewModel: SavedReportsViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val reports by viewModel.reports.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(TopCardGradientStart, TopCardGradientEnd)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            text = "Saved Reports",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryLime
                        )
                        Text(
                            text = "${reports.size} report${if (reports.size != 1) "s" else ""} stored locally",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnPrimaryLime.copy(alpha = 0.7f)
                        )
                    }
                    Button(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterEnd),
                        colors = ButtonDefaults.buttonColors(containerColor = OnPrimaryLime),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Back", fontSize = 12.sp, color = PrimaryLime)
                    }
                }
            }

            if (reports.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No reports found", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(reports) { report ->
                        SavedReportItem(report)
                    }
                }
            }
        }
    }
}

@Composable
fun SavedReportItem(report: ReportEntity) {
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val dateString = sdf.format(Date(report.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = report.imagePath,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(report.cityName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(report.condition, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    Text(dateString, color = TextSecondary.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                }
                Surface(
                    color = Color(0xFF2C311F),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${report.temperature.toInt()}°C",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryLime
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SizeInfoBox("Original", "${report.originalSize / 1024} KB", Color(0xFF795548).copy(alpha = 0.3f), Color(0xFFD7CCC8), Modifier.weight(1f))
                SizeInfoBox("Compressed", "${report.compressedSize / 1024} KB", Color(0xFF00796B).copy(alpha = 0.3f), Color(0xFFB2DFDB), Modifier.weight(1f))
            }

            if (report.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = SurfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        report.notes,
                        modifier = Modifier.padding(12.dp),
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun SizeInfoBox(label: String, value: String, bgColor: Color, textColor: Color, modifier: Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 60.dp),
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = textColor.copy(alpha = 0.7f),
                fontSize = 10.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                softWrap = true
            )
        }
    }
}
