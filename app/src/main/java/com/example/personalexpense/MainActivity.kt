package com.example.personalexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.personalexpense.ui.AddEntryScreen
import com.example.personalexpense.ui.DashboardScreen
import com.example.personalexpense.ui.theme.PersonalExpenseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PersonalExpenseTheme {
                var activeEntryType by remember { mutableStateOf<String?>(null) }

                if (activeEntryType == null) {
                    DashboardScreen(
                        onOpenEntryForm = { type -> activeEntryType = type }
                    )
                } else {
                    AddEntryScreen(
                        entryType = activeEntryType!!,
                        onBack = { activeEntryType = null }
                    )
                }
            }
        }
    }
}
