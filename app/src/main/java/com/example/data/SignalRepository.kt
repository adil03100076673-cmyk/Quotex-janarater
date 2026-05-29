package com.example.data

import kotlinx.coroutines.flow.Flow

class SignalRepository(private val signalDao: SignalDao) {
    val allSignals: Flow<List<SignalHistory>> = signalDao.getAllSignals()

    suspend fun insertSignal(signal: SignalHistory): Long {
        return signalDao.insertSignal(signal)
    }

    suspend fun updateSignal(signal: SignalHistory) {
        signalDao.updateSignal(signal)
    }

    suspend fun deleteSignal(signal: SignalHistory) {
        signalDao.deleteSignal(signal)
    }

    suspend fun clearAll() {
        signalDao.deleteAll()
    }
}
