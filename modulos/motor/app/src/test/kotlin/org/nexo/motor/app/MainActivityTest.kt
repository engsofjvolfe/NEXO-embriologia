package org.nexo.motor.app

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Looper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.nexo.motor.app.connectivity.ConnectionStateListener
import org.nexo.motor.app.connectivity.PieceReadListener
import org.nexo.motor.app.connectivity.RadioStateListener
import org.nexo.motor.app.connectivity.acceptAccessoryConnection
import org.nexo.motor.app.connectivity.accessoryNearbyReadyToBind
import org.nexo.motor.app.connectivity.boundServiceConnections
import org.nexo.motor.app.connectivity.declareNfcHardware
import org.nexo.motor.app.connectivity.deliverSystemBroadcast
import org.nexo.motor.app.connectivity.isAccessoryConnected
import org.nexo.motor.app.connectivity.notifyTagFromAccessory
import org.nexo.motor.app.connectivity.sampleRawTagId
import org.nexo.motor.app.connectivity.touchTag
import org.nexo.motor.app.connectivity.unboundServiceConnections
import org.nexo.motor.core.connectivity.ConnectionState
import org.nexo.motor.core.connectivity.Radio
import org.nexo.motor.core.connectivity.tagIdFromBytes
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController

@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    // Tela de entrada já criada, num aparelho com antena NFC (declareNfcHardware). Cada teste decide se
    // e quando a tela vai pro primeiro plano.
    private fun createActivityOnNfcDevice(): ActivityController<MainActivity> {
        declareNfcHardware()
        return Robolectric.buildActivity(MainActivity::class.java).create()
    }

    private fun nfcAdapterOf(activity: MainActivity): NfcAdapter = NfcAdapter.getDefaultAdapter(activity)

    // NFC do aparelho simulado ligado ou desligado.
    private fun setNfcEnabled(activity: MainActivity, enabled: Boolean) {
        shadowOf(nfcAdapterOf(activity)).setEnabled(enabled)
    }

    // Aviso de sistema de que o estado do NFC mudou.
    private fun broadcastNfcStateChange(activity: MainActivity) {
        deliverSystemBroadcast(activity, Intent(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED))
    }

    @Test
    fun `EI-VAL-02 - leitura NFC decodifica o identificador bruto e repassa pro PieceReadListener`() {
        val activity = createActivityOnNfcDevice().resume().get()

        var receivedTagId: String? = null
        activity.pieceReadListener = PieceReadListener { tagId -> receivedTagId = tagId }

        touchTag(activity, sampleRawTagId())

        assertEquals(tagIdFromBytes(sampleRawTagId()), receivedTagId)
    }

    @Test
    fun `NFC ligado -- onResume avisa o RadioStateListener com enabled=true -- decisions0044`() {
        val controller = createActivityOnNfcDevice()
        val activity = controller.get()
        setNfcEnabled(activity, true)
        var lastRadio: Radio? = null
        var lastEnabled: Boolean? = null
        activity.radioStateListener = RadioStateListener { radio, enabled ->
            lastRadio = radio
            lastEnabled = enabled
        }

        controller.resume()

        assertEquals(Radio.NFC, lastRadio)
        assertTrue(lastEnabled!!)
    }

    @Test
    fun `NFC desligado -- onResume avisa o RadioStateListener com enabled=false -- decisions0044`() {
        val controller = createActivityOnNfcDevice()
        val activity = controller.get()
        setNfcEnabled(activity, false)
        var lastEnabled: Boolean? = null
        activity.radioStateListener = RadioStateListener { _, enabled -> lastEnabled = enabled }

        controller.resume()

        assertFalse(lastEnabled!!)
    }

    @Test
    fun `NFC desligado em tempo real, com a tela em primeiro plano, chega pelo broadcast do sistema -- decisions0044`() {
        val controller = createActivityOnNfcDevice()
        val activity = controller.get()
        setNfcEnabled(activity, true)
        var lastEnabled: Boolean? = null
        activity.radioStateListener = RadioStateListener { _, enabled -> lastEnabled = enabled }
        controller.resume()
        assertTrue(lastEnabled!!)

        setNfcEnabled(activity, false)
        broadcastNfcStateChange(activity)

        assertFalse(lastEnabled!!)
    }

    @Test
    fun `onPause desregistra o receptor -- broadcast depois nao chega mais no RadioStateListener -- decisions0044`() {
        val controller = createActivityOnNfcDevice()
        val activity = controller.get()
        setNfcEnabled(activity, true)
        var callCount = 0
        activity.radioStateListener = RadioStateListener { _, _ -> callCount++ }
        controller.resume()
        val callsAfterResume = callCount
        controller.pause()

        setNfcEnabled(activity, false)
        broadcastNfcStateChange(activity)

        assertEquals(callsAfterResume, callCount)
    }

    // decisions/0057, ponto 2: ligar a leitura por NFC avisa, na hora, o estado atual do NFC (motivo
    // em MainActivity.activateNfcReading). O último aviso é o que a sessão guarda, e precisa ser o
    // estado do aparelho: conferido com o NFC ligado e desligado, nunca um valor fixo.
    @Test
    fun `decisions0057 - ligar a leitura por NFC avisa o estado atual do NFC`() {
        val activity = createActivityOnNfcDevice().resume().get()

        for (nfcEnabled in listOf(true, false)) {
            setNfcEnabled(activity, nfcEnabled)
            val radioNotices = mutableListOf<Pair<Radio, Boolean>>()

            activity.activateNfcReading(
                PieceReadListener { },
                RadioStateListener { radio, enabled -> radioNotices += radio to enabled },
            )

            assertEquals("NFC ligado: $nfcEnabled", Radio.NFC to nfcEnabled, radioNotices.lastOrNull())
            activity.deactivateNfcReading()
        }
    }

    // decisions/0057, ponto 2: a leitura por NFC funciona sem o acessório -- ligada, a peça
    // encostada chega ao ouvinte recebido, sem nenhum Service vinculado no caminho (o mesmo que
    // acontece sem a permissão de Bluetooth, quando o acessório nunca liga).
    @Test
    fun `decisions0057 - ligar a leitura por NFC entrega a peca encostada ao ouvinte recebido, sem vincular o acessorio`() {
        val activity = createActivityOnNfcDevice().resume().get()
        val connectionsBeforeActivation = boundServiceConnections()
        var receivedTagId: String? = null

        activity.activateNfcReading(
            PieceReadListener { tagId -> receivedTagId = tagId },
            RadioStateListener { _, _ -> },
        )
        touchTag(activity, sampleRawTagId())

        assertEquals(tagIdFromBytes(sampleRawTagId()), receivedTagId)
        assertEquals(connectionsBeforeActivation, boundServiceConnections())
    }

    // decisions/0057, Consequências: com o pedido de permissão de Bluetooth ainda sem resposta, a
    // janela do sistema pausa a tela -- o NFC fica desligado enquanto ela está aberta (decisions/0052,
    // ponto 1) e volta assim que ela fecha, já ligado à mesma sessão. A peça encostada com a tela
    // pausada não chega; a encostada depois de a tela voltar chega ao ouvinte que a sessão entregou
    // antes da pausa.
    @Test
    fun `decisions0057 - com a leitura por NFC ligada, a tela pausada e retomada volta a entregar a peca a mesma sessao`() {
        val controller = createActivityOnNfcDevice().resume()
        val activity = controller.get()
        val receivedTagIds = mutableListOf<String>()
        activity.activateNfcReading(
            PieceReadListener { tagId -> receivedTagIds += tagId },
            RadioStateListener { _, _ -> },
        )

        controller.pause()
        touchTag(activity, sampleRawTagId())
        controller.resume()
        touchTag(activity, sampleRawTagId())

        assertEquals(listOf(tagIdFromBytes(sampleRawTagId())), receivedTagIds)
    }

    // decisions/0057, ponto 2: desligada a leitura por NFC (a sessão deixou de existir), nem a peça
    // encostada nem a troca de estado do NFC chegam mais aos ouvintes daquela sessão.
    @Test
    fun `decisions0057 - desligar a leitura por NFC para de entregar a peca encostada e o estado do NFC`() {
        val activity = createActivityOnNfcDevice().resume().get()
        var pieceNotices = 0
        var radioNotices = 0
        activity.activateNfcReading(
            PieceReadListener { pieceNotices++ },
            RadioStateListener { _, _ -> radioNotices++ },
        )
        val radioNoticesBeforeDeactivation = radioNotices

        activity.deactivateNfcReading()
        touchTag(activity, sampleRawTagId())
        broadcastNfcStateChange(activity)

        assertEquals(0, pieceNotices)
        assertEquals(radioNoticesBeforeDeactivation, radioNotices)
    }

    // decisions/0057, ponto 3: ligar o acessório por Bluetooth vincula o BleAccessoryService,
    // entrega a ele os três ouvintes recebidos e busca o acessório -- cada ouvinte recebe um aviso
    // vindo do Service: o de rádio, Bluetooth ligado; o de conexão, a busca; o de peça, a etiqueta
    // notificada pelo acessório encontrado. A sequência exata de avisos do Service é assunto de
    // BleAccessoryServiceTest.kt, não deste teste.
    @Test
    fun `decisions0057 - ligar o acessorio por Bluetooth entrega os tres ouvintes recebidos ao Service e busca o acessorio`() {
        val accessory = accessoryNearbyReadyToBind()
        val activity = createActivityOnNfcDevice().resume().get()
        val radioNotices = mutableListOf<Pair<Radio, Boolean>>()
        val connectionNotices = mutableListOf<ConnectionState>()
        var receivedTagId: String? = null

        activity.activateBluetoothAccessory(
            PieceReadListener { tagId -> receivedTagId = tagId },
            ConnectionStateListener { state -> connectionNotices += state },
            RadioStateListener { radio, enabled -> radioNotices += radio to enabled },
        )
        shadowOf(Looper.getMainLooper()).idle()
        notifyTagFromAccessory(accessory, sampleRawTagId())

        assertTrue(Radio.BLUETOOTH to true in radioNotices)
        assertTrue(ConnectionState.SCANNING in connectionNotices)
        assertEquals(tagIdFromBytes(sampleRawTagId()), receivedTagId)
    }

    // decisions/0057, ponto 3: desligado o acessório por Bluetooth (a sessão deixou de existir), os
    // ouvintes saem do Service, a conexão com o acessório termina e o Service que a ativação tinha
    // vinculado fica desvinculado -- a peça notificada pelo acessório depois disso não chega mais ao
    // ouvinte daquela sessão.
    @Test
    fun `decisions0057 - desligar o acessorio por Bluetooth para de entregar a peca, desconecta do acessorio e desvincula o Service`() {
        val accessory = accessoryNearbyReadyToBind()
        val activity = createActivityOnNfcDevice().resume().get()
        val connectionsBeforeActivation = boundServiceConnections()
        var pieceNotices = 0
        activity.activateBluetoothAccessory(
            PieceReadListener { pieceNotices++ },
            ConnectionStateListener { },
            RadioStateListener { _, _ -> },
        )
        shadowOf(Looper.getMainLooper()).idle()
        acceptAccessoryConnection(accessory)
        val connectionsBoundByActivation = boundServiceConnections() - connectionsBeforeActivation.toSet()
        assertTrue(isAccessoryConnected(accessory))

        activity.deactivateBluetoothAccessory()
        notifyTagFromAccessory(accessory, sampleRawTagId())

        assertEquals(0, pieceNotices)
        assertFalse(isAccessoryConnected(accessory))
        assertTrue(connectionsBoundByActivation.isNotEmpty())
        assertTrue(unboundServiceConnections().containsAll(connectionsBoundByActivation))
        assertEquals(connectionsBeforeActivation, boundServiceConnections())
    }
}
