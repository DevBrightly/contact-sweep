package com.devbrightly.contactsweep.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devbrightly.contactsweep.data.ContactFilter
import com.devbrightly.contactsweep.data.DeleteProgress
import com.devbrightly.contactsweep.data.DeleteResult
import com.devbrightly.contactsweep.data.PhoneContact
import com.devbrightly.contactsweep.data.ScanSummary
import com.devbrightly.contactsweep.data.SyncWarningLevel
import com.devbrightly.contactsweep.data.WhatsAppHealth
import com.devbrightly.contactsweep.ui.components.FlatPillChip
import com.devbrightly.contactsweep.ui.components.GlassBackdrop
import com.devbrightly.contactsweep.ui.components.GlassCard
import com.devbrightly.contactsweep.ui.components.HeaderActionsPill
import com.devbrightly.contactsweep.ui.components.PillSearchField
import com.devbrightly.contactsweep.ui.components.pressScale
import com.devbrightly.contactsweep.ui.theme.LocalDarkTheme
import com.devbrightly.contactsweep.ui.theme.LocalGlassEnabled

@Composable
fun ContactSweepScreen(
    state: ContactSweepUiState,
    onToggleTheme: () -> Unit,
    onToggleGlass: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRefreshScan: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    hasWhatsAppApp: Boolean,
    onFilterSelected: (ContactFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleContact: (Long) -> Unit,
    onSelectAllVisible: () -> Unit,
    onClearSelection: () -> Unit,
    onExportBackup: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDeleteResult: () -> Unit,
    onClearMessages: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage, state.errorMessage) {
        val message = state.errorMessage ?: state.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onClearMessages()
        }
    }

    GlassBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding(),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SweepHeaderBar(
                        hasPermissions = state.hasPermissions,
                        isRefreshing = state.isScanning || state.deleteProgress != null,
                        onToggleTheme = onToggleTheme,
                        onToggleGlass = onToggleGlass,
                        onRefreshScan = onRefreshScan,
                    )

                    if (!state.hasPermissions) {
                        PermissionOnboarding(
                            onRequestPermissions = onRequestPermissions,
                            onOpenAppSettings = onOpenAppSettings,
                        )
                    } else if (state.isScanning && state.scanSummary == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = "Scanning device contacts...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        val summary = state.scanSummary
                        if (summary != null) {
                            ContactDashboard(
                                summary = summary,
                                visibleContacts = state.visibleContacts,
                                activeFilter = state.activeFilter,
                                searchQuery = state.searchQuery,
                                selectedIds = state.selectedIds,
                                isScanning = state.isScanning,
                                hasWhatsAppApp = hasWhatsAppApp,
                                onOpenWhatsApp = onOpenWhatsApp,
                                onFilterSelected = onFilterSelected,
                                onSearchQueryChange = onSearchQueryChange,
                                onToggleContact = onToggleContact,
                                onSelectAllVisible = onSelectAllVisible,
                                onClearSelection = onClearSelection,
                            )
                        }
                    }
                }

                // Floating glass action dock (Hazel bottom bar style)
                AnimatedVisibility(
                    visible = state.hasPermissions && state.selectedIds.isNotEmpty(),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    FloatingSelectionDock(
                        selectedCount = state.selectedIds.size,
                        isExporting = state.isExportingBackup,
                        onExportBackup = onExportBackup,
                        onDeleteClick = { showDeleteConfirmDialog = true },
                    )
                }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        DeleteConfirmationDialog(
            selectedCount = state.selectedIds.size,
            hasSyncWarning = state.scanSummary?.health?.warningLevel != SyncWarningLevel.NONE,
            hasBackedUp = state.hasExportedBackupThisSession,
            onExportBackupFirst = {
                showDeleteConfirmDialog = false
                onExportBackup()
            },
            onConfirmDelete = {
                showDeleteConfirmDialog = false
                onConfirmDelete()
            },
            onDismiss = { showDeleteConfirmDialog = false },
        )
    }

    state.deleteProgress?.let { progress ->
        DeleteProgressDialog(progress = progress)
    }

    state.lastDeleteResult?.let { result ->
        DeleteResultDialog(
            result = result,
            onDismiss = onDismissDeleteResult,
        )
    }
}

