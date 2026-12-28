package org.nexo.motor.app.connectivity

import android.Manifest
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
class BluetoothPermissionsTest {

    // Roda o bloco com o aparelho simulado numa versão do Android -- a versão volta à original no fim,
    // pra nenhum outro teste rodar fora dela.
    private fun <T> naVersao(sdk: Int, bloco: () -> T): T {
        val versaoOriginal = Build.VERSION.SDK_INT
        ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", sdk)
        try {
            return bloco()
        } finally {
            ReflectionHelpers.setStaticField(Build.VERSION::class.java, "SDK_INT", versaoOriginal)
        }
    }

    // A lista que requiredBluetoothPermissions devolve numa versão do Android.
    private fun permissoesNaVersao(sdk: Int): Set<String> = naVersao(sdk) { requiredBluetoothPermissions().toSet() }

    // Com estas permissões concedidas e estas negadas no aparelho simulado, se o aplicativo tem a
    // permissão de Bluetooth numa versão do Android.
    private fun temPermissaoNaVersao(sdk: Int, concedidas: Set<String>, negadas: Set<String>): Boolean {
        val application = RuntimeEnvironment.getApplication()
        shadowOf(application).grantPermissions(*concedidas.toTypedArray())
        shadowOf(application).denyPermissions(*negadas.toTypedArray())
        return naVersao(sdk) { hasBluetoothPermissions(application) }
    }

    // decisions/0018: até o Android 11 (API 30), as três permissões antigas -- valores escritos aqui
    // a partir da ADR, nunca lidos da própria função conferida.
    @Test
    fun `decisions0018 - ate o Android 11 pede BLUETOOTH, BLUETOOTH_ADMIN e ACCESS_FINE_LOCATION`() {
        assertEquals(
            setOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ),
            permissoesNaVersao(Build.VERSION_CODES.R),
        )
    }

    // decisions/0018: do Android 12 (API 31) em diante, as duas dedicadas, sem a de localização.
    @Test
    fun `decisions0018 - do Android 12 em diante pede BLUETOOTH_SCAN e BLUETOOTH_CONNECT`() {
        assertEquals(
            setOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT),
            permissoesNaVersao(Build.VERSION_CODES.S),
        )
    }

    // decisions/0018, nota de 28-12-2026: até o Android 11, BLUETOOTH e BLUETOOTH_ADMIN já vêm
    // concedidas na instalação, e só ACCESS_FINE_LOCATION depende do pedido -- sem ela, o aplicativo
    // ainda não tem a permissão de Bluetooth; com ela, tem.
    @Test
    fun `decisions0018 - ate o Android 11, sem ACCESS_FINE_LOCATION nao tem a permissao de Bluetooth, com ela tem`() {
        val concedidasNaInstalacao = setOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        val pedida = Manifest.permission.ACCESS_FINE_LOCATION

        assertFalse(
            temPermissaoNaVersao(Build.VERSION_CODES.R, concedidas = concedidasNaInstalacao, negadas = setOf(pedida)),
        )
        assertTrue(
            temPermissaoNaVersao(Build.VERSION_CODES.R, concedidas = concedidasNaInstalacao + pedida, negadas = emptySet()),
        )
    }

    // decisions/0018: do Android 12 em diante, as duas permissões dedicadas dependem do pedido -- com
    // só uma delas, qualquer que seja, o aplicativo ainda não tem a permissão de Bluetooth; com as
    // duas, tem.
    @Test
    fun `decisions0018 - do Android 12 em diante, com so uma das duas permissoes nao tem a permissao de Bluetooth, com as duas tem`() {
        val busca = Manifest.permission.BLUETOOTH_SCAN
        val conexao = Manifest.permission.BLUETOOTH_CONNECT

        assertFalse(temPermissaoNaVersao(Build.VERSION_CODES.S, concedidas = setOf(busca), negadas = setOf(conexao)))
        assertFalse(temPermissaoNaVersao(Build.VERSION_CODES.S, concedidas = setOf(conexao), negadas = setOf(busca)))
        assertTrue(temPermissaoNaVersao(Build.VERSION_CODES.S, concedidas = setOf(busca, conexao), negadas = emptySet()))
    }
}
