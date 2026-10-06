package com.orbo.shared.format

import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class DayFormatTest {
    private val zone = ZoneId.of("UTC")
    private val noon = 1_700_000_000_000L // 2023-11-14T22:13:20Z

    @Test
    fun todayYesterdayAndOlder() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        assertEquals("Today", relativeDay(ctx, noon, noon, zone))
        assertEquals("Yesterday", relativeDay(ctx, noon - 86_400_000L, noon, zone))
        assertEquals("Nov 12, 2023", relativeDay(ctx, noon - 2 * 86_400_000L, noon, zone))
    }
}
