package com.example.data

import kotlinx.coroutines.flow.Flow

class JournalRepository(private val journalDao: JournalDao) {

    // --- Customers ---
    val allCustomers: Flow<List<Customer>> = journalDao.getAllCustomers()

    fun searchCustomers(query: String): Flow<List<Customer>> {
        return if (query.isBlank()) {
            allCustomers
        } else {
            journalDao.searchCustomers(query)
        }
    }

    suspend fun getCustomerById(customerId: String): Customer? {
        return journalDao.getCustomerById(customerId)
    }

    suspend fun insertCustomer(customer: Customer) {
        journalDao.insertCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        // Cascade delete entries manually to avoid foreign key overhead
        journalDao.deleteEntriesForCustomer(customer.id)
        journalDao.deleteCustomer(customer)
    }

    // --- Journal Entries ---
    fun getEntriesForCustomer(customerId: String): Flow<List<JournalEntry>> {
        return journalDao.getEntriesForCustomer(customerId)
    }

    fun searchEntriesForCustomer(customerId: String, query: String): Flow<List<JournalEntry>> {
        return if (query.isBlank()) {
            journalDao.getEntriesForCustomer(customerId)
        } else {
            journalDao.searchEntriesForCustomer(customerId, query)
        }
    }

    suspend fun insertEntry(entry: JournalEntry) {
        journalDao.insertEntry(entry)
    }

    suspend fun deleteEntry(entry: JournalEntry) {
        journalDao.deleteEntry(entry)
    }

    suspend fun deleteEntryById(entryId: Int) {
        journalDao.deleteEntryById(entryId)
    }
}
