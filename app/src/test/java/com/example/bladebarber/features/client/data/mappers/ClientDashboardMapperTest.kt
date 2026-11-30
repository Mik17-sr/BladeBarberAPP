package com.example.bladebarber.features.client.data.mappers

import com.example.bladebarber.features.client.data.models.ClientDashboardDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class ClientDashboardMapperTest {
    @Test
    fun mapsBarberProfileFromDashboardUsernameField() {
        val json = """
            {
              "services": [],
              "barbers": [{
                "barber_id": 2,
                "username": {
                  "user_id": 2,
                  "name": "Santiago Barber",
                  "username": "barber",
                  "email": "barber@bladebarber.local",
                  "phone": null,
                  "role": "barber",
                  "photo": null
                }
              }],
              "posts": [],
              "appointments": [],
              "queue_active": true
            }
        """.trimIndent()

        val dashboard = Gson().fromJson(json, ClientDashboardDto::class.java)

        assertEquals(
            listOf("Santiago Barber"),
            ClientDashboardMapper.toSummary(dashboard).barbers
        )
    }
}
