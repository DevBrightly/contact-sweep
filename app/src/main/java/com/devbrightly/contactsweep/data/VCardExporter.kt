package com.devbrightly.contactsweep.data

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Generates standard vCard 3.0 (.vcf) backups so users can safely restore
 * deleted contacts on Android, Google Contacts, or iOS without any cloud backend.
 */
object VCardExporter {

    private val fileTimestampFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")

    fun suggestedBackupFileName(now: LocalDateTime = LocalDateTime.now()): String {
        return "contact-sweep-backup-${now.format(fileTimestampFormatter)}.vcf"
    }

    fun buildVCard(contacts: List<PhoneContact>): String {
        if (contacts.isEmpty()) return ""

        val sb = StringBuilder()
        for (contact in contacts) {
            val safeName = escapeVCardValue(contact.displayName)
            sb.append("BEGIN:VCARD\r\n")
            sb.append("VERSION:3.0\r\n")
            sb.append("FN:").append(safeName).append("\r\n")
            sb.append("N:;").append(safeName).append(";;;\r\n")

            for (phone in contact.phoneNumbers) {
                val safePhone = phone.replace("\r", "").replace("\n", "").trim()
                if (safePhone.isNotEmpty()) {
                    sb.append("TEL;TYPE=CELL:").append(safePhone).append("\r\n")
                }
            }

            for (email in contact.emails) {
                val safeEmail = escapeVCardValue(email)
                if (safeEmail.isNotEmpty()) {
                    sb.append("EMAIL;TYPE=INTERNET:").append(safeEmail).append("\r\n")
                }
            }

            sb.append("END:VCARD\r\n")
        }
        return sb.toString()
    }

    private fun escapeVCardValue(value: String): String {
        return value
            .replace("\\", "\\\\")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n")
            .replace("\r", "")
            .replace(";", "\\;")
            .replace(",", "\\,")
    }
}
