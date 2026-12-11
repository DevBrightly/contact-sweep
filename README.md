<div align="center">

# Contact Sweep

**A lightweight, 100% offline Android app to identify and bulk-delete contacts not synced on WhatsApp.**

[![Android CI](https://github.com/DevBrightly/contact-sweep/actions/workflows/android.yml/badge.svg)](https://github.com/DevBrightly/contact-sweep/actions/workflows/android.yml)
[![Latest Release](https://img.shields.io/github/v/release/DevBrightly/contact-sweep?style=flat-square&color=10B981&label=release)](https://github.com/DevBrightly/contact-sweep/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/DevBrightly/contact-sweep/total?style=flat-square&color=06B6D4)](https://github.com/DevBrightly/contact-sweep/releases)
![API](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=flat-square)](LICENSE)

</div>

---

## Download

<div align="center">
<table>
  <tr>
    <td align="center">
      <a href="https://github.com/DevBrightly/contact-sweep/releases/latest">
        <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="68">
      </a>
    </td>
    <td align="center">
      <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/DevBrightly/contact-sweep">
        <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="68">
      </a>
    </td>
  </tr>
</table>
</div>

1. Go to [**Releases**](https://github.com/DevBrightly/contact-sweep/releases/latest) and download **`ContactSweep-vX.Y.Z-universal.apk`** *(or add the repo in **Obtainium** for automatic updates)*.
2. Tap the downloaded `.apk` on your Android phone (Android 8.0+) and allow installing from your browser or Files app if prompted.
3. *(Optional)* Verify integrity against `SHA256SUMS.txt` attached to the release.

---

## Privacy & Safety by Design

- **Zero network access:** [AndroidManifest.xml](app/src/main/AndroidManifest.xml) intentionally omits `android.permission.INTERNET`—contacts can never leave your device.
- **Permissions used:** Only `READ_CONTACTS` and `WRITE_CONTACTS`, plus `<queries>` for `com.whatsapp` and `com.whatsapp.w4b`.
- **Sync-health guardrails:** Warns you if WhatsApp / WhatsApp Business is missing or has `0` synced contacts so you don't accidentally sweep un-synced contacts.
- **Email-only contacts skipped:** Contacts without phone numbers are never flagged as "Not on WhatsApp".
- **One-tap `.vcf` backup:** Export selected contacts to a standard vCard 3.0 `.vcf` file before bulk deletion.

---

## How Local Detection Works

Contact Sweep queries Android's `ContactsContract.RawContacts` and `ContactsContract.Data` locally on `Dispatchers.IO` to detect WhatsApp (`com.whatsapp`) and WhatsApp Business (`com.whatsapp.w4b`) sync links.

> **Tip:** Before sweeping, open **WhatsApp → New Chat → ⋮ → Refresh** so Android's local Contacts database reflects the latest WhatsApp accounts.

---

## Build from Source

```bash
git clone https://github.com/DevBrightly/contact-sweep.git
cd contact-sweep
./gradlew testDebugUnitTest assembleDebug
```

## Project Map

- `app/src/main/AndroidManifest.xml` — contacts permissions & WhatsApp `<queries>` (no `INTERNET` permission).
- `app/src/main/java/com/devbrightly/contactsweep/data/` — contact models, detection logic, vCard 3.0 exporter, and `ContactsRepository`.
- `app/src/main/java/com/devbrightly/contactsweep/ui/` — `ContactSweepViewModel`, Material 3 Compose screens, theme, and glass components.
- `app/src/test/java/com/devbrightly/contactsweep/data/` — JVM unit tests (`WhatsAppDetectionLogicTest`, `VCardExporterTest`).

## Contributing & License

See [CONTRIBUTING.md](CONTRIBUTING.md), [SECURITY.md](SECURITY.md), and [CHANGELOG.md](CHANGELOG.md).  
Licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).
