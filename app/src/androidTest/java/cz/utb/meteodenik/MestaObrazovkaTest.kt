package cz.utb.meteodenik

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import cz.utb.meteodenik.ui.MestaObrazovka
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import org.junit.Rule
import org.junit.Test

class MestaObrazovkaTest {
    @get:Rule val compose = createComposeRule()
    private fun text(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    @Test fun pridavaniDuplikatMazaniAObnova() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { MeteoDenikTheme { MestaObrazovka() } }
        val pole = compose.onNode(hasSetTextAction())
        for (nazev in listOf("Praha", "Plzeň", "Liberec", "Olomouc", "Jihlava")) {
            pole.performTextReplacement(nazev)
            compose.onNodeWithText(text(R.string.mesto_pridat)).performClick()
        }
        pole.performTextReplacement("  pRaHa  ")
        compose.onNodeWithText(text(R.string.mesto_pridat)).performClick()
        compose.onNodeWithText(text(R.string.mesto_duplikat)).assertIsDisplayed()
        pole.performTextReplacement("Tábor")
        closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText(text(R.string.mesto_duplikat)).assertDoesNotExist()
        compose.onNodeWithContentDescription(text(R.string.mesto_smazat_popis, "Zlín"))
            .performScrollTo().performClick()
        compose.onNodeWithText("Zlín").assertDoesNotExist()
        restoration.emulateSavedInstanceStateRestore()
        pole.assertTextContains("Tábor")
        closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Zlín").assertDoesNotExist()
        for (nazev in listOf("Praha", "Plzeň", "Liberec", "Olomouc", "Jihlava")) {
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(nazev))
            compose.onNodeWithText(nazev).assertIsDisplayed()
        }
    }
}
