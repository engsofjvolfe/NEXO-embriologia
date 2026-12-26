package org.nexo.motor.app.report

import android.net.Uri
import android.provider.MediaStore
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream

// ShadowContentResolver sem provedor registrado devolve um endereço próprio e previsível pra cada
// inserção na pasta pública: a URI base + "/" + contador, "/1" na primeira de um teste novo.
// Compartilhado entre ReportFileWriterTest.kt e MotorAppTest.kt, em vez de cada um montar o próprio.
internal fun primeiroEnderecoDeArquivoExportado(): Uri =
    Uri.parse("${MediaStore.Downloads.EXTERNAL_CONTENT_URI}/1")

// A saída registrada nesse endereço guarda o que o primeiro arquivo exportado do teste escreveu de
// verdade.
internal fun registrarSaidaDoPrimeiroArquivoExportado(): ByteArrayOutputStream {
    val saida = ByteArrayOutputStream()
    shadowOf(RuntimeEnvironment.getApplication().contentResolver)
        .registerOutputStream(primeiroEnderecoDeArquivoExportado(), saida)
    return saida
}
