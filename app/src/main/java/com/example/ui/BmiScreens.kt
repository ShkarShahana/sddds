package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BmiEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

import androidx.compose.ui.platform.LocalContext
import com.example.util.BmiPdfExporter
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.graphics.Path

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiApp(viewModel: BmiViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val history by viewModel.history.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BMI Calculator") },
                actions = {
                    if (selectedTab == 1 && history.isNotEmpty()) {
                        IconButton(onClick = { BmiPdfExporter.exportToPdfAndShare(context, history) }) {
                            Icon(Icons.Default.Share, contentDescription = "Export to PDF")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)) {
            AnimatedContent(targetState = selectedTab, label = "ScreenTransition") { tab ->
                if (tab == 1) {
                    BmiHistoryScreen(viewModel)
                } else {
                    BmiCalculatorScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun BmiCalculatorScreen(viewModel: BmiViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GenderToggle(
            isMale = uiState.isMale,
            onToggle = { viewModel.setGender(it) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        UnitToggle(
            isMetric = uiState.isMetric,
            onToggle = { viewModel.setUnitSystem(it) }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (uiState.isMetric) {
            MetricInput(
                weight = uiState.weightKg,
                onWeightChange = viewModel::updateMetricWeight,
                height = uiState.heightCm,
                onHeightChange = viewModel::updateMetricHeight
            )
        } else {
            ImperialInput(
                weight = uiState.weightLbs,
                onWeightChange = viewModel::updateImperialWeight,
                height = uiState.heightInches,
                onHeightChange = viewModel::updateImperialHeight
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = uiState.age,
                onValueChange = viewModel::updateAge,
                label = { Text("Age (years)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )
            
            // Simple Activity Level Selection
            var expanded by remember { mutableStateOf(false) }
            val activityLevels = listOf(
                1.2f to "Sedentary",
                1.375f to "Lightly Active",
                1.55f to "Moderately Active",
                1.725f to "Very Active",
                1.9f to "Super Active"
            )
            val currentActivityName = activityLevels.find { it.first == uiState.activityLevel }?.second ?: "Sedentary"
            
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = currentActivityName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Activity") },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth().clickable { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    activityLevels.forEach { (level, name) ->
                        DropdownMenuItem(
                            text = { Text(name, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                viewModel.updateActivityLevel(level)
                                expanded = false
                            }
                        )
                    }
                }
                // Invisible box to catch clicks
                Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = uiState.targetWeight,
            onValueChange = viewModel::updateTargetWeight,
            label = { Text(if (uiState.isMetric) "Target Weight (kg)" else "Target Weight (lbs)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        uiState.currentBmi?.let { bmi ->
            BmiResultGauge(bmi)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (uiState.targetWeight.isNotBlank()) {
                val currentWeight = if (uiState.isMetric) uiState.weightKg.toDoubleOrNull() else uiState.weightLbs.toDoubleOrNull()
                val targetWeightNum = uiState.targetWeight.toDoubleOrNull()
                
                if (currentWeight != null && targetWeightNum != null) {
                    val unit = if (uiState.isMetric) "kg" else "lbs"
                    val diff = kotlin.math.abs(currentWeight - targetWeightNum)
                    val isGoalReached = currentWeight <= targetWeightNum && (currentWeight < targetWeightNum || currentWeight == targetWeightNum) // simple logic
                    // let's just make it a simple progress bar (assume starting weight is 10% above target if losing, etc. We just show difference)
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TARGET WEIGHT GOAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val statusText = if (currentWeight > targetWeightNum) "To lose: ${String.format("%.1f", diff)} $unit" 
                                             else if (currentWeight < targetWeightNum) "To gain: ${String.format("%.1f", diff)} $unit"
                                             else "Goal Reached!"
                                             
                            Text(statusText, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // A simple progress bar based on difference, just visual
                            val progress = if (currentWeight == targetWeightNum) 1f else if (diff < 10) 1f - (diff / 10f).toFloat() else 0.1f
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            if (uiState.minIdealWeight != null && uiState.maxIdealWeight != null) {
                val unit = if (uiState.isMetric) "kg" else "lbs"
                val minW = if (uiState.isMetric) uiState.minIdealWeight!! else uiState.minIdealWeight!! / 0.453592
                val maxW = if (uiState.isMetric) uiState.maxIdealWeight!! else uiState.maxIdealWeight!! / 0.453592
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("IDEAL WEIGHT RANGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${String.format("%.1f", minW)} - ${String.format("%.1f", maxW)} $unit", fontSize = 24.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            if (uiState.bmr != null && uiState.tdee != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BMR", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${String.format("%.0f", uiState.bmr)}", fontSize = 20.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurface)
                            Text("kcal/day", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TDEE", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${String.format("%.0f", uiState.tdee)}", fontSize = 20.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurface)
                            Text("kcal/day", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                if (uiState.bodyFatPercentage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EST. BODY FAT %", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${String.format("%.1f", uiState.bodyFatPercentage)}%", fontSize = 24.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = { viewModel.saveCurrentBmi() },
                modifier = Modifier.fillMaxWidth().testTag("save_btn")
            ) {
                Text("Save to History")
            }
        }
    }
}

@Composable
fun GenderToggle(isMale: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        ToggleButton(
            text = "Male",
            isSelected = isMale,
            onClick = { onToggle(true) },
            modifier = Modifier.weight(1f)
        )
        ToggleButton(
            text = "Female",
            isSelected = !isMale,
            onClick = { onToggle(false) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun UnitToggle(isMetric: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        ToggleButton(
            text = "Metric",
            isSelected = isMetric,
            onClick = { onToggle(true) },
            modifier = Modifier.weight(1f)
        )
        ToggleButton(
            text = "Imperial",
            isSelected = !isMetric,
            onClick = { onToggle(false) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ToggleButton(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val backgroundColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "BgColor"
    )
    val contentColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "ContentColor"
    )
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = contentColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MetricInput(
    weight: String, onWeightChange: (String) -> Unit,
    height: String, onHeightChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = weight,
            onValueChange = onWeightChange,
            label = { Text("Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = height,
            onValueChange = onHeightChange,
            label = { Text("Height (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ImperialInput(
    weight: String, onWeightChange: (String) -> Unit,
    height: String, onHeightChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = weight,
            onValueChange = onWeightChange,
            label = { Text("Weight (lbs)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = height,
            onValueChange = onHeightChange,
            label = { Text("Height (in)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

fun getBmiCategory(bmi: Double): Pair<String, Color> {
    return when {
        bmi < 18.5 -> "Underweight" to BmiUnderweight
        bmi < 25.0 -> "Normal" to BmiNormal
        bmi < 30.0 -> "Overweight" to BmiOverweight
        else -> "Obese" to BmiObese
    }
}

@Composable
fun BmiResultGauge(bmi: Double) {
    val (category, color) = getBmiCategory(bmi)
    val animatedColor by animateColorAsState(color, label = "GaugeColor")
    
    // Calculate angle for gauge needle (15 to 40 BMI maps to 0 to 180 degrees)
    val clampedBmi = bmi.coerceIn(15.0, 40.0)
    val percentage = ((clampedBmi - 15.0) / (40.0 - 15.0)).toFloat()
    val animatedPercentage by animateFloatAsState(percentage, label = "NeedleAngle")
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp).fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(200.dp, 100.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 16.dp.toPx()
                    
                    // Draw gauge background tracks
                    drawArc(
                        color = BmiUnderweight.copy(alpha = 0.3f), // Underweight
                        startAngle = 180f,
                        sweepAngle = 25.2f, // (18.5-15)/(40-15) * 180 = 25.2
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        size = Size(size.width, size.width)
                    )
                    drawArc(
                        color = BmiNormal.copy(alpha = 0.3f), // Normal
                        startAngle = 180f + 25.2f,
                        sweepAngle = 46.8f, // (25-18.5)/25 * 180 = 46.8
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        size = Size(size.width, size.width)
                    )
                    drawArc(
                        color = BmiOverweight.copy(alpha = 0.3f), // Overweight
                        startAngle = 180f + 72f,
                        sweepAngle = 36f, // (30-25)/25 * 180 = 36
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        size = Size(size.width, size.width)
                    )
                    drawArc(
                        color = BmiObese.copy(alpha = 0.3f), // Obese
                        startAngle = 180f + 108f,
                        sweepAngle = 72f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        size = Size(size.width, size.width)
                    )

                    // Draw Needle
                    val radius = size.width / 2
                    val angle = (180 + animatedPercentage * 180) * (PI / 180f)
                    val needleEnd = Offset(
                        x = radius + (radius - 20.dp.toPx()) * cos(angle).toFloat(),
                        y = radius + (radius - 20.dp.toPx()) * sin(angle).toFloat()
                    )
                    
                    drawLine(
                        color = onSurfaceColor,
                        start = Offset(radius, radius),
                        end = needleEnd,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    
                    drawCircle(
                        color = onSurfaceColor,
                        radius = 8.dp.toPx(),
                        center = Offset(radius, radius)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "YOUR RESULT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = String.format(Locale.getDefault(), "%.1f", bmi),
                fontSize = 72.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(animatedColor.copy(alpha = 0.15f))
                    .border(1.dp, animatedColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = category.uppercase(Locale.getDefault()),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = animatedColor
                )
            }
        }
    }
}

@Composable
fun BmiHistoryScreen(viewModel: BmiViewModel) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    
    if (history.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No history yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (history.size > 1) {
                    BmiTrendChart(history.reversed())
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            items(history, key = { it.id }) { item ->
                HistoryItemRow(
                    item = item,
                    onDelete = { viewModel.deleteHistoryItem(item.id) }
                )
            }
        }
    }
}

@Composable
fun BmiTrendChart(history: List<BmiEntity>) {
    val maxBmi = (history.maxOfOrNull { it.bmi } ?: 30.0).coerceAtLeast(30.0)
    val minBmi = (history.minOfOrNull { it.bmi } ?: 15.0).coerceAtMost(15.0)
    val averageBmi = history.map { it.bmi }.average()
    
    Card(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("BMI TREND", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            
            val lineColor = MaterialTheme.colorScheme.primary
            val averageLineColor = MaterialTheme.colorScheme.onSurfaceVariant
            
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val pointSpacing = if (history.size > 1) width / (history.size - 1) else width
                
                val range = maxBmi - minBmi
                
                val points = history.mapIndexed { index, item ->
                    val x = index * pointSpacing
                    val y = height - ((item.bmi - minBmi) / range * height).toFloat()
                    Offset(x, y)
                }
                
                // Draw average line
                val avgY = height - ((averageBmi - minBmi) / range * height).toFloat()
                drawLine(
                    color = averageLineColor.copy(alpha = 0.5f),
                    start = Offset(0f, avgY),
                    end = Offset(width, avgY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                
                val path = Path()
                points.forEachIndexed { index, point ->
                    if (index == 0) {
                        path.moveTo(point.x, point.y)
                    } else {
                        val prev = points[index - 1]
                        val controlX1 = (prev.x + point.x) / 2
                        val controlY1 = prev.y
                        val controlX2 = (prev.x + point.x) / 2
                        val controlY2 = point.y
                        path.cubicTo(controlX1, controlY1, controlX2, controlY2, point.x, point.y)
                    }
                }
                
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                
                points.forEach { point ->
                    drawCircle(
                        color = lineColor,
                        radius = 4.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = Color(0xFF2B2930), // surface color matching
                        radius = 2.dp.toPx(),
                        center = point
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemRow(item: BmiEntity, onDelete: () -> Unit) {
    val (category, color) = getBmiCategory(item.bmi)
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(item.timestamp))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%.1f", item.bmi),
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(category, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                val unitStr = if (item.isMetric) "kg, cm" else "lbs, in"
                val genderStr = if (item.isMale) "Male" else "Female"
                val w = if (item.isMetric) item.weight else item.weight / 0.453592
                val h = if (item.isMetric) item.height else item.height / 2.54
                Text(
                    text = String.format(Locale.getDefault(), "%s • %.1f %s • %.1f %s", genderStr, w, unitStr.split(",")[0], h, unitStr.split(",")[1].trim()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dateString,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
