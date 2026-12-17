@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.myfirebase.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirebase.R
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.view.route.DestinasiDetail
import com.example.myfirebase.viewmodel.DetailViewModel
import com.example.myfirebase.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@Composable
fun DetailSiswaScreen(
    navigateBack: () -> Unit,
    navigateToEdit: (String) -> Unit,
    navigateAfterDelete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {
    val coroutineScope = rememberCoroutineScope()

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            SiswaTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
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
            val siswa = viewModel.siswa

            when {
                viewModel.isLoading -> {
                    LoadingScreen()
                }

                siswa != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {
                        DetailSiswaBody(siswa = siswa)

                        if (viewModel.errorMessage != null) {
                            Text(
                                text =
                                    viewModel.errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                navigateToEdit(siswa.id)
                            },
                            enabled = !viewModel.isDeleting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(stringResource(R.string.edit_siswa))
                        }

                        OutlinedButton(
                            onClick = {
                                showDeleteDialog = true
                            },
                            enabled = !viewModel.isDeleting,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor =
                                    MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                if (viewModel.isDeleting)
                                    "Menghapus..."
                                else
                                    stringResource(R.string.delete_siswa)
                            )
                        }
                    }
                }

                else -> {
                    ErrorScreen(
                        retryAction = viewModel::loadDetail,
                        message = viewModel.errorMessage
                            ?: "Data tidak ditemukan"
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Hapus Data Siswa")
            },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus data siswa ini?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false

                        coroutineScope.launch {
                            if (viewModel.deleteSiswa()) {
                                navigateAfterDelete()
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun DetailSiswaBody(
    siswa: Siswa,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.CenterHorizontally),
                tint = MaterialTheme.colorScheme.primary
            )

            DetailBaris(
                label = "Nama",
                value = siswa.nama
            )

            HorizontalDivider()

            DetailBaris(
                label = "Alamat",
                value = siswa.alamat
            )

            HorizontalDivider()

            DetailBaris(
                label = "Nomor Telepon",
                value = siswa.telpon
            )
        }
    }
}

@Composable
fun DetailBaris(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium
        )
    }
}