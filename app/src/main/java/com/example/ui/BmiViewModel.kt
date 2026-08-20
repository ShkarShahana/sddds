package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BmiEntity
import com.example.data.BmiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class BmiUiState(
    val isMetric: Boolean = true,
    val isMale: Boolean = true,
    val age: String = "25",
    val activityLevel: Float = 1.2f, // Sedentary by default
    val weightKg: String = "70",
    val heightCm: String = "170",
    val weightLbs: String = "154",
    val heightInches: String = "67",
    val currentBmi: Double? = null,
    val bmr: Double? = null,
    val tdee: Double? = null,
    val minIdealWeight: Double? = null,
    val maxIdealWeight: Double? = null,
    val targetWeight: String = "",
    val bodyFatPercentage: Double? = null
)

class BmiViewModel(private val repository: BmiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BmiUiState())
    val uiState: StateFlow<BmiUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<BmiEntity>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        calculateBmi()
    }

    fun setUnitSystem(isMetric: Boolean) {
        _uiState.update { it.copy(isMetric = isMetric) }
        calculateBmi()
    }

    fun setGender(isMale: Boolean) {
        _uiState.update { it.copy(isMale = isMale) }
        calculateBmi()
    }
    
    fun updateAge(age: String) {
        _uiState.update { it.copy(age = age) }
        calculateBmi()
    }
    
    fun updateActivityLevel(level: Float) {
        _uiState.update { it.copy(activityLevel = level) }
        calculateBmi()
    }

    fun updateTargetWeight(weight: String) {
        _uiState.update { it.copy(targetWeight = weight) }
    }

    fun updateMetricWeight(weight: String) {
        _uiState.update { it.copy(weightKg = weight) }
        calculateBmi()
    }

    fun updateMetricHeight(height: String) {
        _uiState.update { it.copy(heightCm = height) }
        calculateBmi()
    }

    fun updateImperialWeight(weight: String) {
        _uiState.update { it.copy(weightLbs = weight) }
        calculateBmi()
    }

    fun updateImperialHeight(height: String) {
        _uiState.update { it.copy(heightInches = height) }
        calculateBmi()
    }

    private fun calculateBmi() {
        val state = _uiState.value
        
        var weightKg: Double? = null
        var heightCm: Double? = null
        var heightM: Double? = null
        
        val bmi = if (state.isMetric) {
            weightKg = state.weightKg.toDoubleOrNull()
            heightCm = state.heightCm.toDoubleOrNull()
            if (weightKg != null && heightCm != null && heightCm > 0) {
                heightM = heightCm / 100.0
                weightKg / (heightM * heightM)
            } else null
        } else {
            val weightLbs = state.weightLbs.toDoubleOrNull()
            val heightIn = state.heightInches.toDoubleOrNull()
            if (weightLbs != null && heightIn != null && heightIn > 0) {
                weightKg = weightLbs * 0.453592
                heightCm = heightIn * 2.54
                heightM = heightCm / 100.0
                703.0 * (weightLbs / (heightIn * heightIn))
            } else null
        }
        
        val age = state.age.toIntOrNull()
        
        var bmr: Double? = null
        var tdee: Double? = null
        if (weightKg != null && heightCm != null && age != null && age > 0) {
            // Mifflin-St Jeor Equation
            bmr = if (state.isMale) {
                (10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5
            } else {
                (10 * weightKg) + (6.25 * heightCm) - (5 * age) - 161
            }
            tdee = bmr * state.activityLevel
        }
        
        var minIdealWeightKg: Double? = null
        var maxIdealWeightKg: Double? = null
        if (heightM != null) {
            minIdealWeightKg = 18.5 * (heightM * heightM)
            maxIdealWeightKg = 24.9 * (heightM * heightM)
        }
        
        var bodyFatPercentage: Double? = null
        if (bmi != null && age != null && age > 0) {
            val genderModifier = if (state.isMale) 1.0 else 0.0
            bodyFatPercentage = (1.20 * bmi) + (0.23 * age) - (10.8 * genderModifier) - 5.4
        }
        
        val roundedBmi = bmi?.let { (it * 10).roundToInt() / 10.0 }
        
        _uiState.update { 
            it.copy(
                currentBmi = roundedBmi,
                bmr = bmr,
                tdee = tdee,
                minIdealWeight = minIdealWeightKg,
                maxIdealWeight = maxIdealWeightKg,
                bodyFatPercentage = bodyFatPercentage
            )
        }
    }

    fun saveCurrentBmi() {
        val state = _uiState.value
        val bmi = state.currentBmi ?: return
        
        val weight = if (state.isMetric) state.weightKg.toDoubleOrNull() else {
            state.weightLbs.toDoubleOrNull()?.let { it * 0.453592 }
        }
        
        val height = if (state.isMetric) state.heightCm.toDoubleOrNull() else {
            state.heightInches.toDoubleOrNull()?.let { it * 2.54 }
        }
        
        if (weight != null && height != null) {
            viewModelScope.launch {
                repository.insert(
                    BmiEntity(
                        weight = weight,
                        height = height,
                        bmi = bmi,
                        isMetric = state.isMetric,
                        isMale = state.isMale,
                        age = state.age.toIntOrNull() ?: 25,
                        bmr = state.bmr ?: 0.0,
                        tdee = state.tdee ?: 0.0
                    )
                )
            }
        }
    }
    
    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}

class BmiViewModelFactory(private val repository: BmiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BmiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BmiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
