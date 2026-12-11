package com.devbrightly.contactsweep

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.devbrightly.contactsweep.data.VCardExporter
import com.devbrightly.contactsweep.ui.ContactSweepScreen
import com.devbrightly.contactsweep.ui.ContactSweepViewModel
import com.devbrightly.contactsweep.ui.theme.ContactSweepTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ContactSweepViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var glassEnabled by rememberSaveable { mutableStateOf(true) }

            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            ContactSweepTheme(
                darkTheme = darkTheme,
                glassEnabled = glassEnabled,
            ) {
                val state by viewModel.uiState.collectAsState()
                val lifecycleOwner = LocalLifecycleOwner.current

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                ) { results ->
                    val granted = results[Manifest.permission.READ_CONTACTS] == true &&
                        results[Manifest.permission.WRITE_CONTACTS] == true
                    viewModel.onPermissionsUpdated(granted)
                }

                val backupDocumentLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/vcard"),
                ) { uri ->
                    if (uri != null) {
                        viewModel.exportSelectedBackup(uri)
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.onPermissionsUpdated(hasContactsPermissions())
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.onPermissionsUpdated(hasContactsPermissions())
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val whatsAppIntent = viewModel.openWhatsAppIntent()

                ContactSweepScreen(
                    state = state,
                    onToggleTheme = { darkTheme = !darkTheme },
                    onToggleGlass = { glassEnabled = !glassEnabled },
                    onRequestPermissions = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.READ_CONTACTS,
                                Manifest.permission.WRITE_CONTACTS,
                            )
                        )
                    },
                    onOpenAppSettings = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", packageName, null),
                        )
                        startActivity(intent)
                    },
                    onRefreshScan = viewModel::refreshScan,
                    onOpenWhatsApp = {
                        if (whatsAppIntent != null) {
                            startActivity(whatsAppIntent)
                        }
                    },
                    hasWhatsAppApp = whatsAppIntent != null,
                    onFilterSelected = viewModel::setFilter,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onToggleContact = viewModel::toggleSelection,
                    onSelectAllVisible = viewModel::selectAllVisible,
                    onClearSelection = viewModel::clearSelection,
                    onExportBackup = {
                        backupDocumentLauncher.launch(VCardExporter.suggestedBackupFileName())
                    },
                    onConfirmDelete = viewModel::deleteSelectedContacts,
                    onDismissDeleteResult = viewModel::dismissDeleteResult,
                    onClearMessages = viewModel::clearMessages,
                )
            }
        }
    }

    private fun hasContactsPermissions(): Boolean {
        val readGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
        val writeGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.WRITE_CONTACTS,
        ) == PackageManager.PERMISSION_GRANTED
        return readGranted && writeGranted
    }
}
