package com.example

import com.example.data.model.AnimeCatalog
import com.example.data.model.AvatarCatalog
import com.example.data.model.SeriesCategory
import com.example.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testUserProfileLevelingAndTitles() {
        val beginner = UserProfile(level = 1, currentExp = 20)
        assertEquals(100, beginner.expForNextLevel())
        assertEquals("Wibu Pemula", beginner.calculateTitle())

        val adept = UserProfile(level = 5, currentExp = 350)
        assertEquals(500, adept.expForNextLevel())
        assertEquals("Penjelajah Anime Mahir", adept.calculateTitle())

        val swordsman = UserProfile(level = 12)
        assertEquals("Pendekar Donghua Sejati", swordsman.calculateTitle())

        val master = UserProfile(level = 18)
        assertEquals("Master Kultivasi Tingkat Tinggi", master.calculateTitle())

        val sovereign = UserProfile(level = 25)
        assertEquals("Wibu Legendaris (Immortal Sovereign)", sovereign.calculateTitle())
    }

    @Test
    fun testAvatarCatalogPresets() {
        val presets = AvatarCatalog.presets
        assertTrue("Avatar presets should have at least 6 avatars", presets.size >= 6)

        val xiaoYan = AvatarCatalog.getPreset("avatar_xiao_yan")
        assertEquals("Xiao Yan", xiaoYan.name)
        assertEquals("🔥", xiaoYan.emoji)

        val fallback = AvatarCatalog.getPreset("unknown_id")
        assertNotNull(fallback)
        assertEquals("Xiao Yan", fallback.name)
    }

    @Test
    fun testAnimeCatalogContentAndSubIndo() {
        val allSeries = AnimeCatalog.allSeries
        assertTrue("Catalog should contain at least 8 series", allSeries.size >= 8)

        val donghuaList = AnimeCatalog.getDonghua()
        val animeList = AnimeCatalog.getAnime()

        assertTrue("Should have Donghua series", donghuaList.isNotEmpty())
        assertTrue("Should have Anime series", animeList.isNotEmpty())
        assertEquals(allSeries.size, donghuaList.size + animeList.size)

        // Verify all series have Sub Indo flag and valid episodes
        allSeries.forEach { series ->
            assertTrue("Series ${series.title} should have Sub Indo", series.hasSubIndo)
            assertTrue("Series ${series.title} should have at least one episode", series.episodes.isNotEmpty())
            series.episodes.forEach { episode ->
                assertTrue("Episode ${episode.title} should have Sub Indo", episode.hasSubIndo)
                assertTrue("Episode duration should not be blank", episode.durationText.isNotBlank())
                assertTrue("Video URL should not be blank", episode.videoUrl.isNotBlank())
            }
        }
    }

    @Test
    fun testAnimeCatalogSearch() {
        val resultsXiao = AnimeCatalog.search("Heavens")
        assertTrue("Search for Heavens should return BTTH", resultsXiao.any { it.id == "btth" })

        val resultsFrieren = AnimeCatalog.search("Frieren")
        assertTrue("Search for Frieren should return Frieren", resultsFrieren.any { it.id == "frieren" })
    }
}
