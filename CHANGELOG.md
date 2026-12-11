# Changelog

All notable changes to **Contact Sweep** will be documented in this file.

## [1.0.0] - 2026-12-11
### Added
- Local-only Android Contacts scanning for WhatsApp (`com.whatsapp`) and WhatsApp Business (`com.whatsapp.w4b`) sync links with zero `INTERNET` permission.
- Sync-health warning banner with one-tap shortcut to refresh WhatsApp contacts.
- Search, filter chips (`Not on WA`, `On WA`, `All`), multi-select, and `.vcf` (vCard 3.0) backup export.
- Bulk deletion via `ContactsContract.Contacts.getLookupUri` with live progress and result summary.
- Glass-themed dark/light Material 3 Compose UI and JVM unit tests.
