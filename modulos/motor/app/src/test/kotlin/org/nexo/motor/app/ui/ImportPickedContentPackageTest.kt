package org.nexo.motor.app.ui

import android.net.Uri
import java.io.File
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.nexo.motor.core.content.sanitizeInstanceFileName
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

// decisions/0046: ContentResolver.openInputStream funciona direto pra um Uri file: -- confirmado
// na documentação oficial do Android (sem precisar de um FileProvider/ContentProvider de teste).
// Manifesto/zip de teste vêm de ContentPackageTestFixtures.kt, compartilhado com MotorAppTest.kt.
@RunWith(RobolectricTestRunner::class)
class ImportPickedContentPackageTest {

    @Test
    fun `pacote valido escolhido e aceito e guardado no diretorio de pacotes do aplicativo`() {
        val context = RuntimeEnvironment.getApplication()
        val arquivoEscolhido = contentPackageZip(contentPackageManifest(instanceName = "Instancia Escolhida"))

        val resultado = importPickedContentPackage(context, Uri.fromFile(arquivoEscolhido))

        assertIs<ImportScreenResult.Accepted>(resultado)
        assertTrue(
            File(contentPackagesDirectory(context), sanitizeInstanceFileName("Instancia Escolhida")).exists(),
        )
    }

    @Test
    fun `pacote invalido escolhido e recusado, com a lista de violacoes como texto`() {
        val context = RuntimeEnvironment.getApplication()
        val arquivoEscolhido = contentPackageZip("""{"schema_version": "0.1.0"}""")

        val resultado = importPickedContentPackage(context, Uri.fromFile(arquivoEscolhido))

        val rejeitado = assertIs<ImportScreenResult.Rejected>(resultado)
        assertTrue(rejeitado.violations.single().contains("schema_version"))
    }

    @Test
    fun `arquivo escolhido que nao e um zip valido tambem e recusado, sem derrubar o aplicativo`() {
        val context = RuntimeEnvironment.getApplication()
        val arquivoNaoZip = File.createTempFile("nao-e-zip", ".zip")
        arquivoNaoZip.writeText("isto nao e um arquivo zip")

        val resultado = importPickedContentPackage(context, Uri.fromFile(arquivoNaoZip))

        assertIs<ImportScreenResult.Rejected>(resultado)
    }
}
