package com.northfield.fxpouch.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FxDao {
    @Query("SELECT * FROM trips ORDER BY createdAtEpochMs DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips ORDER BY createdAtEpochMs DESC")
    suspend fun getAllTripsOnce(): List<TripEntity>

    @Query("SELECT * FROM currency_envelopes WHERE tripId = :tripId ORDER BY updatedAtEpochMs DESC")
    fun observeEnvelopesForTrip(tripId: String): Flow<List<CurrencyEnvelopeEntity>>

    @Query("SELECT * FROM currency_envelopes ORDER BY updatedAtEpochMs DESC")
    fun observeAllEnvelopes(): Flow<List<CurrencyEnvelopeEntity>>

    @Query("SELECT * FROM currency_envelopes ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllEnvelopesOnce(): List<CurrencyEnvelopeEntity>

    @Query("SELECT * FROM currency_envelopes WHERE id = :id LIMIT 1")
    suspend fun getEnvelopeById(id: String): CurrencyEnvelopeEntity?

    @Query("SELECT * FROM trip_expenses WHERE tripId = :tripId ORDER BY timestampEpochMs DESC")
    fun observeExpensesForTrip(tripId: String): Flow<List<FxExpenseEntity>>

    @Query("SELECT * FROM trip_expenses ORDER BY timestampEpochMs DESC")
    fun observeAllExpenses(): Flow<List<FxExpenseEntity>>

    @Query("SELECT * FROM trip_expenses ORDER BY timestampEpochMs DESC")
    suspend fun getAllExpensesOnce(): List<FxExpenseEntity>

    @Query("SELECT * FROM atm_exchange_events WHERE tripId = :tripId ORDER BY timestampEpochMs DESC")
    fun observeAtmEventsForTrip(tripId: String): Flow<List<AtmExchangeEntity>>

    @Upsert
    suspend fun upsertTrip(trip: TripEntity)

    @Upsert
    suspend fun upsertTrips(trips: List<TripEntity>)

    @Upsert
    suspend fun upsertEnvelope(envelope: CurrencyEnvelopeEntity)

    @Upsert
    suspend fun upsertEnvelopes(envelopes: List<CurrencyEnvelopeEntity>)

    @Upsert
    suspend fun upsertExpense(expense: FxExpenseEntity)

    @Upsert
    suspend fun upsertExpenses(expenses: List<FxExpenseEntity>)

    @Upsert
    suspend fun upsertAtmEvent(event: AtmExchangeEntity)

    @Query("DELETE FROM trips WHERE id = :tripId")
    suspend fun deleteTrip(tripId: String)

    @Query("DELETE FROM currency_envelopes WHERE id = :envelopeId")
    suspend fun deleteEnvelope(envelopeId: String)

    @Query("DELETE FROM trip_expenses WHERE id = :expenseId")
    suspend fun deleteExpense(expenseId: String)
}
