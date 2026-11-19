package com.ebc.el_infierno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ebc.el_infierno.ui.theme.ElInfiernoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ElInfiernoTheme {
                ElInfiernoApp()
            }
        }
    }
}
