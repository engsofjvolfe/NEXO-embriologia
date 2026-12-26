package org.nexo.motor.app.report

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor

// Provedor de teste no lugar do MediaStore (registrado com Robolectric.setupContentProvider no
// endereço MediaStore.AUTHORITY): cria a entrada pedida, mas não abre o arquivo de destino --
// openFile devolve nulo, o mesmo retorno que faz ContentResolver.openOutputStream devolver nulo no
// Android de verdade (a própria API documenta esse retorno como possível). Compartilhado entre
// ReportFileWriterTest.kt e MotorAppTest.kt, em vez de cada um montar o próprio.
internal class DestinationNotOpenedProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun insert(uri: Uri, values: ContentValues?): Uri = Uri.withAppendedPath(uri, "1")

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? = null

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
