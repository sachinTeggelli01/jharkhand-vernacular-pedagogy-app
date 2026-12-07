package com.teamlearner.vernacularapp

import com.teamlearner.vernacularapp.engine.ScriptDetector
import com.teamlearner.vernacularapp.model.SupportedLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScriptDetectorJharkhandTest {

    @Test
    fun detectsOlChikiAndWarangCitiAccurately() {
        assertEquals(SupportedLanguage.SANTALI, ScriptDetector.detectLanguage("ᱡᱚᱦᱟᱨ! ᱥᱟᱱᱛᱟᱲᱤ ᱫᱟᱨᱮ ᱟᱨ ᱫᱟᱜ"))
        assertEquals(SupportedLanguage.HO, ScriptDetector.detectLanguage("𑢹𑣉𑣉 𑣔𑣁𑣜𑣃"))
    }

    @Test
    fun detectsDevanagariTribalAndMajorLanguages() {
        assertEquals(SupportedLanguage.SANTALI, ScriptDetector.detectLanguage("जोहार! सिंगी आर दाक् नापाय काना।"))
        assertEquals(SupportedLanguage.HO, ScriptDetector.detectLanguage("जोहार! दरु ओड़ोः दाअ् बुगिन तनाः।"))
        assertEquals(SupportedLanguage.HINDI, ScriptDetector.detectLanguage("पौधे सूर्य के प्रकाश और पानी से भोजन बनाते हैं।"))
        assertEquals(SupportedLanguage.MARATHI, ScriptDetector.detectLanguage("झाडे पाणी आणि सूर्यप्रकाशात वाढतात आणि अन्न तयार करतात."))
        assertEquals(SupportedLanguage.ENGLISH, ScriptDetector.detectLanguage("Sal trees grow in Jharkhand forests."))
    }

    @Test
    fun preservesSurrogatePairsAndIndicConjunctsInGraphemes() {
        val warangTiles = ScriptDetector.splitIndicGraphemes("𑢹𑣉𑣉")
        assertEquals(3, warangTiles.size)
        assertEquals("𑢹𑣉𑣉", warangTiles.joinToString(""))

        val devaTiles = ScriptDetector.splitIndicGraphemes("सरजोम")
        assertTrue(devaTiles.size == 4)
        assertEquals("सरजोम", devaTiles.joinToString(""))
    }
}
