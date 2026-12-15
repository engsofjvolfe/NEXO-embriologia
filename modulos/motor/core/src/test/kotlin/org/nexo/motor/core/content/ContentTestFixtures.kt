package org.nexo.motor.core.content

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Construtores de manifesto e de pacote .zip compartilhados entre ContentImportTest,
// ContentPackageArchiveTest e ContentPackageStorageTest -- um só lugar, em vez de cada teste
// montar o próprio JSON/zip de exemplo à parte.

internal fun buildZip(entries: Map<String, ByteArray>): File {
    val file = File.createTempFile("content-package", ".zip")
    file.deleteOnExit()
    ZipOutputStream(file.outputStream()).use { zip ->
        entries.forEach { (name, bytes) ->
            zip.putNextEntry(ZipEntry(name))
            zip.write(bytes)
            zip.closeEntry()
        }
    }
    return file
}

internal fun buildContentPackageZip(manifestJson: String): File =
    buildZip(mapOf("content.json" to manifestJson.toByteArray()))

internal fun testFrame(tagId: String, image: String = "img.png", summaryFragment: String? = "fragmento de resumo") =
    """{"tag_id": "$tagId", "image": "$image"${summaryFragment?.let { ", \"summary_fragment\": \"$it\"" } ?: ""}}"""

internal fun testEvent(
    name: String,
    ordering: String = "standalone",
    position: Int? = null,
    hintEnabled: Boolean = false,
    hintContent: String? = null,
    frames: List<String> = listOf(testFrame("01")),
): String {
    val positionField = position?.let { "\"position\": $it," } ?: ""
    val hintContentField = hintContent?.let { "\"hint_content\": \"$it\"," } ?: ""
    return """
        {
          "name": "$name",
          "ordering": "$ordering",
          $positionField
          "zero_mark": { "image": "zero.png" },
          "hint_enabled": $hintEnabled,
          $hintContentField
          "frames": [${frames.joinToString(",")}]
        }
    """.trimIndent()
}

internal fun testTheme(
    name: String,
    ordering: String = "standalone",
    position: Int? = null,
    events: List<String> = listOf(testEvent("Evento 1")),
): String {
    val positionField = position?.let { "\"position\": $it," } ?: ""
    return """
        {
          "name": "$name",
          "ordering": "$ordering",
          $positionField
          "events": [${events.joinToString(",")}]
        }
    """.trimIndent()
}

internal fun testManifest(
    themes: List<String>,
    schemaVersion: String = "3.0.0",
    instanceName: String = "Instancia",
    collectionPurpose: String = "Acompanhar o progresso e gerar o relatório individual",
): String =
    """
        {
          "schema_version": "$schemaVersion",
          "instance": {
            "name": "$instanceName",
            "retention_period": "P6M",
            "collection_purpose": "$collectionPurpose",
            "themes": [${themes.joinToString(",")}]
          }
        }
    """.trimIndent()
