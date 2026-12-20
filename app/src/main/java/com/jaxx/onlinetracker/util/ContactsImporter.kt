package com.jaxx.onlinetracker.util

import android.content.Context
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Importa apenas nome e número de telefone dos contactos do dispositivo,
 * estritamente após o utilizador conceder a permissão READ_CONTACTS.
 */
object ContactsImporter {

    suspend fun loadDeviceContacts(context: Context): List<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<Pair<String, String>>()
            val seen = mutableSetOf<String>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} COLLATE NOCASE ASC"
            )?.use { cursor ->
                val nameIdx = cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY
                )
                val phoneIdx = cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIdx)?.trim().orEmpty()
                    val phone = cursor.getString(phoneIdx)?.trim().orEmpty()
                    val key = "${name.lowercase()}|${phone.filter { it.isDigit() }}"
                    if (name.isNotEmpty() && seen.add(key)) {
                        result.add(name to phone)
                    }
                }
            }
            result
        }
}
