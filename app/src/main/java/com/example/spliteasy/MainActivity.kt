package com.example.spliteasy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.spliteasy.ui.screens.HomeScreen
import com.example.spliteasy.ui.theme.SplitEasyTheme
import com.example.spliteasy.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitEasyTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }
}
