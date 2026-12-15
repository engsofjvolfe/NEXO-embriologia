package org.nexo.motor.core.content

import java.io.File

private val UNSAFE_FILE_NAME_CHARACTERS = Regex("[^A-Za-z0-9._-]")

fun sanitizeInstanceFileName(instanceName: String): String {
    val sanitized = instanceName.trim().replace(UNSAFE_FILE_NAME_CHARACTERS, "_")
    return "${sanitized.ifEmpty { "instancia" }}.zip"
}

// `sourceFile` pode ser qualquer arquivo escolhido pela pessoa -- diferente dos outros pontos
// deste pacote, que já recebem um .zip conhecido de antemão, aqui o arquivo precisa ser tratado
// como potencialmente inválido (não ser um .zip, não ter content.json dentro).
fun storeContentPackage(sourceFile: File, storageDirectory: File): ContentImportResult {
    val manifest = try {
        ContentPackageArchive(sourceFile).use { it.readManifest() }
    } catch (e: Exception) {
        return ContentImportResult(
            null,
            listOf(ContentViolation.InvalidManifest("não foi possível ler o pacote como um arquivo .zip válido: ${e.message}")),
        )
    }

    val result = importContentPackage(manifest)
    val instance = result.instance ?: return result

    storageDirectory.mkdirs()
    sourceFile.copyTo(File(storageDirectory, sanitizeInstanceFileName(instance.name)), overwrite = true)

    return result
}

fun listStoredContentInstances(storageDirectory: File): List<ContentInstance> {
    val files = storageDirectory.listFiles() ?: return emptyList()
    return files.mapNotNull { file ->
        val manifest = try {
            ContentPackageArchive(file).use { it.readManifest() }
        } catch (e: Exception) {
            return@mapNotNull null
        }
        importContentPackage(manifest).instance
    }
}
