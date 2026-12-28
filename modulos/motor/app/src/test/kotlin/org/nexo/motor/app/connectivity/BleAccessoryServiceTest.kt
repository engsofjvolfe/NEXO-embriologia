package org.nexo.motor.app.connectivity

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.nexo.motor.core.connectivity.ConnectionState
import org.nexo.motor.core.connectivity.Radio
import org.nexo.motor.core.connectivity.tagIdFromBytes
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ServiceController

@RunWith(RobolectricTestRunner::class)
class BleAccessoryServiceTest {

    // Service de verdade já criado, com a permissão de Bluetooth concedida -- sem ela,
    // startScanAndConnect() recusa antes de olhar o Bluetooth -- e o Bluetooth do aparelho no estado
    // pedido.
    private fun serviceWithBluetooth(enabled: Boolean): ServiceController<BleAccessoryService> {
        grantBluetoothPermissions()
        setBluetoothEnabled(enabled)
        return createdBleAccessoryService()
    }

    // Aviso do sistema de que o Bluetooth mudou de estado -- só o aviso: o adaptador fica como cada
    // teste deixou.
    private fun broadcastBluetoothState(service: BleAccessoryService, state: Int) {
        deliverSystemBroadcast(
            service,
            Intent(BluetoothAdapter.ACTION_STATE_CHANGED).putExtra(BluetoothAdapter.EXTRA_STATE, state),
        )
    }

    @Test
    fun `EI-VAL-02 - notificacao Bluetooth decodifica o identificador bruto e repassa pro PieceReadListener`() {
        val accessory = bluetoothReadyWithAccessoryNearby()
        val service = createdBleAccessoryService().get()
        var receivedTagId: String? = null
        service.setPieceReadListener(PieceReadListener { tagId -> receivedTagId = tagId })

        service.startScanAndConnect()
        notifyTagFromAccessory(accessory, sampleRawTagId())

        assertEquals(tagIdFromBytes(sampleRawTagId()), receivedTagId)
    }

    @Test
    fun `Bluetooth desligado -- startScanAndConnect avisa o RadioStateListener e nao busca -- decisions0044`() {
        val service = serviceWithBluetooth(enabled = false).get()
        var lastRadio: Radio? = null
        var lastEnabled: Boolean? = null
        service.setRadioStateListener(RadioStateListener { radio, enabled ->
            lastRadio = radio
            lastEnabled = enabled
        })

        val started = service.startScanAndConnect()

        assertFalse(started)
        assertEquals(Radio.BLUETOOTH, lastRadio)
        assertFalse(lastEnabled!!)
    }

    @Test
    fun `Bluetooth ligado -- startScanAndConnect avisa o RadioStateListener com enabled=true -- decisions0044`() {
        val service = serviceWithBluetooth(enabled = true).get()
        var lastEnabled: Boolean? = null
        service.setRadioStateListener(RadioStateListener { _, enabled -> lastEnabled = enabled })

        val started = service.startScanAndConnect()

        assertTrue(started)
        assertTrue(lastEnabled!!)
    }

    @Test
    fun `Bluetooth desligado em tempo real chega pelo broadcast e derruba a conexao -- decisions0044`() {
        val service = serviceWithBluetooth(enabled = true).get()
        service.startScanAndConnect()
        var lastEnabled: Boolean? = null
        service.setRadioStateListener(RadioStateListener { _, enabled -> lastEnabled = enabled })

        broadcastBluetoothState(service, BluetoothAdapter.STATE_OFF)

        assertFalse(lastEnabled!!)
        assertEquals(ConnectionState.DISCONNECTED, service.currentConnectionState())
    }

    @Test
    fun `Bluetooth religado em tempo real chega pelo broadcast -- decisions0044`() {
        val service = serviceWithBluetooth(enabled = false).get()
        var lastEnabled: Boolean? = null
        service.setRadioStateListener(RadioStateListener { _, enabled -> lastEnabled = enabled })

        setBluetoothEnabled(true)
        broadcastBluetoothState(service, BluetoothAdapter.STATE_ON)

        assertTrue(lastEnabled!!)
    }

    @Test
    fun `onDestroy desregistra o receptor -- broadcast depois nao derruba nada -- decisions0044`() {
        val controller = serviceWithBluetooth(enabled = true)
        val service = controller.get()
        var callCount = 0
        service.setRadioStateListener(RadioStateListener { _, _ -> callCount++ })
        controller.destroy()
        val callsAfterDestroy = callCount

        setBluetoothEnabled(false)
        broadcastBluetoothState(service, BluetoothAdapter.STATE_OFF)

        assertEquals(callsAfterDestroy, callCount)
    }
}
