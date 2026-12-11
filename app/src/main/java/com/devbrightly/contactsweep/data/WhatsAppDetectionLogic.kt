package com.devbrightly.contactsweep.data

/**
 * Pure-Kotlin aggregation and WhatsApp classification logic so it can be unit-tested
 * on the JVM without Android framework dependencies.
 */
object WhatsAppDetectionLogic {

    const val PACKAGE_WHATSAPP = "com.whatsapp"
    const val PACKAGE_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    private const val MIME_WHATSAPP_PREFIX = "vnd.android.cursor.item/vnd.com.whatsapp."
    private const val MIME_WHATSAPP_W4B_PREFIX = "vnd.android.cursor.item/vnd.com.whatsapp.w4b."

    data class RawAggregatedContact(
        val contactId: Long,
        val lookupKey: String,
        val displayName: String,
        val phoneNumbers: List<String>,
        val emails: List<String>,
        val accountTypes: Set<String>,
        val mimeTypes: Set<String>,
        val photoUri: String?,
    )

    fun isWhatsAppAccountType(accountType: String?): Boolean {
        return accountType == PACKAGE_WHATSAPP
    }

    fun isWhatsAppBusinessAccountType(accountType: String?): Boolean {
        return accountType == PACKAGE_WHATSAPP_BUSINESS
    }

    fun isWhatsAppMimeType(mimeType: String?): Boolean {
        if (mimeType == null) return false
        return mimeType.startsWith(MIME_WHATSAPP_PREFIX) && !mimeType.startsWith(MIME_WHATSAPP_W4B_PREFIX)
    }

    fun isWhatsAppBusinessMimeType(mimeType: String?): Boolean {
        if (mimeType == null) return false
        return mimeType.startsWith(MIME_WHATSAPP_W4B_PREFIX)
    }

    /**
     * Normalizes phone strings only for deduplication display (keeps original formatting
     * for display/vCard export while collapsing trivial formatting duplicates).
     */
    fun deduplicatePhones(rawPhones: List<String>): List<String> {
        val seenNormalized = HashSet<String>()
        val result = ArrayList<String>(rawPhones.size)
        for (raw in rawPhones) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) continue
            val normalized = trimmed.filter { it.isDigit() || it == '+' }
            val dedupKey = normalized.ifEmpty { trimmed }
            if (seenNormalized.add(dedupKey)) {
                result.add(trimmed)
            }
        }
        return result
    }

    fun classifyContacts(
        rawRecords: List<RawAggregatedContact>,
        health: WhatsAppHealth,
    ): ScanSummary {
        var skippedNoPhoneCount = 0
        var onWhatsAppCount = 0
        var notOnWhatsAppCount = 0
        val classified = ArrayList<PhoneContact>(rawRecords.size)

        for (record in rawRecords) {
            val phones = deduplicatePhones(record.phoneNumbers)
            if (phones.isEmpty()) {
                skippedNoPhoneCount++
                continue
            }

            val isOnWhatsApp = record.accountTypes.any(::isWhatsAppAccountType) ||
                record.mimeTypes.any(::isWhatsAppMimeType)
            val isOnWhatsAppBusiness = record.accountTypes.any(::isWhatsAppBusinessAccountType) ||
                record.mimeTypes.any(::isWhatsAppBusinessMimeType)

            val contact = PhoneContact(
                contactId = record.contactId,
                lookupKey = record.lookupKey,
                displayName = record.displayName.ifBlank { phones.first() },
                phoneNumbers = phones,
                emails = record.emails.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                accountTypes = record.accountTypes,
                photoUri = record.photoUri,
                isOnWhatsApp = isOnWhatsApp,
                isOnWhatsAppBusiness = isOnWhatsAppBusiness,
            )

            if (contact.isRegisteredOnAnyWhatsApp) {
                onWhatsAppCount++
            } else {
                notOnWhatsAppCount++
            }
            classified.add(contact)
        }

        classified.sortBy { it.displayName.lowercase() }

        return ScanSummary(
            contacts = classified,
            totalContactsWithPhones = classified.size,
            onWhatsAppCount = onWhatsAppCount,
            notOnWhatsAppCount = notOnWhatsAppCount,
            skippedNoPhoneCount = skippedNoPhoneCount,
            health = health,
        )
    }

    fun filterContacts(
        contacts: List<PhoneContact>,
        filter: ContactFilter,
        query: String,
    ): List<PhoneContact> {
        val trimmedQuery = query.trim().lowercase()
        return contacts.filter { contact ->
            val matchesFilter = when (filter) {
                ContactFilter.NOT_ON_WHATSAPP -> !contact.isRegisteredOnAnyWhatsApp
                ContactFilter.ON_WHATSAPP -> contact.isRegisteredOnAnyWhatsApp
                ContactFilter.ALL -> true
            }
            if (!matchesFilter) return@filter false
            if (trimmedQuery.isEmpty()) return@filter true

            contact.displayName.lowercase().contains(trimmedQuery) ||
                contact.phoneNumbers.any { it.lowercase().contains(trimmedQuery) }
        }
    }
}
