package com.example.alertatemprana.data.repository

import com.example.alertatemprana.data.local.GalponDao
import com.example.alertatemprana.data.local.MedicionEntity
import com.example.alertatemprana.network.BackendClient
import com.example.alertatemprana.network.MedicionDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GalponRepository(private val galponDao: GalponDao) {

    val todasLasMediciones: Flow<List<MedicionEntity>> = galponDao.getAllMediciones()

    suspend fun insertarMedicion(medicion: MedicionEntity): Long {
        return withContext(Dispatchers.IO) {
            galponDao.insertMedicion(medicion)
        }
    }

    suspend fun eliminarMedicion(medicion: MedicionEntity) {
        withContext(Dispatchers.IO) {
            galponDao.eliminarMedicion(medicion)
        }
    }

    // --- Endpoints Microservicio Spring Boot (puerto 8081) ---
    suspend fun obtenerMedicionesRemotas(): List<MedicionDto> {
        return withContext(Dispatchers.IO) {
            BackendClient.api.obtenerMediciones()
        }
    }

    suspend fun crearMedicionRemota(medicion: MedicionDto): MedicionDto {
        return withContext(Dispatchers.IO) {
            BackendClient.api.crearMedicion(medicion)
        }
    }

    suspend fun actualizarMedicionRemota(id: Long, medicion: MedicionDto): MedicionDto {
        return withContext(Dispatchers.IO) {
            BackendClient.api.actualizarMedicion(id, medicion)
        }
    }

    suspend fun eliminarMedicionRemota(id: Long) {
        withContext(Dispatchers.IO) {
            BackendClient.api.eliminarMedicion(id)
        }
    }
}