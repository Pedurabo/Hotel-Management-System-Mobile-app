package com.hotelmanagement.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.hotelmanagement.app.navigation.MainBottomNavigation
import com.hotelmanagement.app.ui.theme.HotelTheme
import com.hotelmanagement.app.viewmodel.HotelViewModel

class MainActivity : ComponentActivity() {

    private val hotelViewModel: HotelViewModel by viewModels {
        HotelViewModel.Factory((application as HotelApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("hotel_pref", Context.MODE_PRIVATE)
        val role = sharedPref.getString("USER_ROLE", "receptionist")
        hotelViewModel.setUserRole(role)

        setContent {
            HotelTheme {
                MainBottomNavigation(hotelViewModel)
            }
        }
    }
}