@Composable
private fun SweepHeaderBar(
    hasPermissions: Boolean,
    isRefreshing: Boolean,
    onToggleTheme: () -> Unit,
    onToggleGlass: () -> Unit,
    onRefreshScan: () -> Unit,
) {
    val isDark = LocalDarkTheme.current
    val glassEnabled = LocalGlassEnabled.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Contact Sweep",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Local-only • Zero network access",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        HeaderActionsPill {
            IconButton(
                onClick = onToggleGlass,
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Toggle glass backdrop",
                    tint = if (glassEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle light or dark theme",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                )
            }
            if (hasPermissions) {
                IconButton(
                    onClick = onRefreshScan,
                    enabled = !isRefreshing,
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Rescan contacts",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionOnboarding(
    onRequestPermissions: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassCard(
            shape = CircleShape,
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Contacts,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Clean contacts not on WhatsApp",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Contact Sweep inspects your local Android Contacts provider for WhatsApp sync entries so you can review, export a .vcf backup, and bulk-delete stale numbers.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        GlassCard(
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Offline by architecture: this app has no INTERNET permission. Your address book never leaves your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRequestPermissions,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text("Grant Contacts Access", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onOpenAppSettings) {
            Text("Open App Settings")
        }
    }
}

@Composable
private fun ContactDashboard(
    summary: ScanSummary,
    visibleContacts: List<PhoneContact>,
    activeFilter: ContactFilter,
    searchQuery: String,
    selectedIds: Set<Long>,
    isScanning: Boolean,
    hasWhatsAppApp: Boolean,
    onOpenWhatsApp: () -> Unit,
    onFilterSelected: (ContactFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleContact: (Long) -> Unit,
    onSelectAllVisible: () -> Unit,
    onClearSelection: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isScanning) {
            item {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape),
                )
            }
        }

        item {
            SummaryStatsRow(summary = summary)
        }

        if (summary.health.warningLevel != SyncWarningLevel.NONE) {
            item {
                WhatsAppHealthBanner(
                    health = summary.health,
                    hasWhatsAppApp = hasWhatsAppApp,
                    onOpenWhatsApp = onOpenWhatsApp,
                )
            }
        }

        item {
            PillSearchField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search name or phone number",
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlatPillChip(
                    label = "Not on WA (${summary.notOnWhatsAppCount})",
                    selected = activeFilter == ContactFilter.NOT_ON_WHATSAPP,
                    onClick = { onFilterSelected(ContactFilter.NOT_ON_WHATSAPP) },
                )
                FlatPillChip(
                    label = "On WA (${summary.onWhatsAppCount})",
                    selected = activeFilter == ContactFilter.ON_WHATSAPP,
                    onClick = { onFilterSelected(ContactFilter.ON_WHATSAPP) },
                )
                FlatPillChip(
                    label = "All (${summary.totalContactsWithPhones})",
                    selected = activeFilter == ContactFilter.ALL,
                    onClick = { onFilterSelected(ContactFilter.ALL) },
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${visibleContacts.size} contacts" +
                        if (summary.skippedNoPhoneCount > 0) " • ${summary.skippedNoPhoneCount} email-only skipped" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (selectedIds.isNotEmpty()) {
                        TextButton(onClick = onClearSelection) {
                            Text("Clear (${selectedIds.size})")
                        }
                    }
                    if (visibleContacts.isNotEmpty()) {
                        TextButton(onClick = onSelectAllVisible) {
                            Text("Select All")
                        }
                    }
                }
            }
        }

        if (visibleContacts.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val isEmptyDevice = summary.totalContactsWithPhones == 0
                        Icon(
                            imageVector = if (isEmptyDevice) {
                                Icons.Default.Contacts
                            } else {
                                Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "No contacts match \"$searchQuery\""
                                isEmptyDevice -> "No contacts with phone numbers found"
                                activeFilter == ContactFilter.NOT_ON_WHATSAPP ->
                                    "Every phone contact is synced on WhatsApp"
                                else -> "No contacts in this filter"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        } else {
            items(visibleContacts, key = { it.contactId }) { contact ->
                ContactRowCard(
                    contact = contact,
                    isSelected = contact.contactId in selectedIds,
                    onToggle = { onToggleContact(contact.contactId) },
                )
            }
        }
    }
}

@Composable
private fun SummaryStatsRow(summary: ScanSummary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCard(
            title = "Not on WA",
            value = summary.notOnWhatsAppCount.toString(),
            accentColor = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            title = "On WA",
            value = summary.onWhatsAppCount.toString(),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            title = "With Phone",
            value = summary.totalContactsWithPhones.toString(),
            accentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WhatsAppHealthBanner(
    health: WhatsAppHealth,
    hasWhatsAppApp: Boolean,
    onOpenWhatsApp: () -> Unit,
) {
    val (title, body) = when (health.warningLevel) {
        SyncWarningLevel.WHATSAPP_NOT_INSTALLED -> {
            "WhatsApp not detected" to
                "Neither WhatsApp nor WhatsApp Business was found on this device. Contacts cannot be verified locally without WhatsApp installed and synced."
        }
        SyncWarningLevel.NO_WHATSAPP_SYNC_DATA -> {
            "No WhatsApp sync entries yet" to
                "WhatsApp is installed, but 0 contacts have synced WhatsApp links. Open WhatsApp → New Chat → Refresh (and confirm Contacts permission), then tap Rescan."
        }
        SyncWarningLevel.NONE -> return
    }

    GlassCard(
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            if (hasWhatsAppApp) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenWhatsApp,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "Open WhatsApp to Refresh",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactRowCard(
    contact: PhoneContact,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onToggle,
            ),
        shape = RoundedCornerShape(18.dp),
        containerColor = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            null
        },
        borderColor = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Custom expressive selection circle + avatar
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = contact.initials,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = contact.phoneNumbers.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))
            StatusBadge(contact = contact)
        }
    }
}

