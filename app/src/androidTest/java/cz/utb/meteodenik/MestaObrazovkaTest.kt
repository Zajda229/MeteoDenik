package cz.utb.meteodenik

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import org.junit.Rule
import org.junit.Test

class MestaObrazovkaTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun vlozeniDuplikatARestartAktivity() {
        val nazev = "Olomouc"
        val pole = compose.onNode(hasSetTextAction())
        val pridat = compose.onNodeWithText(compose.activity.getString(R.string.mesto_pridat))
        val smazat = compose.activity.getString(R.string.mesto_smazat_popis, nazev)
        pole.performTextReplacement(nazev)
        pridat.performClick()
        closeSoftKeyboard()
        compose.waitUntil(20_000) {
            compose.onAllNodesWithContentDescription(smazat).fetchSemanticsNodes().isNotEmpty()
        }

        pole.performTextReplacement("  oLOMOUC  ")
        pridat.performClick()
        val duplikat = compose.activity.getString(R.string.mesto_duplikat)
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(duplikat).fetchSemanticsNodes().isNotEmpty()
        }
        closeSoftKeyboard()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithContentDescription(smazat).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription(smazat).performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithContentDescription(smazat).fetchSemanticsNodes().isEmpty()
        }
    }
}
