package org.nexo.motor.app.connectivity

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.le.ScanRecord
import android.bluetooth.le.ScanResult
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build.VERSION_CODES.TIRAMISU
import android.os.Bundle
import android.os.Looper
import java.nio.ByteBuffer
import java.util.UUID
import org.nexo.motor.core.connectivity.NordicUartService
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

// Peças de teste da leitura de peça e da permissão de Bluetooth, compartilhadas pelos testes do
// módulo `app` que precisam delas -- a mesma montagem em todos, nunca uma cópia em cada.

// Endereço e intensidade de sinal do acessório simulado: valores quaisquer, nenhum teste depende
// deles.
private const val SIMULATED_ACCESSORY_ADDRESS = "00:11:22:33:44:55"
private const val SIMULATED_ACCESSORY_RSSI = -50

// A característica TX só notifica -- nenhuma permissão de leitura nem de escrita.
private const val NO_CHARACTERISTIC_PERMISSIONS = 0

/**
 * Permissão de Bluetooth concedida no aparelho simulado -- a lista que o próprio aplicativo exige
 * (`requiredBluetoothPermissions`, conforme a versão do Android em que o teste roda), nunca uma
 * lista escrita à mão, que valeria só pra uma versão.
 */
internal fun grantBluetoothPermissions() {
    shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(*requiredBluetoothPermissions())
}

/** A mesma lista de [grantBluetoothPermissions], negada. */
internal fun denyBluetoothPermissions() {
    shadowOf(RuntimeEnvironment.getApplication()).denyPermissions(*requiredBluetoothPermissions())
}

/** Liga ou desliga o Bluetooth do aparelho simulado; devolve o adaptador. */
@Suppress("DEPRECATION")
internal fun setBluetoothEnabled(enabled: Boolean): BluetoothAdapter =
    BluetoothAdapter.getDefaultAdapter().also { shadowOf(it).setEnabled(enabled) }

/**
 * Ponto de partida de uma busca que acha o acessório: permissão de Bluetooth concedida, Bluetooth
 * ligado e o acessório por perto, anunciando o Nordic UART Service.
 */
internal fun bluetoothReadyWithAccessoryNearby(): BluetoothDevice {
    grantBluetoothPermissions()
    return nordicUartAccessoryNearby(setBluetoothEnabled(true))
}

/**
 * `BleAccessoryService` de verdade, já criado -- o controlador volta pra quem chamou, que pode
 * destruir o `Service` depois.
 */
internal fun createdBleAccessoryService(): ServiceController<BleAccessoryService> =
    Robolectric.buildService(BleAccessoryService::class.java).create()

/**
 * Acessório por perto, pronto pra ser achado pela busca ([bluetoothReadyWithAccessoryNearby]), e o
 * `BleAccessoryService` de verdade entregue a quem vincular -- sem isso, o Robolectric avisa a
 * conexão do `Service` sem `Service` nenhum.
 */
internal fun accessoryNearbyReadyToBind(): BluetoothDevice {
    val accessory = bluetoothReadyWithAccessoryNearby()
    val application = RuntimeEnvironment.getApplication()
    val service = createdBleAccessoryService().get()
    shadowOf(application).setComponentNameAndServiceForBindService(
        ComponentName(application, BleAccessoryService::class.java),
        service.onBind(Intent(application, BleAccessoryService::class.java)),
    )
    return accessory
}

/** Conexões a `Service` ainda vinculadas no aplicativo simulado. */
internal fun boundServiceConnections(): List<ServiceConnection> =
    shadowOf(RuntimeEnvironment.getApplication()).boundServiceConnections.toList()

/** Conexões a `Service` já desvinculadas no aplicativo simulado. */
internal fun unboundServiceConnections(): List<ServiceConnection> =
    shadowOf(RuntimeEnvironment.getApplication()).unboundServiceConnections.toList()

/**
 * Aparelho simulado com antena NFC -- sem declarar essa característica de hardware, o adaptador volta
 * nulo no Robolectric (pitfalls.md, 2026-08-16). Declarada antes de a tela de entrada ser criada: ela
 * procura o adaptador em `onCreate`.
 */
internal fun declareNfcHardware() {
    shadowOf(RuntimeEnvironment.getApplication().packageManager)
        .setSystemFeature(PackageManager.FEATURE_NFC, true)
}

/**
 * Uma peça encostada no aparelho: a antena entrega a etiqueta lida ao modo leitor que a tela em
 * primeiro plano ligou -- com o modo leitor desligado (tela pausada), a etiqueta não chega a ninguém.
 */
internal fun touchTag(context: Context, rawTagId: ByteArray) {
    shadowOf(NfcAdapter.getDefaultAdapter(context)).dispatchTagDiscovered(mockTagWithId(rawTagId))
}

/**
 * Aviso de sistema enviado e entregue -- o receptor registrado só o recebe depois de o relógio
 * principal simulado avançar (pitfalls.md, 2026-09-03).
 */
internal fun deliverSystemBroadcast(context: Context, intent: Intent) {
    context.sendBroadcast(intent)
    shadowOf(Looper.getMainLooper()).idle()
}

