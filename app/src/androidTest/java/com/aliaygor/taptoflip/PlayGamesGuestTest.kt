package com.aliaygor.taptoflip

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class PlayGamesGuestTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun unconfiguredOnlineButtonsLeaveGuestGameUsable() {
        assumeTrue(compose.activity.getString(R.string.game_services_project_id).isBlank())
        compose.onNodeWithText(gameText("SIRALAMA", "RANKINGS")).performScrollTo().performClick()
        compose.onNodeWithText(gameText("GOOGLE HESABIMLA GİRİŞ YAP", "SIGN IN WITH GOOGLE")).performScrollTo().performClick()
        compose.onNodeWithText(gameText("Çevrim içi rekabet henüz etkin değil. Misafir olarak oynayabilirsin.",
            "Online competition is not active yet. You can play as a guest.")).performScrollTo().assertIsDisplayed()
        selectGuest()
        compose.onNodeWithText(gameText("KAPAT", "CLOSE")).performClick()
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).assertIsDisplayed()
    }
    @Test fun guestChoiceLeavesGameUsableWithConfiguredServices() {
        compose.onNodeWithText(gameText("SIRALAMA", "RANKINGS")).performScrollTo().performClick()
        selectGuest()
        compose.onNodeWithText(gameText("Misafir modu • rekorların bu cihazda saklanır.",
            "Guest mode • records stay on this device.")).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(gameText("KAPAT", "CLOSE")).performClick()
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).assertIsDisplayed()
    }
    private fun selectGuest() {
        val labels = androidx.compose.ui.test.hasText(gameText("MİSAFİR OLARAK DEVAM ET", "CONTINUE AS GUEST")) or
            androidx.compose.ui.test.hasText(gameText("BAĞLANTIYI KES • MİSAFİR OL", "DISCONNECT • PLAY AS GUEST"))
        compose.onNode(labels).performScrollTo().performClick()
    }
}
