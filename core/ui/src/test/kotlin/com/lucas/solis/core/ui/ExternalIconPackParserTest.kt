package com.lucas.solis.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExternalIconPackParserTest {

    @Test
    fun `parseAppFilterXmlText extracts package to drawable mappings from ComponentInfo items`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <resources>
                <item component="ComponentInfo{com.whatsapp/com.whatsapp.Main}" drawable="whatsapp_icon" />
                <item component="ComponentInfo{com.android.chrome/com.google.android.apps.chrome.Main}" drawable="chrome_round" />
                <item component="ComponentInfo{com.whatsapp/com.whatsapp.OtherActivity}" drawable="whatsapp_alt" />
                <item component="invalid_entry" drawable="ignored" />
            </resources>
        """.trimIndent()

        val map = ExternalIconPackManager.parseAppFilterXmlText(xml)
        assertEquals(2, map.size)
        assertEquals("whatsapp_icon", map["com.whatsapp"])
        assertEquals("chrome_round", map["com.android.chrome"])
        assertNull(map["invalid_entry"])
    }

    @Test
    fun `extractPackageFromComponent returns null for malformed entries`() {
        assertEquals("org.mozilla.firefox", ExternalIconPackManager.extractPackageFromComponent("ComponentInfo{org.mozilla.firefox/.App}"))
        assertNull(ExternalIconPackManager.extractPackageFromComponent(null))
        assertNull(ExternalIconPackManager.extractPackageFromComponent(""))
        assertNull(ExternalIconPackManager.extractPackageFromComponent("ComponentInfo{}"))
    }
}
