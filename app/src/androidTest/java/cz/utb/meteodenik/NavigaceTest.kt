package cz.utb.meteodenik

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import org.junit.Rule
import org.junit.Test

class NavigaceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun otocit() {
        compose.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.waitForIdle()
        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
    }

    @Test fun pridaneMestoRozepsanyTextDetailARotace() {
        compose.onNode(hasSetTextAction()).performTextReplacement("Praha")
        compose.onNodeWithText(compose.activity.getString(R.string.mesto_pridat)).performClick()
        compose.onNode(hasSetTextAction()).performTextReplacement("Tábor")
        Espresso.closeSoftKeyboard()
        otocit()
        compose.onNode(hasSetTextAction()).assertTextContains("Tábor")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Praha"))
        compose.onNodeWithText("Praha").performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.teplota_neznama)).assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Praha").assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.zpet)).performClick()
        compose.onNode(hasSetTextAction()).assertTextContains("Tábor")
    }

    @Test fun dvojklikAJednoSystemoveZpet() {
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Zlín"))
        compose.onNodeWithText("Zlín").performTouchInput { doubleClick() }
        compose.onNodeWithText(compose.activity.getString(R.string.zpet)).assertIsDisplayed()
        otocit()
        compose.onNodeWithText("Zlín").assertIsDisplayed()
        Espresso.pressBack()
        compose.onNode(hasSetTextAction()).assertExists()
    }
}
