package org.nexo.motor.app.ui

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag

// A imagem da referência é decodificada fora da linha principal do aplicativo (decisions/0038) e
// só entra na tela depois disso -- o teste espera o nó com REFERENCE_IMAGE_TAG aparecer antes de
// conferir o que vem em seguida. O limite só existe pra não travar a suíte se a imagem nunca
// aparecer.
private const val REFERENCE_IMAGE_WAIT_TIMEOUT_MILLIS = 5_000L

internal fun ComposeTestRule.waitForReferenceImage() {
    waitUntil(timeoutMillis = REFERENCE_IMAGE_WAIT_TIMEOUT_MILLIS) {
        onAllNodesWithTag(REFERENCE_IMAGE_TAG).fetchSemanticsNodes().isNotEmpty()
    }
}
