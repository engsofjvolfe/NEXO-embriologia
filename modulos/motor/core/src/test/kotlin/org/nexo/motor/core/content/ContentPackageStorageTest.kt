package org.nexo.motor.core.content

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContentPackageStorageTest {

    private val diretorioTemporario = createTempDirectory(prefix = "pacotes-de-conteudo-").toFile()

    @AfterTest
    fun limpar() {
        diretorioTemporario.deleteRecursively()
    }

    private fun manifestValido(nomeInstancia: String = "Instancia"): String =
        testManifest(themes = listOf(testTheme("Tema A")), instanceName = nomeInstancia)

    @Test
    fun `sanitizeInstanceFileName troca caractere inseguro por underscore e acrescenta extensao zip`() {
        assertEquals("Tema_Batalha.zip", sanitizeInstanceFileName("Tema/Batalha"))
    }

    @Test
    fun `sanitizeInstanceFileName troca tambem letra acentuada, caso real de nome em portugues`() {
        // decisions/0046, decisão 3: a regra é simples (só letra ASCII, dígito, ponto, underscore
        // e hífen passam), de propósito -- sem transliteração de acento, mesmo raciocínio já usado
        // em decisions/0010 (não proteger contra um problema sem necessidade concreta demonstrada).
        // O nome final fica feio, mas continua seguro e único o bastante pra não colidir com
        // qualquer outra instância cujo nome não seja, caractere a caractere, idêntico a este.
        assertEquals("Hist_ria.zip", sanitizeInstanceFileName("História"))
    }

    @Test
    fun `sanitizeInstanceFileName preserva letra, digito, ponto, underscore e hifen`() {
        assertEquals("Instancia-01_v2.0.zip", sanitizeInstanceFileName("Instancia-01_v2.0"))
    }

    @Test
    fun `sanitizeInstanceFileName devolve nome de reserva quando o nome fica vazio apos aparar espacos`() {
        assertEquals("instancia.zip", sanitizeInstanceFileName("   "))
    }

    // sanitizeFileNameBase nunca acrescenta ".zip" -- ela existe justamente pra servir quem nomeia
    // outro tipo de arquivo a partir do mesmo nome de instância (ex.: relatório CSV/PDF, app/report)
    // sem herdar a extensão do pacote guardado. Achado real: antes de sanitizeFileNameBase existir,
    // MotorApp.kt reaproveitava sanitizeInstanceFileName direto pro relatório, produzindo nomes como
    // "Instancia.zip.csv" -- ver findings.md.
    @Test
    fun `sanitizeFileNameBase nao acrescenta extensao nenhuma`() {
        assertEquals("Tema_Batalha", sanitizeFileNameBase("Tema/Batalha"))
        assertEquals("instancia", sanitizeFileNameBase("   "))
    }

    @Test
    fun `sanitizeInstanceFileName reaproveita sanitizeFileNameBase, so acrescentando zip`() {
        assertEquals("${sanitizeFileNameBase("Qualquer Nome")}.zip", sanitizeInstanceFileName("Qualquer Nome"))
    }

    @Test
    fun `storeContentPackage guarda o pacote valido no diretorio e devolve a instancia`() {
        val zip = buildContentPackageZip(manifestValido("Instancia Valida"))

        val resultado = storeContentPackage(zip, diretorioTemporario)

        assertTrue(resultado.violations.isEmpty())
        assertEquals("Instancia Valida", resultado.instance!!.name)
        assertTrue(File(diretorioTemporario, "Instancia_Valida.zip").exists())
    }

    @Test
    fun `storeContentPackage nao grava nada quando o pacote e invalido`() {
        val zip = buildContentPackageZip("""{"schema_version": "2.0.0"}""")

        val resultado = storeContentPackage(zip, diretorioTemporario)

        assertNull(resultado.instance)
        assertTrue(resultado.violations.isNotEmpty())
        assertEquals(0, diretorioTemporario.listFiles()?.size ?: 0)
    }

    @Test
    fun `storeContentPackage recusa um arquivo que nao e um zip valido, sem gravar nada`() {
        val arquivoNaoZip = File.createTempFile("nao-e-zip", ".zip")
        arquivoNaoZip.writeText("isto nao e um arquivo zip")

        val resultado = storeContentPackage(arquivoNaoZip, diretorioTemporario)

        assertNull(resultado.instance)
        assertTrue(resultado.violations.single() is ContentViolation.InvalidManifest)
        assertEquals(0, diretorioTemporario.listFiles()?.size ?: 0)

        arquivoNaoZip.delete()
    }

    @Test
    fun `storeContentPackage substitui o pacote antigo quando o nome da instancia ja existe`() {
        storeContentPackage(buildContentPackageZip(manifestValido("Instancia Repetida")), diretorioTemporario)

        val segundaVersao = manifestValido("Instancia Repetida").replace("Tema A", "Tema B")
        val resultado = storeContentPackage(buildContentPackageZip(segundaVersao), diretorioTemporario)

        assertTrue(resultado.violations.isEmpty())
        assertEquals(1, diretorioTemporario.listFiles()?.size)
        val instanciasGuardadas = listStoredContentInstances(diretorioTemporario)
        assertEquals("Tema B", instanciasGuardadas.single().themes.single().name)
    }

    @Test
    fun `listStoredContentInstances devolve lista vazia quando o diretorio nao tem nenhum pacote`() {
        assertTrue(listStoredContentInstances(diretorioTemporario).isEmpty())
    }

    @Test
    fun `listStoredContentInstances devolve uma instancia por pacote ja guardado`() {
        storeContentPackage(buildContentPackageZip(manifestValido("Primeira Instancia")), diretorioTemporario)
        storeContentPackage(buildContentPackageZip(manifestValido("Segunda Instancia")), diretorioTemporario)

        val instancias = listStoredContentInstances(diretorioTemporario).map { it.name }

        assertEquals(setOf("Primeira Instancia", "Segunda Instancia"), instancias.toSet())
    }
}
