# Contact Sweep

A lightweight, 100% local native Android app (Kotlin + Jetpack Compose + Material 3) to identify and bulk-delete contacts that are not synced on WhatsApp or WhatsApp Business.

## Privacy & Architecture
- **Zero network access:** [AndroidManifest.xml](app/src/main/AndroidManifest.xml) intentionally omits `INTERNET`.
- **Local detection (`data/WhatsAppDetectionLogic.kt` & `data/ContactsRepository.kt`):**
  Queries Android's `ContactsContract.RawContacts` (`com.whatsapp`, `com.whatsapp.w4b`) and `ContactsContract.Data` MIME rows to classify contacts with phone numbers.
- **Safety features:**
  - Checks whether WhatsApp / WhatsApp Business is installed and has synced contacts before you delete anything.
  - Skips email-only contacts automatically.
  - Exports selected contacts as a standard `.vcf` (vCard 3.0) backup (`data/VCardExporter.kt`) via Android's document picker before bulk deletion.
  - Deletes contacts via `ContactsContract.Contacts.getLookupUri` on `Dispatchers.IO`.

## Project Map
- `app/src/main/AndroidManifest.xml` — permissions (`READ_CONTACTS`, `WRITE_CONTACTS`) and `<queries>` for WhatsApp packages.
- `app/src/main/java/com/devbrightly/contactsweep/data/` — models, detection logic, vCard exporter, and `ContactsRepository`.
- `app/src/main/java/com/devbrightly/contactsweep/ui/` — `ContactSweepViewModel`, Material 3 Compose screens, theme, and glass UI components.
- `app/src/test/java/com/devbrightly/contactsweep/data/` — JVM unit tests (`WhatsAppDetectionLogicTest`, `VCardExporterTest`).

## Contributing & License
- See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).
- Licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).
