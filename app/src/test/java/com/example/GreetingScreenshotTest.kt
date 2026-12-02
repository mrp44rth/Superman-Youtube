package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.Video
import com.example.ui.screens.YouTubeVideoCard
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
  fun greeting_screenshot() {
    val sampleVideo = Video(
        id = "dQw4w9WgXcQ",
        title = "Rick Astley - Never Gonna Give You Up",
        channelName = "Rick Astley",
        duration = "3:32",
        views = "1.5B views",
        publishedAt = "15 years ago",
        category = "Music",
        description = "Official Music Video"
    )

    composeTestRule.setContent {
        MyApplicationTheme {
            YouTubeVideoCard(video = sampleVideo, onClick = {})
        }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
