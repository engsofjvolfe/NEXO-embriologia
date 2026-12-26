package org.nexo.motor.app.report

import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ReportFileWriterTest {

    // O conteúdo é conferido dentro do próprio aviso (onWritten): quando o aviso chega, o arquivo
    // já está escrito inteiro -- nunca antes.
    @Test
    fun `DA-ARM-01 - writeReportCsv escreve o conteudo no armazenamento local antes de avisar, caminho novo`() {
        val application = RuntimeEnvironment.getApplication()
        val saida = registrarSaidaDoPrimeiroArquivoExportado()

        var receivedUri: Uri? = null
        var conteudoNoAviso: String? = null
        val csvContent = "posicao,evento,momento\n1,Evento A,1000\n"
        writeReportCsv(application, "relatorio.csv", csvContent) { uri ->
            receivedUri = uri
            conteudoNoAviso = saida.toString(Charsets.UTF_8.name())
        }

        assertEquals(primeiroEnderecoDeArquivoExportado(), receivedUri)
        assertEquals(csvContent, conteudoNoAviso)
    }

    // O aviso de arquivo escrito (onWritten) só chega com o conteúdo escrito de verdade -- nunca
    // quando o Android cria a entrada na pasta pública mas não abre o arquivo de destino.
    @Test
    fun `writeReportCsv nao avisa arquivo escrito quando o Android nao abre o arquivo de destino`() {
        val application = RuntimeEnvironment.getApplication()
        Robolectric.setupContentProvider(DestinationNotOpenedProvider::class.java, MediaStore.AUTHORITY)
        var avisado = false

        writeReportCsv(application, "relatorio.csv", "conteudo") { avisado = true }

        assertFalse(avisado)
    }

    @Test
    fun `DA-ARM-02 - buildReportShareIntent so monta e devolve o Intent, nunca dispara nada`() {
        val csvUri = Uri.parse("content://media/external/downloads/1")
        val pdfUri = Uri.parse("content://media/external/downloads/2")

        val intent = buildReportShareIntent(csvUri, pdfUri)

        assertEquals(Intent.ACTION_SEND_MULTIPLE, intent.action)
        assertEquals("*/*", intent.type)
        val extraUris = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
        assertTrue(extraUris != null && extraUris.containsAll(listOf(csvUri, pdfUri)))
        // A função só monta o Intent — nunca chama startActivity nem qualquer
        // outro disparo; não existe estado global pra verificar isso, a
        // garantia vem da própria assinatura da função (devolve Intent, não Unit).
        assertNull(shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity)
    }
}
