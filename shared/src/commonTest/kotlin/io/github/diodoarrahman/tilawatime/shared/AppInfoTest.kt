package io.github.diodoarrahman.tilawatime.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class AppInfoTest {
    @Test
    fun namaAplikasiBenar() {
        assertEquals("TilawaTime", AppInfo.NAME)
    }
}
