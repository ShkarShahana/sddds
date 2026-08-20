package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.BmiRepository
import com.example.data.DatabaseProvider
import com.example.ui.BmiApp
import com.example.ui.BmiViewModel
import com.example.ui.BmiViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = DatabaseProvider.getDatabase(this)
        val repository = BmiRepository(database.bmiDao())
        val viewModelFactory = BmiViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[BmiViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BmiApp(viewModel)
                }
            }
        }
    }
}
