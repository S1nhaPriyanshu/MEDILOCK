package com.medlock.ui

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Validates WCAG 2.2 AAA accessibility contrast ratios for the MEDLOCK elderly palette.
 * Reference: UI_UX_RESEARCH_RESOURCES.md
 */
class AccessibilityContrastTest {

    private fun calculateLuminance(r: Int, g: Int, b: Int): Double {
        val sR = r / 255.0
        val sG = g / 255.0
        val sB = b / 255.0

        val rLin = if (sR <= 0.03928) sR / 12.92 else ((sR + 0.055) / 1.055).pow(2.4)
        val gLin = if (sG <= 0.03928) sG / 12.92 else ((sG + 0.055) / 1.055).pow(2.4)
        val bLin = if (sB <= 0.03928) sB / 12.92 else ((sB + 0.055) / 1.055).pow(2.4)

        return 0.2126 * rLin + 0.7152 * gLin + 0.0722 * bLin
    }

    private fun calculateContrastRatio(color1: Triple<Int, Int, Int>, color2: Triple<Int, Int, Int>): Double {
        val lum1 = calculateLuminance(color1.first, color1.second, color1.third)
        val lum2 = calculateLuminance(color2.first, color2.second, color2.third)
        val brightest = max(lum1, lum2)
        val darkest = min(lum1, lum2)
        return (brightest + 0.05) / (darkest + 0.05)
    }

    @Test
    fun `navy text on warm white background meets WCAG AAA 7to1 ratio`() {
        val navy = Triple(0x1E, 0x29, 0x3B)
        val warmWhite = Triple(0xF9, 0xF7, 0xF2)

        val ratio = calculateContrastRatio(navy, warmWhite)
        assertTrue("Contrast ratio should exceed 7:1 for WCAG AAA (actual: $ratio)", ratio >= 7.0)
    }

    @Test
    fun `white button text on deep teal button strictly achieves WCAG AAA 7to1`() {
        val white = Triple(0xFF, 0xFF, 0xFF)
        val deepTeal = Triple(0x11, 0x5E, 0x59) // Deep Teal #115E59

        val ratio = calculateContrastRatio(white, deepTeal)
        assertTrue("Deep teal button contrast must exceed 7.0:1 for WCAG AAA (actual: $ratio)", ratio >= 7.0)
    }

    @Test
    fun `audit confirms old navy on light teal had substandard contrast`() {
        val navy = Triple(0x1E, 0x29, 0x3B)
        val lightTeal = Triple(0x0D, 0x94, 0x88)

        val oldRatio = calculateContrastRatio(navy, lightTeal)
        assertTrue("The old color pairing had failing contrast < 4.0:1 (actual: $oldRatio)", oldRatio < 4.0)
    }
}
