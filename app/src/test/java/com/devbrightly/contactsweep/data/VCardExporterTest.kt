package com.devbrightly.contactsweep.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VCardExporterTest {

    @Test
    fun `buildVCard formats contacts with RFC2426 escaping`() {
        val contacts = listOf(
            PhoneContact(
                contactId = 10L,
                lookupKey = "k10",
                displayName = "Doe, Jane; Jr.",
                phoneNumbers = listOf("+1 555-0199"),
                emails = listOf("jane@example.com"),
                accountTypes = setOf("com.google"),
                photoUri = null,
                isOnWhatsApp = false,
                isOnWhatsAppBusiness = false,
            ),
        )

        val vcf = VCardExporter.buildVCard(contacts)

        assertTrue(vcf.contains("BEGIN:VCARD\r\n"))
        assertTrue(vcf.contains("VERSION:3.0\r\n"))
        assertTrue(vcf.contains("FN:Doe\\, Jane\\; Jr.\r\n"))
        assertTrue(vcf.contains("TEL;TYPE=CELL:+1 555-0199\r\n"))
        assertTrue(vcf.contains("EMAIL;TYPE=INTERNET:jane@example.com\r\n"))
        assertTrue(vcf.endsWith("END:VCARD\r\n"))
    }

    @Test
    fun `buildVCard returns empty string for empty list`() {
        assertEquals("", VCardExporter.buildVCard(emptyList()))
    }
}
