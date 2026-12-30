package org.nexo.motor.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.nexo.motor.app.connectivity.accessoryNearbyReadyToBind
import org.nexo.motor.app.connectivity.boundServiceConnections
import org.nexo.motor.app.connectivity.declareNfcHardware
import org.nexo.motor.app.connectivity.denyBluetoothPermissions
import org.nexo.motor.app.connectivity.notifyTagFromAccessory
import org.nexo.motor.app.connectivity.sampleRawTagId
import org.nexo.motor.app.connectivity.touchTag
import org.nexo.motor.app.connectivity.unboundServiceConnections
import org.nexo.motor.app.ui.TestEventSpec
import org.nexo.motor.app.ui.apagarEstadoGuardadoDoAplicativo
import org.nexo.motor.app.ui.confirmarSaidaDaTelaDeJogo
import org.nexo.motor.app.ui.contentPackageManifest
import org.nexo.motor.app.ui.guardarSoEstePacoteDeConteudo
import org.nexo.motor.app.ui.iniciarSessaoDoEventoEEsperarAsLigacoes
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.assertNull
import kotlin.test.assertTrue

// A MainActivity de verdade, com o MotorApp() que ela mesma monta -- o teste que passa pela entrega
// das funções de ligação dela a MotorApp() (MainActivityTest.kt chama cada uma direto; MotorAppTest.kt
// usa as próprias). Forma da regra de teste: decisions/0058.
@RunWith(RobolectricTestRunner::class)
class MainActivityMotorAppTest {

    // Um evento avulso, de uma peça só. A etiqueta lida nos testes (sampleRawTagId) não é a dele, e
    // toda peça que não seja a esperada recebe o mesmo tratamento (EI-VAL-03): cada leitura vira
    // tentativa errada.
    private val evento = TestEventSpec(name = "Evento de uma peca", frameCount = 1)

    // O aparelho fica pronto antes de a tela abrir: a antena NFC é procurada em onCreate e a Navegação
    // lê o conteúdo guardado já na primeira composição. A permissão de Bluetooth começa negada; o teste
    // do acessório a concede antes de iniciar a sessão, que é quando ela é conferida (decisions/0053).
    private val aparelhoPronto = object : ExternalResource() {
        override fun before() {
            val application = RuntimeEnvironment.getApplication()
            declareNfcHardware()
            denyBluetoothPermissions()
            apagarEstadoGuardadoDoAplicativo(application)
            guardarSoEstePacoteDeConteudo(application, contentPackageManifest(events = listOf(evento)))
        }
    }

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val regras: RuleChain = RuleChain.outerRule(aparelhoPronto).around(composeTestRule)

    // decisions/0057, de ponta a ponta: sem a permissão de Bluetooth, a peça encostada no celular vira
    // tentativa da sessão (EI-VAL-02) e chega ao Resultado; ao sair, a leitura por NFC se desfaz
    // (decisions/0052, ponto 3), e nenhum acessório chegou a ser vinculado nem desvinculado
    // (decisions/0018: o Service só começa depois da permissão concedida).
    @Test
    fun `decisions0057 - sem a permissao de Bluetooth, a peca encostada no celular conta como tentativa da sessao`() {
        composeTestRule.iniciarSessaoDoEventoEEsperarAsLigacoes(evento.name)

        composeTestRule.runOnIdle { touchTag(composeTestRule.activity, sampleRawTagId()) }
        composeTestRule.confirmarSaidaDaTelaDeJogo()

        composeTestRule.onNodeWithText("Erros: 1").assertIsDisplayed()
        assertNull(composeTestRule.activity.pieceReadListener)
        assertTrue(boundServiceConnections().isEmpty())
        assertTrue(unboundServiceConnections().isEmpty())
    }

    // decisions/0057, ponto 3, de ponta a ponta: com a permissão de Bluetooth, a sessão liga o
    // acessório -- a MainActivity vincula o Service, que acha o acessório por perto --, e a peça lida
    // por ele vira tentativa da sessão (EI-VAL-02) e chega ao Resultado; ao sair, o Service que a
    // sessão vinculou fica desvinculado (decisions/0052, ponto 3).
    @Test
    fun `decisions0057 - com a permissao de Bluetooth, a peca lida pelo acessorio conta como tentativa e a saida desvincula o acessorio`() {
        val acessorio = accessoryNearbyReadyToBind()
        composeTestRule.iniciarSessaoDoEventoEEsperarAsLigacoes(evento.name)
        val vinculadosPelaSessao = boundServiceConnections()

        composeTestRule.runOnIdle { notifyTagFromAccessory(acessorio, sampleRawTagId()) }
        composeTestRule.confirmarSaidaDaTelaDeJogo()

        composeTestRule.onNodeWithText("Erros: 1").assertIsDisplayed()
        assertTrue(vinculadosPelaSessao.isNotEmpty())
        assertTrue(unboundServiceConnections().containsAll(vinculadosPelaSessao))
        assertTrue(boundServiceConnections().isEmpty())
    }
}
