package com.lucas.solis.core.data

import com.lucas.solis.core.model.WeatherConditionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherDataSourceTest {

    @Test
    fun `parseGeocodingResponse extracts cities and joins admin1 and country`() {
        val json = """
            {
              "results": [
                {
                  "name": "Curitiba",
                  "latitude": -25.4284,
                  "longitude": -49.2733,
                  "admin1": "Paraná",
                  "country": "Brasil"
                },
                {
                  "name": "São Paulo",
                  "latitude": -23.5505,
                  "longitude": -46.6333,
                  "admin1": "São Paulo",
                  "country": "Brasil"
                }
              ]
            }
        """.trimIndent()

        val cities = WeatherDataSource.parseGeocodingResponse(json)
        assertEquals(2, cities.size)
        assertEquals("Curitiba", cities[0].name)
        assertEquals("Paraná, Brasil", cities[0].adminRegion)
        assertEquals("Curitiba, Paraná, Brasil", cities[0].displayLabel)
        assertEquals(-25.4284, cities[0].latitude, 0.0001)
        assertEquals(-49.2733, cities[0].longitude, 0.0001)

        // Avoids duplicating admin1 when identical to city name
        assertEquals("São Paulo", cities[1].name)
        assertEquals("Brasil", cities[1].adminRegion)
    }

    @Test
    fun `parseGeocodingResponse returns empty list when results absent or malformed`() {
        assertTrue(WeatherDataSource.parseGeocodingResponse("{}").isEmpty())
        assertTrue(WeatherDataSource.parseGeocodingResponse("not json").isEmpty())
    }

    @Test
    fun `parseOpenMeteoResponse attaches fixed cityName and maps WMO weather code`() {
        val json = """
            {
              "current": {
                "temperature_2m": 21.6,
                "weather_code": 0
              }
            }
        """.trimIndent()

        val weather = WeatherDataSource.parseOpenMeteoResponse(json, cityName = "Curitiba")
        assertNotNull(weather)
        assertEquals(22, weather!!.temperatureCelsius)
        assertEquals(WeatherConditionType.CLEAR, weather.conditionType)
        assertEquals("Limpo", weather.conditionLabel)
        assertEquals("Curitiba", weather.cityName)
    }

    @Test
    fun `parseOpenMeteoResponse returns null when current temperature missing`() {
        assertNull(WeatherDataSource.parseOpenMeteoResponse("""{"current": {}}"""))
    }
}