@Composable
private fun StatusBadge(contact: PhoneContact) {
    val (label, bg, fg) = when {
        contact.isOnWhatsApp && contact.isOnWhatsAppBusiness -> Triple(
            "WA + Biz",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        contact.isOnWhatsApp -> Triple(
            "WhatsApp",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        contact.isOnWhatsAppBusiness -> Triple(
            "WA Biz",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        else -> Triple(
            "No WA",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
    }

    Surface(
        color = bg,
        shape = CircleShape,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun FloatingSelectionDock(
    selectedCount: Int,
    isExporting: Boolean,
    onExportBackup: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    GlassCard(
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onExportBackup,
                enabled = !isExporting,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isExporting) "Saving..." else "Backup .vcf")
            }
            Button(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete ($selectedCount)", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    selectedCount: Int,
    hasSyncWarning: Boolean,
    hasBackedUp: Boolean,
    onExportBackupFirst: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete $selectedCount contact(s)?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "This removes the selected contacts from your Android address book (and synced accounts like Google Contacts, usually moving them to Trash for 30 days)."
                )
                if (hasSyncWarning) {
                    Text(
                        text = "Warning: WhatsApp sync data looks incomplete or missing. Double-check before deleting!",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (!hasBackedUp) {
                    Text(
                        text = "Tip: You haven't saved a .vcf backup this session yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text("Delete $selectedCount")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!hasBackedUp) {
                    TextButton(onClick = onExportBackupFirst) {
                        Text("Backup .vcf")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
    )
}

@Composable
private fun DeleteProgressDialog(progress: DeleteProgress) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Deleting contacts...") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val fraction = if (progress.total > 0) {
                    progress.completed.toFloat() / progress.total.toFloat()
                } else {
                    0f
                }
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape),
                )
                Text("${progress.completed} / ${progress.total}")
                if (progress.currentContactName.isNotBlank()) {
                    Text(
                        text = progress.currentContactName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun DeleteResultDialog(
    result: DeleteResult,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sweep complete") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Deleted: ${result.deletedCount} contact(s).")
                if (result.failedCount > 0) {
                    Text(
                        text = "Could not delete ${result.failedCount} (read-only or already removed): ${result.failedNames.take(5).joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}
