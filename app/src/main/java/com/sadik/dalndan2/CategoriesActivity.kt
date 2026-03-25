package com.sadik.dalndan2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sadik.dalndan2.ui.categories.CategoriesRoute
import com.sadik.dalndan2.ui.theme.Dalından2Theme

class CategoriesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Dalından2Theme {
                CategoriesRoute()
            }
        }
    }
}
