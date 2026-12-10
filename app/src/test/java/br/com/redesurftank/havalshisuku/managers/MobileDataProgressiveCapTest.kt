package br.com.redesurftank.havalshisuku.managers

import org.junit.Assert.assertEquals
import org.junit.Test

class MobileDataProgressiveCapTest {
    private val day = 24L * 60L * 60L * 1000L
    private val start = 1_800_000_000_000L

    private fun at(dayOfCycle: Int, cap: Int, cycleDays: Int): Int =
        MobileDataManager.progressiveThresholdMb(cap, start, start + (dayOfCycle - 1) * day + 3_600_000L, cycleDays)

    @Test
    fun thirtyDayCycleReleasesAHundredMbADay() {
        assertEquals(100, at(1, 3000, 30))
        assertEquals(200, at(2, 3000, 30))
        assertEquals(300, at(3, 3000, 30))
        assertEquals(1500, at(15, 3000, 30))
        assertEquals(3000, at(30, 3000, 30))
    }

    @Test
    fun thirtyOneDayCycleStillHasDataOnTheLastDay() {
        assertEquals(96, at(1, 3000, 31))
        assertEquals(2903, at(30, 3000, 31))
        assertEquals(3000, at(31, 3000, 31))
    }

    @Test
    fun shortCycleReachesTheCapOnItsLastDay() {
        assertEquals(107, at(1, 3000, 28))
        assertEquals(3000, at(28, 3000, 28))
    }

    @Test
    fun neverPassesTheCapNorGoesNegative() {
        assertEquals(3000, at(40, 3000, 30))
        assertEquals(0, at(5, 0, 30))
        assertEquals(0, at(5, -10, 30))
        assertEquals(100, MobileDataManager.progressiveThresholdMb(3000, start, start - 5_000L, 30))
    }

    @Test
    fun cycleDayStartsAtOneAndTurnsAtMidnight() {
        assertEquals(1, MobileDataManager.cycleDayNumber(start, start))
        assertEquals(1, MobileDataManager.cycleDayNumber(start, start + day - 1))
        assertEquals(2, MobileDataManager.cycleDayNumber(start, start + day))
    }
}
