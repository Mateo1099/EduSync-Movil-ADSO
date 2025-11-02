package com.sena.adso.edusync

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Clase principal de la aplicación.
// @HiltAndroidApp le indica a Hilt que esta es la clase base para la inyección de dependencias.
@HiltAndroidApp
class EduSyncApplication : Application() {
    // No se necesita código adicional por ahora, Hilt hace el trabajo pesado aquí.
}
