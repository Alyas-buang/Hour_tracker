package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.WorkLog
import com.example.ui.DurationHeroCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun durationHeroCard_screenshot() {
    val sampleWorkLog = WorkLog(
        dateString = "2026-06-19",
        amIn = "08:30",
        amOut = "12:00",
        pmIn = "13:00",
        pmOut = "17:30",
        note = "Interactive development of Kotlin Compose tracking elements."
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        DurationHeroCard(workLog = sampleWorkLog)
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/duration_hero.png")
  }
}
