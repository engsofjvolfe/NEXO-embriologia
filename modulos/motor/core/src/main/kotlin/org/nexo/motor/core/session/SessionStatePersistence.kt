package org.nexo.motor.core.session

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

// decisions/0011: JSON legível. writeJsonFile/readJsonFile são o código comum do núcleo pra gravar
// e ler um dado num arquivo -- quem precisa disso usa estas duas, nunca uma segunda cópia delas.
private val json = Json { prettyPrint = true }

internal fun <T> writeJsonFile(file: File, serializer: KSerializer<T>, value: T) {
    file.writeText(json.encodeToString(serializer, value))
}

internal fun <T> readJsonFile(file: File, serializer: KSerializer<T>): T? {
    if (!file.exists()) return null
    return json.decodeFromString(serializer, file.readText())
}

fun saveSessionState(state: SessionState, file: File) {
    writeJsonFile(file, SessionState.serializer(), state)
}

fun loadSessionState(file: File): SessionState? = readJsonFile(file, SessionState.serializer())

fun deleteSessionState(file: File) {
    file.delete()
}
