package com.devbrightly.contactsweep.data

/**
 * Aggregated phone contact on the device with WhatsApp registration status
 * inferred from Android's ContactsProvider sync entries.
 */
data class PhoneContact(
    val contactId: Long,
    val lookupKey: String,
    val displayName: String,
    val phoneNumbers: List<String>,
    val emails: List<String>,
    val accountTypes: Set<String>,
    val photoUri: String?,
    val isOnWhatsApp: Boolean,
    val isOnWhatsAppBusiness: Boolean,
) {
    val isRegisteredOnAnyWhatsApp: Boolean
        get() = isOnWhatsApp || isOnWhatsAppBusiness

    val primaryPhone: String
        get() = phoneNumbers.firstOrNull().orEmpty()

    val initials: String
        get() {
            val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "#"
                parts.size == 1 -> parts.first().take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

enum class SyncWarningLevel {
    NONE,
    WHATSAPP_NOT_INSTALLED,
    NO_WHATSAPP_SYNC_DATA,
}

data class WhatsAppHealth(
    val isWhatsAppInstalled: Boolean,
    val isWhatsAppBusinessInstalled: Boolean,
    val syncedWhatsAppContactsCount: Int,
    val syncedWhatsAppBusinessContactsCount: Int,
) {
    val isAnyWhatsAppInstalled: Boolean
        get() = isWhatsAppInstalled || isWhatsAppBusinessInstalled

    val totalSyncedCount: Int
        get() = syncedWhatsAppContactsCount + syncedWhatsAppBusinessContactsCount

    val warningLevel: SyncWarningLevel
        get() = when {
            !isAnyWhatsAppInstalled -> SyncWarningLevel.WHATSAPP_NOT_INSTALLED
            totalSyncedCount == 0 -> SyncWarningLevel.NO_WHATSAPP_SYNC_DATA
            else -> SyncWarningLevel.NONE
        }
}

enum class ContactFilter {
    NOT_ON_WHATSAPP,
    ON_WHATSAPP,
    ALL,
}

data class ScanSummary(
    val contacts: List<PhoneContact>,
    val totalContactsWithPhones: Int,
    val onWhatsAppCount: Int,
    val notOnWhatsAppCount: Int,
    val skippedNoPhoneCount: Int,
    val health: WhatsAppHealth,
)

data class DeleteProgress(
    val completed: Int,
    val total: Int,
    val currentContactName: String,
)

data class DeleteResult(
    val deletedCount: Int,
    val failedCount: Int,
    val failedNames: List<String>,
)
