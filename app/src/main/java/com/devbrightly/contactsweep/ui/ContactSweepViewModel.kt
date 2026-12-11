package com.devbrightly.contactsweep.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devbrightly.contactsweep.data.ContactFilter
import com.devbrightly.contactsweep.data.ContactsRepository
import com.devbrightly.contactsweep.data.DeleteProgress
import com.devbrightly.contactsweep.data.DeleteResult
import com.devbrightly.contactsweep.data.PhoneContact
import com.devbrightly.contactsweep.data.ScanSummary
import com.devbrightly.contactsweep.data.WhatsAppDetectionLogic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactSweepUiState(
    val hasPermissions: Boolean = false,
    val isScanning: Boolean = false,
    val scanSummary: ScanSummary? = null,
    val activeFilter: ContactFilter = ContactFilter.NOT_ON_WHATSAPP,
    val searchQuery: String = "",
    val selectedIds: Set<Long> = emptySet(),
    val isExportingBackup: Boolean = false,
    val hasExportedBackupThisSession: Boolean = false,
    val deleteProgress: DeleteProgress? = null,
    val lastDeleteResult: DeleteResult? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) {
    val visibleContacts: List<PhoneContact>
        get() {
            val summary = scanSummary ?: return emptyList()
            return WhatsAppDetectionLogic.filterContacts(
                contacts = summary.contacts,
                filter = activeFilter,
                query = searchQuery,
            )
        }

    val selectedContacts: List<PhoneContact>
        get() {
            val contacts = scanSummary?.contacts ?: return emptyList()
            return contacts.filter { it.contactId in selectedIds }
        }
}

class ContactSweepViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactsRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(ContactSweepUiState())
    val uiState: StateFlow<ContactSweepUiState> = _uiState.asStateFlow()

    fun onPermissionsUpdated(granted: Boolean) {
        val previouslyGranted = _uiState.value.hasPermissions
        _uiState.update { it.copy(hasPermissions = granted) }
        if (granted && (!previouslyGranted || _uiState.value.scanSummary == null)) {
            refreshScan()
        }
    }

    fun refreshScan() {
        if (!_uiState.value.hasPermissions || _uiState.value.isScanning) return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, errorMessage = null) }
            try {
                val summary = repository.scanContacts()
                val validIds = summary.contacts.map { it.contactId }.toSet()
                _uiState.update { state ->
                    state.copy(
                        isScanning = false,
                        scanSummary = summary,
                        selectedIds = state.selectedIds.intersect(validIds),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        errorMessage = e.localizedMessage ?: "Failed to scan device contacts.",
                    )
                }
            }
        }
    }

    fun setFilter(filter: ContactFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSelection(contactId: Long) {
        _uiState.update { state ->
            val updated = if (contactId in state.selectedIds) {
                state.selectedIds - contactId
            } else {
                state.selectedIds + contactId
            }
            state.copy(selectedIds = updated)
        }
    }

    fun selectAllVisible() {
        val visibleIds = _uiState.value.visibleContacts.map { it.contactId }
        _uiState.update { state ->
            state.copy(selectedIds = state.selectedIds + visibleIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }

    fun exportSelectedBackup(destinationUri: Uri) {
        val toBackup = _uiState.value.selectedContacts
        if (toBackup.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExportingBackup = true, errorMessage = null) }
            try {
                val count = repository.writeBackup(destinationUri, toBackup)
                _uiState.update {
                    it.copy(
                        isExportingBackup = false,
                        hasExportedBackupThisSession = true,
                        statusMessage = "Backed up $count contact(s) to .vcf file.",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isExportingBackup = false,
                        errorMessage = e.localizedMessage ?: "Could not save .vcf backup.",
                    )
                }
            }
        }
    }

    fun deleteSelectedContacts() {
        val toDelete = _uiState.value.selectedContacts
        if (toDelete.isEmpty() || _uiState.value.deleteProgress != null) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    deleteProgress = DeleteProgress(
                        completed = 0,
                        total = toDelete.size,
                        currentContactName = toDelete.first().displayName,
                    ),
                    errorMessage = null,
                )
            }
            try {
                val result = repository.deleteContacts(toDelete) { progress ->
                    _uiState.update { it.copy(deleteProgress = progress) }
                }
                _uiState.update {
                    it.copy(
                        deleteProgress = null,
                        lastDeleteResult = result,
                        selectedIds = emptySet(),
                    )
                }
                refreshScan()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        deleteProgress = null,
                        errorMessage = e.localizedMessage ?: "Failed during bulk deletion.",
                    )
                }
            }
        }
    }

    fun dismissDeleteResult() {
        _uiState.update { it.copy(lastDeleteResult = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun openWhatsAppIntent() = repository.getOpenWhatsAppIntent()
}
