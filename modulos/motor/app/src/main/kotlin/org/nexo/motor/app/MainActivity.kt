package org.nexo.motor.app

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import org.nexo.motor.app.connectivity.BleAccessoryService
import org.nexo.motor.app.connectivity.ConnectionStateListener
import org.nexo.motor.app.connectivity.PieceReadListener
import org.nexo.motor.app.connectivity.RadioStateListener
import org.nexo.motor.app.connectivity.requiredBluetoothPermissions
import org.nexo.motor.app.ui.MotorApp
import org.nexo.motor.app.ui.theme.NexoMotorTheme
import org.nexo.motor.core.connectivity.Radio
import org.nexo.motor.core.connectivity.tagIdFromBytes

class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {

    private var nfcAdapter: NfcAdapter? = null
    var pieceReadListener: PieceReadListener? = null
    var radioStateListener: RadioStateListener? = null
    private var bleAccessoryService: BleAccessoryService? = null

    // decisions/0057: os três ouvintes recebidos na ativação do acessório por Bluetooth, guardados
    // juntos até o Service ficar vinculado -- separados dos dois da leitura por NFC, acima, que
    // valem com ou sem o acessório.
    private class AccessoryListeners(
        val pieceRead: PieceReadListener,
        val connectionState: ConnectionStateListener,
        val radioState: RadioStateListener,
    )

    private var accessoryListeners: AccessoryListeners? = null

    private val nfcStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) return
            notifyNfcState()
        }
    }

    // decisions/0052 e decisions/0057: vinculado só enquanto o acessório por Bluetooth da sessão em
    // jogo está ligado, o que só acontece com a permissão de Bluetooth concedida -- decisions/0018
    // exige que esse Service só inicie depois dela.
    private val bleServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            val service = (binder as BleAccessoryService.LocalBinder).getService()
            bleAccessoryService = service
            applyListenersToBleService()
            service.startScanAndConnect()
        }

        override fun onServiceDisconnected(name: ComponentName) {
            bleAccessoryService = null
        }
    }

    // Único lugar que passa os ouvintes do acessório pro Service vinculado: na conexão dele
    // (onServiceConnected, com os três que activateBluetoothAccessory guardou antes de vincular) e na
    // desativação (deactivateBluetoothAccessory, com os três já nulos).
    private fun applyListenersToBleService() {
        val listeners = accessoryListeners
        bleAccessoryService?.apply {
            setPieceReadListener(listeners?.pieceRead)
            setConnectionStateListener(listeners?.connectionState)
            setRadioStateListener(listeners?.radioState)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        setContent {
            NexoMotorTheme {
                MotorApp(
                    onGameSessionActivated = ::activateNfcReading,
                    onGameSessionDeactivated = ::deactivateNfcReading,
                    // decisions/0053: pergunta específica que falta responder (se a pessoa já
                    // recusou essa permissão antes) -- nunca a própria Activity nem um Context
                    // convertido pra ela, mesmo padrão das funções de ligação ao redor.
                    shouldShowBluetoothPermissionRationale = {
                        requiredBluetoothPermissions().any { permission ->
                            shouldShowRequestPermissionRationale(permission)
                        }
                    },
                    onBluetoothAccessoryActivated = ::activateBluetoothAccessory,
                    onBluetoothAccessoryDeactivated = ::deactivateBluetoothAccessory,
                )
            }
        }
    }

    // As quatro funções de ligação entregues a MotorApp() (decisions/0057) -- internal, não
    // private, pra MainActivityTest.kt chamar direto, sem montar uma sessão inteira pela tela.

    // decisions/0057, ponto 2: leitura por NFC ligada à sessão assim que ela existe, sem depender
    // de permissão nenhuma. A sessão só passa a existir depois de um toque na tela, já depois de
    // onResume -- por isso o estado atual do NFC é avisado aqui também; sem isso, um NFC já
    // desligado no começo da sessão só chegaria a ela na próxima troca de estado do rádio.
    internal fun activateNfcReading(pieceListener: PieceReadListener, radioListener: RadioStateListener) {
        pieceReadListener = pieceListener
        radioStateListener = radioListener
        notifyNfcState()
    }

    internal fun deactivateNfcReading() {
        pieceReadListener = null
        radioStateListener = null
    }

    // decisions/0057, ponto 3: acessório por Bluetooth -- MotorApp() só chama isto com a permissão
    // de Bluetooth concedida (decisions/0053).
    internal fun activateBluetoothAccessory(
        pieceListener: PieceReadListener,
        connectionListener: ConnectionStateListener,
        radioListener: RadioStateListener,
    ) {
        accessoryListeners = AccessoryListeners(pieceListener, connectionListener, radioListener)
        bindService(Intent(this, BleAccessoryService::class.java), bleServiceConnection, BIND_AUTO_CREATE)
    }

    // Os ouvintes saem do Service antes da desconexão: uma peça notificada pelo acessório enquanto
    // ela termina não chega mais à sessão que está saindo.
    internal fun deactivateBluetoothAccessory() {
        accessoryListeners = null
        applyListenersToBleService()
        bleAccessoryService?.disconnect()
        unbindService(bleServiceConnection)
        bleAccessoryService = null
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableReaderMode(this, this, NfcAdapter.FLAG_READER_NFC_A, null)
        notifyNfcState()
        val filter = IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // RECEIVER_EXPORTED é exigido a partir do Android 13 (API 33) pra receber
            // broadcasts de apps de sistema altamente privilegiados -- decisions/0044.
            registerReceiver(nfcStateReceiver, filter, RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(nfcStateReceiver, filter)
        }
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
        unregisterReceiver(nfcStateReceiver)
    }

    override fun onTagDiscovered(tag: Tag) {
        pieceReadListener?.onPieceRead(tagIdFromBytes(tag.id))
    }

    private fun notifyNfcState() {
        nfcAdapter?.let { adapter -> radioStateListener?.onRadioStateChanged(Radio.NFC, adapter.isEnabled) }
    }
}
