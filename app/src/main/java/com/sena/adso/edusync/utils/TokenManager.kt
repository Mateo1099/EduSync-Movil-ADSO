import javax.inject.Singleton

// Manager para manejar el token JWT y el rol del usuario de forma segura.
// Utiliza EncryptedSharedPreferences para proteger los datos sensibles.
@Singleton
class TokenManager @Inject constructor(@ApplicationContext private val context: Context) {

    // Clave maestra para encriptar
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    // Inicializa EncryptedSharedPreferences
    private val sharedPrefs = EncryptedSharedPreferences.create(
        "edu_sync_secure_prefs", // Nombre del archivo de preferencias
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        const val KEY_TOKEN = "jwt_token"
        const val KEY_ROLE = "user_role"
    }

    /** Guarda el token JWT después de un login exitoso. */
    fun saveToken(token: String) {
        sharedPrefs.edit().putString(KEY_TOKEN, token).apply()
    }

    /** Guarda el rol del usuario (Admin/Docente/Alumno). */
    fun saveRole(role: String) {
        sharedPrefs.edit().putString(KEY_ROLE, role).apply()
    }

    /** Obtiene el token de autenticación. */
    fun getToken(): String? {
        return sharedPrefs.getString(KEY_TOKEN, null)
    }

    /** Obtiene el rol del usuario para la navegación. */
    fun getRole(): String? {
        return sharedPrefs.getString(KEY_ROLE, null)
    }

    /** Cierra sesión y elimina todos los datos. */
    fun clear() {
        sharedPrefs.edit().clear().apply()
    }
}