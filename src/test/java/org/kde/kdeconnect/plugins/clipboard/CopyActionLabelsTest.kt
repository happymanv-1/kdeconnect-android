package org.kde.kdeconnect.plugins.clipboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CopyActionLabelsTest {
    @Test
    fun recognizesExplicitLabels() {
        for (label in listOf("Copy", " COPY  TEXT ", "Copy link:", "نسخ", "نسخ الرابط", "Copier")) {
            assertTrue(label, CopyActionLabels.matches(label))
        }
    }

    @Test
    fun rejectsUnrelatedText() {
        for (label in listOf("", "Paste", "Copy this file to the folder", "Copy protection", "نسخ احتياطي")) {
            assertFalse(label, CopyActionLabels.matches(label))
        }
    }
}
