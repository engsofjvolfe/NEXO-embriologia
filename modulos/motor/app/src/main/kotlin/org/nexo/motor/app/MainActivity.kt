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
    var connectionStateListener: ConnectionStateListener? = null
    var radioStateListener: RadioStateListener? = null
    private var bleAccessoryService: BleAccessoryService? = null

    private val nfcStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) return
            notifyNfcState()
        }
    }

    // decisions/0052: vinculado só enquanto existe sessão em jogo -- decisions/0018 exige que
    // esse Service só inicie depois da permissão de Bluetooth concedida, pedida nesse momento.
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

    // Único lugar que entrega os três ouvintes atuais pro Service já vinculado -- só
    // onServiceConnected chama isto hoje, porque onGameSessionActivated já grava os ouvintes
    // antes de vincular o Service (o bindService que leva a essa chamada).
    private fun applyListenersToBleService() {
        bleAccessoryService?.apply {
            setPieceReadListener(pieceReadListener)
            setConnectionStateListener(connectionStateListener)
            setRadioStateListener(radioStateListener)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        setContent {
            NexoMotorTheme {
                MotorApp(
                    onGameSessionActivated = { piece, connection, radio ->
                        pieceReadListener = piece
                        connectionStateListener = connection
                        radioStateListener = radio
                        bindService(Intent(this, BleAccessoryService::class.java), bleServiceConnection, BIND_AUTO_CREATE)
                    },
                    onGameSessionDeactivated = {
                        bleAccessoryService?.disconnect()
                        unbindService(bleServiceConnection)
                        bleAccessoryService = null
                        pieceReadListener = null
                        connectionStateListener = null
                        radioStateListener = null
                    },
                    // decisions/0053: pergunta específica que falta responder (se a pessoa já
                    // recusou essa permissão antes) -- nunca a própria Activity nem um Context
                    // convertido pra ela, mesmo padrão dos dois parâmetros acima.
                    shouldShowBluetoothPermissionRationale = {
                        requiredBluetoothPermissions().any { permission ->
                            shouldShowRequestPermissionRationale(permission)
                        }
                    },
                )
            }
        }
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
