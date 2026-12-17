package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUiSiswa {

    data class Success(
        val siswa: List<Siswa> = emptyList()
    ) : StatusUiSiswa

    data object Error : StatusUiSiswa

    data object Loading : StatusUiSiswa
}

class HomeViewModel(
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    var statusUiSiswa: StatusUiSiswa by
    mutableStateOf(StatusUiSiswa.Loading)
        private set

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        viewModelScope.launch {
            statusUiSiswa = StatusUiSiswa.Loading

            statusUiSiswa = try {
                StatusUiSiswa.Success(
                    repositorySiswa.getDataSiswa()
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiSiswa.Error
            }
        }
    }
}