/**
 * Identificador bruto de uma etiqueta qualquer, do jeito que a antena ou o acessório entregam --
 * cada teste confere que o ouvinte recebe exatamente o que `tagIdFromBytes` faz desses bytes, nunca
 * um texto escrito à mão. Devolve um arranjo novo a cada chamada, pra nenhum teste alterar o de
 * outro.
 */
internal fun sampleRawTagId(): ByteArray =
    byteArrayOf(0x04.toByte(), 0xA2.toByte(), 0x19.toByte(), 0x3B.toByte())

/**
 * Etiqueta NFC simulada com o identificador bruto pedido -- `ShadowNfcAdapter.createMockTag()` não
 * aceita identificador (pitfalls.md, 2026-08-16), por isso a chamada por reflexão ao método oculto de
 * `Tag`, nos dois formatos de assinatura que ele tem conforme a versão do Android.
 */
internal fun mockTagWithId(rawId: ByteArray): Tag =
    if (RuntimeEnvironment.getApiLevel() <= TIRAMISU) {
        ReflectionHelpers.callStaticMethod(
            Tag::class.java,
            "createMockTag",
            ClassParameter.from(ByteArray::class.java, rawId),
            ClassParameter.from(IntArray::class.java, IntArray(0)),
            ClassParameter.from(Array<Bundle>::class.java, arrayOf<Bundle>()),
        )
    } else {
        ReflectionHelpers.callStaticMethod(
            Tag::class.java,
            "createMockTag",
            ClassParameter.from(ByteArray::class.java, rawId),
            ClassParameter.from(IntArray::class.java, IntArray(0)),
            ClassParameter.from(Array<Bundle>::class.java, arrayOf<Bundle>()),
            ClassParameter.from(Long::class.javaPrimitiveType, 0L),
        )
    }

/** Bytes de propaganda BLE anunciando um UUID de 128 bits, em ordem de byte invertida. */
private fun advertisingDataFor(serviceUuid: UUID): ByteArray {
    val uuidBytesBigEndian = ByteBuffer.allocate(Long.SIZE_BYTES * 2)
        .putLong(serviceUuid.mostSignificantBits)
        .putLong(serviceUuid.leastSignificantBits)
        .array()
    val uuidBytesLittleEndian = uuidBytesBigEndian.reversed().toByteArray()
    // Estrutura AD: [tamanho do resto da estrutura][tipo: lista completa de UUID de 128 bits][UUID].
    val structureLength = (1 + uuidBytesLittleEndian.size).toByte()
    val structureType = ScanRecord.DATA_TYPE_SERVICE_UUIDS_128_BIT_COMPLETE.toByte()
    return byteArrayOf(structureLength, structureType) + uuidBytesLittleEndian
}

/**
 * Acessório por perto, anunciando o Nordic UART Service, já registrado no scanner simulado --
 * `startScanAndConnect()` o encontra assim que começa a buscar. `ScanRecord.parseFromBytes` é
 * método oculto do SDK público (pitfalls.md, 2026-08-17), por isso a chamada por reflexão.
 */
private fun nordicUartAccessoryNearby(adapter: BluetoothAdapter): BluetoothDevice {
    val device = adapter.getRemoteDevice(SIMULATED_ACCESSORY_ADDRESS)
    val scanRecord: ScanRecord = ReflectionHelpers.callStaticMethod(
        ScanRecord::class.java,
        "parseFromBytes",
        ClassParameter.from(ByteArray::class.java, advertisingDataFor(NordicUartService.SERVICE_UUID)),
    )
    shadowOf(adapter.bluetoothLeScanner).addScanResult(
        ScanResult(device, scanRecord, SIMULATED_ACCESSORY_RSSI, System.nanoTime()),
    )
    return device
}

/** A conexão que o `Service` abriu com o acessório encontrado pela busca. */
private fun accessoryGattOf(device: BluetoothDevice): BluetoothGatt = shadowOf(device).bluetoothGatts.first()

/**
 * O acessório aceita a conexão que o `Service` abriu: o aparelho simulado passa a vê-la conectada, e o
 * `Service` recebe o aviso de conexão, como num aparelho de verdade.
 */
internal fun acceptAccessoryConnection(device: BluetoothDevice) {
    shadowOf(accessoryGattOf(device)).notifyConnection(device.address)
}

/** Se a conexão que o `Service` abriu com o acessório continua conectada, no aparelho simulado. */
internal fun isAccessoryConnected(device: BluetoothDevice): Boolean = shadowOf(accessoryGattOf(device)).isConnected

/**
 * O acessório já conectado notifica, na característica TX, o identificador bruto de uma etiqueta
 * lida -- chamado direto no `BluetoothGattCallback` que o `Service` registrou ao conectar.
 */
@Suppress("DEPRECATION")
internal fun notifyTagFromAccessory(device: BluetoothDevice, rawTagId: ByteArray) {
    val gatt = accessoryGattOf(device)
    val txCharacteristic = BluetoothGattCharacteristic(
        NordicUartService.TX_CHARACTERISTIC_UUID,
        BluetoothGattCharacteristic.PROPERTY_NOTIFY,
        NO_CHARACTERISTIC_PERMISSIONS,
    )
    txCharacteristic.value = rawTagId
    shadowOf(gatt).gattCallback.onCharacteristicChanged(gatt, txCharacteristic)
}
