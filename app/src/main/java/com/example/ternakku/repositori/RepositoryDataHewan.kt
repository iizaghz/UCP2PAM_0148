package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest

interface RepositoryDataHewan {

    suspend fun getDataHewan(
        search: String? = null
    ): List<DataHewan>

    suspend fun getSatuHewan(
        id: Int
    ): DataHewan

    suspend fun postDataHewan(
        dataHewan: HewanRequest
    ): DataHewan

    suspend fun editSatuHewan(
        id: Int,
        dataHewan: HewanRequest
    ): DataHewan

    suspend fun hapusSatuHewan(
        id: Int
    )
}

class JaringanRepositoryDataHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryDataHewan {

    override suspend fun getDataHewan(
        search: String?
    ): List<DataHewan> =
        serviceApiTernak.getHewan(search).data

    override suspend fun getSatuHewan(
        id: Int
    ): DataHewan =
        serviceApiTernak.getSatuHewan(id).data

    override suspend fun postDataHewan(
        dataHewan: HewanRequest
    ): DataHewan =
        serviceApiTernak.postHewan(dataHewan).data

    override suspend fun editSatuHewan(
        id: Int,
        dataHewan: HewanRequest
    ): DataHewan =
        serviceApiTernak.editSatuHewan(
            id,
            dataHewan
        ).data

    override suspend fun hapusSatuHewan(
        id: Int
    ) {
        serviceApiTernak.hapusSatuHewan(id)
    }
}