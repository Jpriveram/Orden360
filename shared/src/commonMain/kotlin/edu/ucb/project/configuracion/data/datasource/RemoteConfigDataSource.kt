package edu.ucb.project.configuracion.data.datasource

interface RemoteConfigDataSource {
    suspend fun fetchAndActivate(): Boolean
    fun getString(key: String): String
}
