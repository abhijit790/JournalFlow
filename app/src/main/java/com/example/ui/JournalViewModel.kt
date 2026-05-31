package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Customer
import com.example.data.JournalEntry
import com.example.data.JournalRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class JournalViewModel(private val repository: JournalRepository) : ViewModel() {

    // Theme state
    private val _isDarkMode = MutableStateFlow(true) // Default to beautiful dark mode
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Seek/search query for customers
    private val _customerSearchQuery = MutableStateFlow("")
    val customerSearchQuery: StateFlow<String> = _customerSearchQuery.asStateFlow()

    // Live list of customers, filtered dynamically by search query
    val customers: StateFlow<List<Customer>> = _customerSearchQuery
        .debounce(100)
        .flatMapLatest { query ->
            repository.searchCustomers(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active customer selection
    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    // Seek/search query for selected customer's journal entries
    private val _entrySearchQuery = MutableStateFlow("")
    val entrySearchQuery: StateFlow<String> = _entrySearchQuery.asStateFlow()

    // Tag filtering for selected customer's journal entries
    private val _selectedTag = MutableStateFlow<String?>(null)
    val selectedTag: StateFlow<String?> = _selectedTag.asStateFlow()

    // Live selected customer entries, filtered dynamically by search query AND tag filter
    val currentCustomerEntries: StateFlow<List<JournalEntry>> = combine(
        _selectedCustomer,
        _entrySearchQuery.debounce(100),
        _selectedTag
    ) { customer, query, tag ->
        Triple(customer, query, tag)
    }.flatMapLatest { (customer, query, tag) ->
        if (customer == null) {
            flowOf(emptyList())
        } else {
            repository.searchEntriesForCustomer(customer.id, query).map { entries ->
                if (tag == null) {
                    entries
                } else {
                    entries.filter { entry ->
                        val parts = entry.tags.split(",").map { it.trim().lowercase() }
                        parts.contains(tag.lowercase())
                    }
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Dynamically retrieve all tags logged for the current selected customer to show filtering chips
    val currentAvailableTags: StateFlow<List<String>> = currentCustomerEntries.map { entries ->
        entries.flatMap { entry ->
            entry.tags.split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
        }.distinct().sorted()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Real-time Cloud Synchronization status indicators
    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _lastCloudSyncTimestamp = MutableStateFlow<Long?>(System.currentTimeMillis() - 15 * 60 * 1000) // 15 mins ago
    val lastCloudSyncTimestamp: StateFlow<Long?> = _lastCloudSyncTimestamp.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setCustomerSearchQuery(query: String) {
        _customerSearchQuery.value = query
    }

    fun setEntrySearchQuery(query: String) {
        _entrySearchQuery.value = query
    }

    fun selectCustomer(customer: Customer?) {
        _selectedCustomer.value = customer
        _entrySearchQuery.value = ""
        _selectedTag.value = null
    }

    fun toggleTagFilter(tag: String) {
        if (_selectedTag.value?.lowercase() == tag.lowercase()) {
            _selectedTag.value = null
        } else {
            _selectedTag.value = tag
        }
    }

    // --- DB Actions ---
    fun addCustomer(id: String, name: String, phoneNumber: String, email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (id.isBlank() || name.isBlank() || phoneNumber.isBlank()) {
                onError("Please fill out Customer ID, Name, and Phone Number.")
                return@launch
            }
            
            // Check if customer ID already exists
            val existing = repository.getCustomerById(id.trim())
            if (existing != null) {
                onError("Customer ID '$id' is already registered.")
                return@launch
            }

            val newCustomer = Customer(
                id = id.trim(),
                name = name.trim(),
                phoneNumber = phoneNumber.trim(),
                email = email.trim(),
                currency = "INR" // Defaut
            )
            repository.insertCustomer(newCustomer)
            onSuccess()
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            // Unselect customer if selected
            if (_selectedCustomer.value?.id == customer.id) {
                _selectedCustomer.value = null
            }
            repository.deleteCustomer(customer)
            triggerCloudSyncSilent()
        }
    }

    fun addJournalEntry(title: String, content: String, tags: String, amountString: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val customer = _selectedCustomer.value ?: return
        viewModelScope.launch {
            if (title.isBlank() || content.isBlank()) {
                onError("Please provide a Title and Content.")
                return@launch
            }

            val amount = if (amountString.isNotBlank()) {
                amountString.toDoubleOrNull() ?: run {
                    onError("Invalid amount. Please enter a valid number.")
                    return@launch
                }
            } else {
                null
            }

            // Normalise tags: format "tag1, tag2"
            val processedTags = tags.split(",")
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .joinToString(",")

            val entry = JournalEntry(
                customerId = customer.id,
                title = title.trim(),
                content = content.trim(),
                tags = processedTags,
                amount = amount,
                timestamp = System.currentTimeMillis() // Auto set date and time
            )

            repository.insertEntry(entry)
            triggerCloudSyncSilent()
            onSuccess()
        }
    }

    fun deleteJournalEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
            triggerCloudSyncSilent()
        }
    }

    // Cloud Synchronization logic
    fun syncWithCloud() {
        if (_isCloudSyncing.value) return
        viewModelScope.launch {
            _isCloudSyncing.value = true
            // Simulate networking delay
            delay(1500)
            _lastCloudSyncTimestamp.value = System.currentTimeMillis()
            _isCloudSyncing.value = false
        }
    }

    private fun triggerCloudSyncSilent() {
        viewModelScope.launch {
            _isCloudSyncing.value = true
            delay(800)
            _lastCloudSyncTimestamp.value = System.currentTimeMillis()
            _isCloudSyncing.value = false
        }
    }
}

// ViewModel Lifecycle Provider Factory (Standard clean pattern)
@Suppress("UNCHECKED_CAST")
class JournalViewModelFactory(private val repository: JournalRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JournalViewModel::class.java)) {
            return JournalViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class representation")
    }
}
