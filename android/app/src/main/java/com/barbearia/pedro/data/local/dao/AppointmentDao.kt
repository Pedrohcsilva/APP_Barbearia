package com.barbearia.pedro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.barbearia.pedro.data.local.entity.AppointmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY startTime ASC")
    fun getAppointmentsFlow(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE startTime LIKE :datePrefix || '%' ORDER BY startTime ASC")
    fun getAppointmentsForDateFlow(datePrefix: String): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<AppointmentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Query("DELETE FROM appointments")
    suspend fun clearAppointments()
}
