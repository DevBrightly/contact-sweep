package com.devbrightly.contactsweep.data

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import com.devbrightly.contactsweep.data.WhatsAppDetectionLogic.RawAggregatedContact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Local-only repository reading and deleting Android contacts via [ContentResolver].
 * Never makes network requests.
 */
class ContactsRepository(
    private val context: Context,
) {
    private val contentResolver: ContentResolver = context.contentResolver

    private data class MutableContactBuilder(
        val contactId: Long,
        var lookupKey: String = "",
        var displayName: String = "",
        var photoUri: String? = null,
        val phoneNumbers: MutableList<String> = mutableListOf(),
        val emails: MutableList<String> = mutableListOf(),
        val accountTypes: MutableSet<String> = mutableSetOf(),
        val mimeTypes: MutableSet<String> = mutableSetOf(),
    )

    suspend fun scanContacts(): ScanSummary = withContext(Dispatchers.IO) {
        val builders = LinkedHashMap<Long, MutableContactBuilder>()
        var syncedWaCount = 0
        var syncedWaBusinessCount = 0

        // Pass 1: Read RawContacts to learn which account types (e.g. com.whatsapp) belong to each contactId.
        val rawProjection = arrayOf(
            ContactsContract.RawContacts.CONTACT_ID,
            ContactsContract.RawContacts.ACCOUNT_TYPE,
        )
        contentResolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            rawProjection,
            "${ContactsContract.RawContacts.DELETED} = 0",
            null,
            null,
        )?.use { cursor ->
            val contactIdIdx = cursor.getColumnIndex(ContactsContract.RawContacts.CONTACT_ID)
            val accountTypeIdx = cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
            while (cursor.moveToNext()) {
                if (contactIdIdx == -1 || cursor.isNull(contactIdIdx)) continue
                val contactId = cursor.getLong(contactIdIdx)
                val accountType = if (accountTypeIdx != -1) cursor.getString(accountTypeIdx) else null

                val builder = builders.getOrPut(contactId) { MutableContactBuilder(contactId) }
                if (!accountType.isNullOrBlank()) {
                    builder.accountTypes.add(accountType)
                    if (WhatsAppDetectionLogic.isWhatsAppAccountType(accountType)) {
                        syncedWaCount++
                    } else if (WhatsAppDetectionLogic.isWhatsAppBusinessAccountType(accountType)) {
                        syncedWaBusinessCount++
                    }
                }
            }
        }

        // Pass 2: Read aggregated Contact display names, lookup keys, and thumbnails.
        val contactProjection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
        )
        contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            contactProjection,
            null,
            null,
            null,
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
            val lookupIdx = cursor.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
            val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val photoIdx = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)

            while (cursor.moveToNext()) {
                if (idIdx == -1 || cursor.isNull(idIdx)) continue
                val contactId = cursor.getLong(idIdx)
                val builder = builders.getOrPut(contactId) { MutableContactBuilder(contactId) }
                if (lookupIdx != -1) builder.lookupKey = cursor.getString(lookupIdx).orEmpty()
                if (nameIdx != -1) builder.displayName = cursor.getString(nameIdx).orEmpty()
                if (photoIdx != -1) builder.photoUri = cursor.getString(photoIdx)
            }
        }

        // Pass 3: Read Data rows in a single query for phones, emails, and WhatsApp MIME types.
        val dataProjection = arrayOf(
            ContactsContract.Data.CONTACT_ID,
            ContactsContract.Data.MIMETYPE,
            ContactsContract.Data.DATA1,
        )
        contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            dataProjection,
            null,
            null,
            null,
        )?.use { cursor ->
            val contactIdIdx = cursor.getColumnIndex(ContactsContract.Data.CONTACT_ID)
            val mimeIdx = cursor.getColumnIndex(ContactsContract.Data.MIMETYPE)
            val data1Idx = cursor.getColumnIndex(ContactsContract.Data.DATA1)

            while (cursor.moveToNext()) {
                if (contactIdIdx == -1 || cursor.isNull(contactIdIdx)) continue
                val contactId = cursor.getLong(contactIdIdx)
                val builder = builders[contactId] ?: continue
                val mimeType = if (mimeIdx != -1) cursor.getString(mimeIdx) else null
                val data1 = if (data1Idx != -1) cursor.getString(data1Idx) else null

                if (!mimeType.isNullOrBlank()) {
                    builder.mimeTypes.add(mimeType)
                    when (mimeType) {
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> {
                            if (!data1.isNullOrBlank()) builder.phoneNumbers.add(data1)
                        }
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> {
                            if (!data1.isNullOrBlank()) builder.emails.add(data1)
                        }
                    }
                }
            }
        }

        val health = WhatsAppHealth(
            isWhatsAppInstalled = isPackageInstalled(WhatsAppDetectionLogic.PACKAGE_WHATSAPP),
            isWhatsAppBusinessInstalled = isPackageInstalled(WhatsAppDetectionLogic.PACKAGE_WHATSAPP_BUSINESS),
            syncedWhatsAppContactsCount = syncedWaCount,
            syncedWhatsAppBusinessContactsCount = syncedWaBusinessCount,
        )

        val rawRecords = builders.values.map { b ->
            RawAggregatedContact(
                contactId = b.contactId,
                lookupKey = b.lookupKey,
                displayName = b.displayName,
                phoneNumbers = b.phoneNumbers,
                emails = b.emails,
                accountTypes = b.accountTypes,
                mimeTypes = b.mimeTypes,
                photoUri = b.photoUri,
            )
        }

        WhatsAppDetectionLogic.classifyContacts(rawRecords, health)
    }

    suspend fun writeBackup(uri: Uri, contacts: List<PhoneContact>): Int = withContext(Dispatchers.IO) {
        val vcardContent = VCardExporter.buildVCard(contacts)
        contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(vcardContent.toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: error("Could not open backup destination for writing")
        contacts.size
    }

    suspend fun deleteContacts(
        contacts: List<PhoneContact>,
        onProgress: (DeleteProgress) -> Unit,
    ): DeleteResult = withContext(Dispatchers.IO) {
        var deletedCount = 0
        val failedNames = mutableListOf<String>()

        contacts.forEachIndexed { index, contact ->
            onProgress(
                DeleteProgress(
                    completed = index,
                    total = contacts.size,
                    currentContactName = contact.displayName,
                )
            )
            val deleted = deleteSingleContact(contact)
            if (deleted) {
                deletedCount++
            } else {
                failedNames.add(contact.displayName)
            }
        }

        onProgress(
            DeleteProgress(
                completed = contacts.size,
                total = contacts.size,
                currentContactName = "",
            )
        )

        DeleteResult(
            deletedCount = deletedCount,
            failedCount = failedNames.size,
            failedNames = failedNames,
        )
    }

    private fun deleteSingleContact(contact: PhoneContact): Boolean {
        val lookupUri = if (contact.lookupKey.isNotBlank()) {
            ContactsContract.Contacts.getLookupUri(contact.contactId, contact.lookupKey)
        } else {
            Uri.withAppendedPath(
                ContactsContract.Contacts.CONTENT_URI,
                contact.contactId.toString(),
            )
        }
        return try {
            val rowsDeleted = contentResolver.delete(lookupUri, null, null)
            rowsDeleted > 0
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    fun getOpenWhatsAppIntent(): Intent? {
        val pm = context.packageManager
        return pm.getLaunchIntentForPackage(WhatsAppDetectionLogic.PACKAGE_WHATSAPP)
            ?: pm.getLaunchIntentForPackage(WhatsAppDetectionLogic.PACKAGE_WHATSAPP_BUSINESS)
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
