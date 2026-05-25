package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.data.AppDatabase
import com.example.data.RecordRepository
import com.example.ui.screens.MainScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize offline local resources (Room Database / Repository)
        val database = AppDatabase.getDatabase(this)
        val repository = RecordRepository(database.recordDao())
        
        // 2. Instantiate MainViewModel via ViewModel provider factory
        val viewModel: MainViewModel by viewModels {
            MainViewModelFactory(repository)
        }

        // 3. Request Notification permissions on API 33+ (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        // 4. Start the 7-hourly daily reminder loop
        ReminderReceiver.scheduleAlarm(this)

        setContent {
            MyApplicationTheme {
                var isSplashShowing by remember { mutableStateOf(true) }

                if (isSplashShowing) {
                    SplashScreen(
                        onSplashFinished = {
                            isSplashShowing = false
                        }
                    )
                } else {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
