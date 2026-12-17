package org.nexo.motor.app.ui

import android.graphics.Bitmap
import android.graphics.Color
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Construtor de manifesto e de pacote .zip de teste compartilhado entre os testes do módulo `app`
// que precisam de um pacote de conteúdo real guardado de verdade (ImportPickedContentPackageTest,
// MotorAppTest) -- um só lugar, em vez de cada teste montar o próprio JSON/zip de exemplo à parte,
// mesmo papel que core/content/ContentTestFixtures.kt já cumpre pros testes de `core`.

/** Um evento dentro do manifesto de teste -- `ordering`/`position` default (avulso, um só
 * fotograma) reproduzem exatamente o manifesto mínimo de antes desta tarefa, sem quebrar nenhum
 * teste que já dependia dele (ex.: ImportPickedContentPackageTest.kt). */
internal data class TestEventSpec(
    val name: String,
    val frameCount: Int = 1,
    val ordering: String = "standalone",
    val position: Int? = null,
    val hintEnabled: Boolean = false,
)

internal fun contentPackageManifest(
    instanceName: String = "Instância de teste",
    themeName: String = "Tema de teste",
    events: List<TestEventSpec> = listOf(TestEventSpec(name = "Evento 1")),
    // decisions/0051, achado de revisão (revisor-testes, findings.md 2026-12-17): parametrizáveis
    // pra algum teste poder provar que um valor exibido na tela vem do dado real da instância, não
    // de uma coincidência fixa com o padrão abaixo -- mesmos valores de sempre como padrão, não
    // quebra teste existente.
    retentionPeriod: String = "P1Y",
    collectionPurpose: String = "teste",
): String {
    // tag_id precisa casar com ^[0-9A-F]+$ (PD-IMP-01) e ser único em todo o pacote -- um contador
    // hexadecimal crescente garante as duas coisas sem precisar nomear cada peça à mão.
    var nextTagIdValue = 0xAA
    fun nextTagId(): String = (nextTagIdValue++).toString(16).uppercase()

    val eventsJson = events.joinToString(",") { spec ->
        val framesJson = (1..spec.frameCount).joinToString(",") {
            """{ "tag_id": "${nextTagId()}", "image": "frame.png", "summary_fragment": "fragmento" }"""
        }
        val positionJson = spec.position?.let { ""","position": $it""" } ?: ""
        """
        {
          "name": "${spec.name}",
          "ordering": "${spec.ordering}"$positionJson,
          "zero_mark": { "image": "zero.png" },
          "hint_enabled": ${spec.hintEnabled},
          "frames": [$framesJson]
        }
        """.trimIndent()
    }
    return """
        {
          "schema_version": "3.0.0",
          "instance": {
            "name": "$instanceName",
            "retention_period": "$retentionPeriod",
            "collection_purpose": "$collectionPurpose",
            "themes": [
              {
                "name": "$themeName",
                "ordering": "standalone",
                "events": [$eventsJson]
              }
            ]
          }
        }
    """.trimIndent()
}

// `frame.png`/`zero.png` (nomes fixos já usados por contentPackageManifest, acima) precisam
// existir de verdade dentro do pacote -- a tela de jogo passa a decodificar essa imagem de
// verdade (decisions/0038, decisions/0050), não só ler o caminho como texto. `internal` (não
// `private`) porque SessionGameScreenTest.kt também reaproveita esta função, em vez de manter
// uma cópia própria -- a cor é parâmetro porque SessionGameScreenTest.kt precisa de uma cor
// conhecida pra conferir o pixel de verdade exibido na tela, não só que "uma imagem" apareceu.
internal fun onePixelPngBytes(color: Int = Color.BLACK): ByteArray {
    val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    bitmap.setPixel(0, 0, color)
    val output = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
    return output.toByteArray()
}

internal fun contentPackageZip(manifest: String): File {
    val file = File.createTempFile("pacote-de-conteudo-teste", ".zip")
    file.deleteOnExit()
    val imageBytes = onePixelPngBytes()
    ZipOutputStream(file.outputStream()).use { zip ->
        zip.putNextEntry(ZipEntry("content.json"))
        zip.write(manifest.toByteArray())
        zip.closeEntry()
        zip.putNextEntry(ZipEntry("frame.png"))
        zip.write(imageBytes)
        zip.closeEntry()
        zip.putNextEntry(ZipEntry("zero.png"))
        zip.write(imageBytes)
        zip.closeEntry()
    }
    return file
}
