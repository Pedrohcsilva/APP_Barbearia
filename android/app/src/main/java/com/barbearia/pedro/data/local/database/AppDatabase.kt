package com.barbearia.pedro.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.barbearia.pedro.data.local.dao.AppointmentDao
import com.barbearia.pedro.data.local.dao.ClientDao
import com.barbearia.pedro.data.local.dao.ServiceDao
import com.barbearia.pedro.data.local.dao.UserDao
import com.barbearia.pedro.data.local.entity.AppointmentEntity
import com.barbearia.pedro.data.local.entity.ClientEntity
import com.barbearia.pedro.data.local.entity.ServiceEntity
import com.barbearia.pedro.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ServiceEntity::class,
        ClientEntity::class,
        AppointmentEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun clientDao(): ClientDao
    abstract fun appointmentDao(): AppointmentDao
}
