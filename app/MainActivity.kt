package com.hotelmanagement.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hotelmanagement.app.navigation.MainBottomNavigation
import com.hotelmanagement.app.viewmodel.HotelViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val hotelViewModel: HotelViewModel = viewModel()

            MainBottomNavigation(hotelViewModel)

        }
    }
}