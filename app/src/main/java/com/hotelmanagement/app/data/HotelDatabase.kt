package com.hotelmanagement.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hotelmanagement.app.data.dao.*
import com.hotelmanagement.app.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Database(
    entities = [
        Room::class, 
        Guest::class, 
        Booking::class, 
        MenuItem::class, 
        Order::class, 
        RoomOrder::class,
        Feedback::class,
        Staff::class,
        InventoryItem::class,
        ShiftLog::class,
        HotelConfig::class,
        Payment::class
    ], 
    version = 12,
    exportSchema = false
)
abstract class HotelDatabase : RoomDatabase() {

    abstract fun hotelDao(): HotelDao
    abstract fun kitchenDao(): KitchenDao
    abstract fun barDao(): BarDao
    abstract fun orderDao(): OrderDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun staffDao(): StaffDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun shiftDao(): ShiftDao
    abstract fun configDao(): ConfigDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: HotelDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): HotelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    HotelDatabase::class.java,
                    "hotel_database"
                )
                .addCallback(HotelDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class HotelDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val hotelDao = database.hotelDao()
                    val kitchenDao = database.kitchenDao()
                    val staffDao = database.staffDao()
                    val inventoryDao = database.inventoryDao()
                    val configDao = database.configDao()
                    
                    val currentRooms = hotelDao.getAllRooms().first()
                    if (currentRooms.isEmpty()) {
                        populateRooms(hotelDao)
                    }

                    val currentMenu = kitchenDao.getAllMenuItems().first()
                    if (currentMenu.isEmpty()) {
                        populateMenu(kitchenDao)
                    }

                    val currentStaff = staffDao.getAllStaff().first()
                    if (currentStaff.isEmpty()) {
                        populateStaff(staffDao)
                    }

                    val currentInventory = inventoryDao.getAllInventory().first()
                    if (currentInventory.isEmpty()) {
                        populateInventory(inventoryDao)
                    }
                    
                    val currentConfig = configDao.getConfig().first()
                    if (currentConfig == null) {
                        configDao.insertConfig(HotelConfig())
                    }
                }
            }
        }

        suspend fun populateRooms(hotelDao: HotelDao) {
            hotelDao.insertRoom(Room(number = "101", type = "Single", price = 50.0, available = true))
            hotelDao.insertRoom(Room(number = "102", type = "Double", price = 80.0, available = true))
            hotelDao.insertRoom(Room(number = "103", type = "Suite", price = 120.0, available = true))
            hotelDao.insertRoom(Room(number = "201", type = "Single", price = 55.0, available = true))
            hotelDao.insertRoom(Room(number = "202", type = "Deluxe", price = 150.0, available = true))

            hotelDao.insertGuest(Guest(name = "John Doe", phone = "0700000000", email = "john@example.com"))
            hotelDao.insertGuest(Guest(name = "Jane Smith", phone = "0711111111", email = "jane@example.com"))
        }

        suspend fun populateMenu(kitchenDao: KitchenDao) {
            kitchenDao.insertMenuItem(MenuItem(name = "Club Sandwich", description = "Triple decker with fries", price = 12.0, category = "Main Course"))
            kitchenDao.insertMenuItem(MenuItem(name = "Ceasar Salad", description = "Fresh greens with chicken", price = 10.0, category = "Starter"))
            kitchenDao.insertMenuItem(MenuItem(name = "Orange Juice", description = "Freshly squeezed", price = 5.0, category = "Beverage"))
            kitchenDao.insertMenuItem(MenuItem(name = "Chocolate Cake", description = "Warm with ice cream", price = 8.0, category = "Dessert"))
        }

        suspend fun populateStaff(staffDao: StaffDao) {
            staffDao.insertStaff(Staff(name = "Robert King", role = "Manager", phone = "0722000111", shiftStart = "08:00", shiftEnd = "18:00"))
            staffDao.insertStaff(Staff(name = "Marie Curie", role = "Housekeeping", phone = "0722000555", shiftStart = "08:00", shiftEnd = "16:00"))
        }

        suspend fun populateInventory(inventoryDao: InventoryDao) {
            inventoryDao.insertItem(InventoryItem(name = "Bedsheets", category = "Housekeeping", quantity = 50, unit = "units", minThreshold = 10))
            inventoryDao.insertItem(InventoryItem(name = "Towels", category = "Housekeeping", quantity = 100, unit = "units", minThreshold = 20))
            inventoryDao.insertItem(InventoryItem(name = "Soap", category = "Housekeeping", quantity = 200, unit = "units", minThreshold = 50))
            inventoryDao.insertItem(InventoryItem(name = "Coffee Beans", category = "Kitchen", quantity = 20, unit = "kg", minThreshold = 5))
            inventoryDao.insertItem(InventoryItem(name = "Red Wine", category = "Bar", quantity = 24, unit = "bottles", minThreshold = 6))
        }
    }
}
