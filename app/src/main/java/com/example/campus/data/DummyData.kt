package com.example.campus.data

import com.example.campus.data.models.Building

object DummyData {
    val buildings = listOf(
        Building(
            id = "1",
            name = "Administration Block",
            address = "",
            description = "Administration Block",
            lat = -14.546928, 
            lng = 35.179537
        ),
        Building(
            id = "2",
            name = "Church",
            address = "",
            description = "Church",
            lat = -14.547411, 
            lng = 35.179119
        ),
        Building(
            id = "3",
            name = "Lecture Theatre 1",
            address = "",
            description = "Lecture Theatre 1",
            lat = -14.547052, 
            lng = 35.178888
        ),
        Building(
            id = "4",
            name = "Library",
            address = "",
            description = "Library",
            lat = -14.547691, 
            lng = 35.178711
        ),
        Building(
            id = "5",
            name = "Hardware Lab",
            address = "",
            description = "Hardware Lab",
            lat = -14.546928, 
            lng = 35.178502
        ),
        Building(
            id = "6",
            name = "Cafe",
            address = "",
            description = "Cafe",
            lat = -14.546990, 
            lng = 35.177810
        ),
        Building(
            id = "7",
            name = "Girls Hostel 1",
            address = "",
            description = "Girls Hostel 1",
            lat = -14.546990, 
            lng = 35.177810 // Corrected based on feedback, same as cafe
        ),
        Building(
            id = "8",
            name = "Girls Hostel 2",
            address = "",
            description = "Girls Hostel 2",
            lat = -14.548267, 
            lng = 35.178432
        ),
        Building(
            id = "9",
            name = "Boys Hostel",
            address = "",
            description = "Boys Hostel",
            lat = -14.548267, 
            lng = 35.178432 // Corrected based on feedback
        ),
        Building(
            id = "10",
            name = "Computer Lab 1",
            address = "",
            description = "Computer Lab 1",
            lat = -14.547182, 
            lng = 35.178335
        ),
        Building(
            id = "11",
            name = "Computer Lab 2",
            address = "",
            description = "Computer Lab 2",
            lat = -14.547182, 
            lng = 35.178335
        )
    )
}
