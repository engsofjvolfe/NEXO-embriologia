package org.nexo.motor.app.ui

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Construtor de manifesto e de pacote .zip de teste compartilhado entre os testes do módulo `app`
// que precisam de um pacote de conteúdo real guardado de verdade (ImportPickedContentPackageTest,
// MotorAppTest) -- um só lugar, em vez de cada teste montar o próprio JSON/zip de exemplo à parte,
// mesmo papel que core/content/ContentTestFixtures.kt já cumpre pros testes de `core`.

internal fun contentPackageManifest(
    instanceName: String = "Instância de teste",
    themeName: String = "Tema de teste",
    eventNames: List<String> = listOf("Evento 1"),
): String {
    val eventsJson = eventNames.joinToString(",") { eventName ->
        """
        {
          "name": "$eventName",
          "ordering": "standalone",
          "zero_mark": { "image": "zero.png" },
          "hint_enabled": false,
          "frames": [
            { "tag_id": "AA", "image": "frame.png", "summary_fragment": "fragmento" }
          ]
        }
        """.trimIndent()
    }
    return """
        {
          "schema_version": "3.0.0",
          "instance": {
            "name": "$instanceName",
            "retention_period": "P1Y",
            "collection_purpose": "teste",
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

internal fun contentPackageZip(manifest: String): File {
    val file = File.createTempFile("pacote-de-conteudo-teste", ".zip")
    file.deleteOnExit()
    ZipOutputStream(file.outputStream()).use { zip ->
        zip.putNextEntry(ZipEntry("content.json"))
        zip.write(manifest.toByteArray())
        zip.closeEntry()
    }
    return file
}
