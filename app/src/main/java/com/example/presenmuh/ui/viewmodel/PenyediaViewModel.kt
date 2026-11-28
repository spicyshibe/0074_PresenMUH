package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.presenmuh.PresenMuhApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = presenMuhApp().container
            AuthViewModel(
                authRepository = container.authRepository,
                sessionManager = container.sessionManager
            )
        }
        initializer {
            val container = presenMuhApp().container
            SiswaViewModel(userRepository = container.userRepository)
        }
        initializer {
            val container = presenMuhApp().container
            EnrollmentViewModel(
                enrollmentRepository = container.enrollmentRepository,
                jadwalRepository = container.jadwalRepository,
                userRepository = container.userRepository
            )
        }
        initializer {
            val container = presenMuhApp().container
            JadwalViewModel(
                jadwalRepository = container.jadwalRepository,
                userRepository = container.userRepository
            )
        }
        initializer {
            val container = presenMuhApp().container
            MateriViewModel(materiRepository = container.materiRepository)
        }
        initializer {
            val container = presenMuhApp().container
            PresensiViewModel(presensiRepository = container.presensiRepository)
        }
        initializer {
            val container = presenMuhApp().container
            RekapViewModel(
                rekapRepository = container.rekapRepository,
                fileExportManager = container.fileExportManager
            )
        }
        initializer {
            val container = presenMuhApp().container
            SiswaPortalViewModel(siswaRepository = container.siswaRepository)
        }
    }
}

fun CreationExtras.presenMuhApp(): PresenMuhApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PresenMuhApplication)
