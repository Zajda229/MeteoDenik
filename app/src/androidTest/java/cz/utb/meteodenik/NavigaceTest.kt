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

    private fun pridejAVyhledej(nazev: String) {
        val pole = compose.onNode(hasSetTextAction())
        pole.performTextReplacement(nazev)
        compose.onNodeWithText(compose.activity.getString(R.string.mesto_pridat)).performClick()
        Espresso.closeSoftKeyboard()
        compose.waitUntil(20_000) {
            compose.onAllNodesWithContentDescription(
                compose.activity.getString(R.string.mesto_smazat_popis, nazev)
            ).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(nazev))
    }

    private fun cekejNaDetail(nazev: String) {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(nazev).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun pridaneMestoRozepsanyTextDetailARotace() {
        pridejAVyhledej("Praha")
        compose.onNode(hasSetTextAction()).performTextReplacement("Tábor")
        Espresso.closeSoftKeyboard()
        otocit()
        compose.onNode(hasSetTextAction()).assertTextContains("Tábor")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Praha"))
        compose.onNodeWithText("Praha").performClick()
        cekejNaDetail("Praha")
        compose.activityRule.scenario.recreate()
        cekejNaDetail("Praha")
        Espresso.pressBack()
        compose.onNode(hasSetTextAction()).assertTextContains("Tábor")
    }

    @Test fun dvojklikAJednoSystemoveZpet() {
        pridejAVyhledej("Zlín")
        compose.onNodeWithText("Zlín").performTouchInput { doubleClick() }
        cekejNaDetail("Zlín")
        otocit()
        cekejNaDetail("Zlín")
        Espresso.pressBack()
        compose.onNode(hasSetTextAction()).assertExists()
    }
}
