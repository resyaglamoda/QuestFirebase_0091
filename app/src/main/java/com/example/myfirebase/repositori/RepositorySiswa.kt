package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {

    suspend fun getDataSiswa(): List<Siswa>

    suspend fun getSatuSiswa(id: String): Siswa

    suspend fun postDataSiswa(siswa: Siswa)

    suspend fun editDataSiswa(id: String, siswa: Siswa)

    suspend fun deleteDataSiswa(id: String)
}

class FirebaseRepositorySiswa : RepositorySiswa {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> {
        return collection.get().await().documents.map { doc ->
            Siswa(
                id = doc.id,
                nama = doc.getString("nama") ?: "",
                alamat = doc.getString("alamat") ?: "",
                telpon = doc.getString("telpon") ?: ""
            )
        }
    }

    override suspend fun getSatuSiswa(id: String): Siswa {
        val doc = collection.document(id).get().await()

        if (!doc.exists()) {
            throw IllegalStateException("Data siswa tidak ditemukan")
        }

        return Siswa(
            id = doc.id,
            nama = doc.getString("nama") ?: "",
            alamat = doc.getString("alamat") ?: "",
            telpon = doc.getString("telpon") ?: ""
        )
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val docRef = collection.document()

        val data = hashMapOf(
            "id" to docRef.id,
            "nama" to siswa.nama.trim(),
            "alamat" to siswa.alamat.trim(),
            "telpon" to siswa.telpon.trim()
        )

        docRef.set(data).await()
    }

    override suspend fun editDataSiswa(
        id: String,
        siswa: Siswa
    ) {
        val data = mapOf(
            "nama" to siswa.nama.trim(),
            "alamat" to siswa.alamat.trim(),
            "telpon" to siswa.telpon.trim()
        )

        collection.document(id).update(data).await()
    }

    override suspend fun deleteDataSiswa(id: String) {
        collection.document(id).delete().await()
    }
}