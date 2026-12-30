package com.example.pocketpal.repositori

import com.example.pocketpal.apiservice.ServiceApiPocketPal
import com.example.pocketpal.modeldata.*

private fun <T> ApiResponse<T>.wajib(): T = data ?: error("Respons server kosong")

interface RepositoryHewan {
    suspend fun daftarSpesies(kueri: String?): Result<List<DataSpecies>>
    suspend fun daftarHewan(kueri: String?, urutan: PetSort): Result<List<DataPet>>
    suspend fun detail(id: Int): Result<DataPet>
    suspend fun adopsi(nama: String, speciesId: Int): Result<DataPet>
    suspend fun ubahNama(id: Int, nama: String): Result<DataPet>
    suspend fun lepas(id: Int): Result<Unit>
    suspend fun lakukanAktivitas(id: Int, permintaan: RequestActivity): Result<DataActivityResult>
}

class JaringanRepositoryHewan(
    private val service: ServiceApiPocketPal,
    private val pemetaError: PemetaError
) : RepositoryHewan {

    override suspend fun daftarSpesies(kueri: String?): Result<List<DataSpecies>> =
        pemetaError.aman { service.daftarSpesies(kueri).data.orEmpty() }

    override suspend fun daftarHewan(kueri: String?, urutan: PetSort): Result<List<DataPet>> =
        pemetaError.aman { service.daftarHewan(kueri, urutan.sort).data.orEmpty() }

    override suspend fun detail(id: Int): Result<DataPet> =
        pemetaError.aman { service.detailHewan(id).wajib() }

    override suspend fun adopsi(nama: String, speciesId: Int): Result<DataPet> =
        pemetaError.aman { service.adopsiHewan(RequestAdopt(nama, speciesId)).wajib() }

    override suspend fun ubahNama(id: Int, nama: String): Result<DataPet> =
        pemetaError.aman { service.ubahHewan(id, RequestUpdatePet(nama)).wajib() }

    override suspend fun lepas(id: Int): Result<Unit> =
        pemetaError.aman { service.lepasHewan(id); Unit }

    override suspend fun lakukanAktivitas(id: Int, permintaan: RequestActivity): Result<DataActivityResult> =
        pemetaError.aman { service.lakukanAktivitas(id, permintaan).wajib() }
}