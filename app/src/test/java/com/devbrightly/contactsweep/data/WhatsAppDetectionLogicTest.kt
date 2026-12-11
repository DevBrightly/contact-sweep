package com.devbrightly.contactsweep.data

import com.devbrightly.contactsweep.data.WhatsAppDetectionLogic.RawAggregatedContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppDetectionLogicTest {

    private val healthyWhatsApp = WhatsAppHealth(
        isWhatsAppInstalled = true,
        isWhatsAppBusinessInstalled = false,
        syncedWhatsAppContactsCount = 12,
        syncedWhatsAppBusinessContactsCount = 0,
    )

    @Test
    fun `classifyContacts detects WhatsApp, WhatsApp Business, and non-WhatsApp contacts`() {
        val records = listOf(
            RawAggregatedContact(
                contactId = 1L,
                lookupKey = "k1",
                displayName = "Alice",
                phoneNumbers = listOf("+1 555 0101", "+15550101"),
                emails = listOf("alice@example.com"),
                accountTypes = setOf("com.google", "com.whatsapp"),
                mimeTypes = setOf("vnd.android.cursor.item/phone_v2"),
                photoUri = null,
            ),
            RawAggregatedContact(
                contactId = 2L,
                lookupKey = "k2",
                displayName = "Bob Bakery",
                phoneNumbers = listOf("+1 555 0102"),
                emails = emptyList(),
                accountTypes = setOf("com.google"),
                mimeTypes = setOf("vnd.android.cursor.item/vnd.com.whatsapp.w4b.profile"),
                photoUri = null,
            ),
            RawAggregatedContact(
                contactId = 3L,
                lookupKey = "k3",
                displayName = "Charlie",
                phoneNumbers = listOf("+1 555 0103"),
                emails = emptyList(),
                accountTypes = setOf("com.google"),
                mimeTypes = setOf("vnd.android.cursor.item/phone_v2"),
                photoUri = null,
            ),
            RawAggregatedContact(
                contactId = 4L,
                lookupKey = "k4",
                displayName = "Email Only",
                phoneNumbers = emptyList(),
                emails = listOf("only@example.com"),
                accountTypes = setOf("com.google"),
                mimeTypes = setOf("vnd.android.cursor.item/email_v2"),
                photoUri = null,
            ),
        )

        val summary = WhatsAppDetectionLogic.classifyContacts(records, healthyWhatsApp)

        assertEquals(3, summary.totalContactsWithPhones)
        assertEquals(2, summary.onWhatsAppCount)
        assertEquals(1, summary.notOnWhatsAppCount)
        assertEquals(1, summary.skippedNoPhoneCount)

        val alice = summary.contacts.first { it.contactId == 1L }
        assertTrue(alice.isOnWhatsApp)
        assertFalse(alice.isOnWhatsAppBusiness)
        assertEquals(listOf("+1 555 0101"), alice.phoneNumbers)

        val bob = summary.contacts.first { it.contactId == 2L }
        assertFalse(bob.isOnWhatsApp)
        assertTrue(bob.isOnWhatsAppBusiness)
        assertTrue(bob.isRegisteredOnAnyWhatsApp)

        val charlie = summary.contacts.first { it.contactId == 3L }
        assertFalse(charlie.isRegisteredOnAnyWhatsApp)
    }

    @Test
    fun `health warning triggers when WhatsApp is not installed or has zero synced contacts`() {
        val notInstalled = WhatsAppHealth(
            isWhatsAppInstalled = false,
            isWhatsAppBusinessInstalled = false,
            syncedWhatsAppContactsCount = 0,
            syncedWhatsAppBusinessContactsCount = 0,
        )
        assertEquals(SyncWarningLevel.WHATSAPP_NOT_INSTALLED, notInstalled.warningLevel)

        val noSyncData = WhatsAppHealth(
            isWhatsAppInstalled = true,
            isWhatsAppBusinessInstalled = false,
            syncedWhatsAppContactsCount = 0,
            syncedWhatsAppBusinessContactsCount = 0,
        )
        assertEquals(SyncWarningLevel.NO_WHATSAPP_SYNC_DATA, noSyncData.warningLevel)

        assertEquals(SyncWarningLevel.NONE, healthyWhatsApp.warningLevel)
    }

    @Test
    fun `filterContacts matches filter and search query across name and phone`() {
        val summary = WhatsAppDetectionLogic.classifyContacts(
            listOf(
                RawAggregatedContact(1L, "k1", "Alice", listOf("+15550101"), emptyList(), setOf("com.whatsapp"), emptySet(), null),
                RawAggregatedContact(2L, "k2", "Bob", listOf("+15559999"), emptyList(), setOf("com.google"), emptySet(), null),
                RawAggregatedContact(3L, "k3", "Zoe", listOf("+447700900"), emptyList(), setOf("com.google"), emptySet(), null),
            ),
            healthyWhatsApp,
        )

        assertEquals(2, WhatsAppDetectionLogic.filterContacts(summary.contacts, ContactFilter.NOT_ON_WHATSAPP, "").size)
        assertEquals(listOf("Zoe"), WhatsAppDetectionLogic.filterContacts(summary.contacts, ContactFilter.NOT_ON_WHATSAPP, "7700").map { it.displayName })
        assertEquals(listOf("Alice"), WhatsAppDetectionLogic.filterContacts(summary.contacts, ContactFilter.ON_WHATSAPP, "ali").map { it.displayName })
    }
}
