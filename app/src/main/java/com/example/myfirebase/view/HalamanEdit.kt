@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.myfirebase.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirebase.view.route.DestinasiEdit
import com.example.myfirebase.viewmodel.EditViewModel
import com.example.myfirebase.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@Composable
fun EditSiswaScreen(
    navigateBack: () -> Unit,
    navigateAfterSave: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                viewModel.isLoading -> {
                    LoadingScreen()
                }

                !viewModel.isDataLoaded -> {
                    ErrorScreen(
                        retryAction = viewModel::loadSiswa,
                        message = viewModel.errorMessage
                            ?: "Gagal mengambil data siswa"
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {
                        FormTambahSiswa(
                            detailSiswa =
                                viewModel.uiStateSiswa.detailSiswa,
                            onValueChange =
                                viewModel::updateUiState,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !viewModel.isSaving
                        )

                        if (viewModel.errorMessage != null) {
                            Text(
                                text =
                                    viewModel.errorMessage.orEmpty(),
                                color =
                                    MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    if (viewModel.updateSiswa()) {
                                        navigateAfterSave()
                                    }
                                }
                            },
                            enabled =
                                viewModel.uiStateSiswa.isEntryValid &&
                                        !viewModel.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (viewModel.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text("Menyimpan...")
                            } else {
                                Text("Simpan Perubahan")
                            }
                        }

                        OutlinedButton(
                            onClick = navigateBack,
                            enabled = !viewModel.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Batal")
                        }
                    }
                }
            }
        }
    }
}