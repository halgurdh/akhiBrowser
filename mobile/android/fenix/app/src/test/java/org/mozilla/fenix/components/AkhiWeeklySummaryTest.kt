/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.fenix.components

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class AkhiWeeklySummaryTest {
    private val zone = ZoneId.of("Europe/Amsterdam")

    @Test
    fun `weekTotal counts today and the six days before`() {
        val today = 20_000L
        val counts = mapOf(today - 7 to 100, today - 6 to 2, today to 3, today + 1 to 50)
        assertEquals(5, AkhiWeeklySummary.weekTotal(counts, today))
        assertEquals(0, AkhiWeeklySummary.weekTotal(emptyMap(), today))
    }

    @Test
    fun `weekBreakdown sums recent categories and excludes old and future days`() {
        val today = 20_000L
        val weekly = JSONObject(
            """
                {
                  "categories": {
                    "19993": { "content": 100 },
                    "19994": { "content": 2, "family": 1 },
                    "20000": { "security": 3 },
                    "20001": { "other": 50 }
                  }
                }
            """.trimIndent(),
        )
        assertEquals(
            mapOf("content" to 2, "family" to 1, "security" to 3),
            AkhiWeeklySummary.weekBreakdown(weekly, today),
        )
    }

    @Test
    fun `breakdownText uses localized category labels`() {
        val weekly = JSONObject(
            """
                {
                  "categories": { "20000": { "content": 2, "security": 1 } },
                  "categoryLabels": { "content": "Content", "security": "Security" }
                }
            """.trimIndent(),
        )
        assertEquals("Content: 2 · Security: 1", AkhiWeeklySummary.breakdownText(weekly, 20_000))
    }

    @Test
    fun `nextTime is the coming Sunday at six in the evening`() {
        val friday = ZonedDateTime.of(2026, 11, 27, 12, 0, 0, 0, zone)
        val next = AkhiWeeklySummary.nextTime(friday)
        assertEquals(DayOfWeek.SUNDAY, next.dayOfWeek)
        assertEquals(29, next.dayOfMonth)
        assertEquals(18, next.hour)
    }

    @Test
    fun `nextTime on Sunday evening is a week later`() {
        val sundayMorning = ZonedDateTime.of(2026, 11, 29, 9, 0, 0, 0, zone)
        assertEquals(29, AkhiWeeklySummary.nextTime(sundayMorning).dayOfMonth)
        val sundayEvening = ZonedDateTime.of(2026, 11, 29, 18, 0, 0, 0, zone)
        assertEquals(6, AkhiWeeklySummary.nextTime(sundayEvening).dayOfMonth)
    }
}
