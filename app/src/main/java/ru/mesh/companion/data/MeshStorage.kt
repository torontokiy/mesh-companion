
package ru.mesh.companion.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.meshDataStore by preferencesDataStore(
    name = "mesh_companion"
)

class MeshStorage(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val PROFILE = stringPreferencesKey("profile_id")
        val DEMO = booleanPreferencesKey("demo_mode")
        val SNAPSHOT = stringPreferencesKey("snapshot")
    }

    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun isDemoMode(): Boolean {
        return context.meshDataStore.data.first()[Keys.DEMO] ?: true
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.meshDataStore.edit {
            it[Keys.DEMO] = enabled
        }
    }

    suspend fun saveCredentials(
        token: String,
        profileId: String
    ) {
        context.meshDataStore.edit {
            it[Keys.TOKEN] = token.trim()
            it[Keys.PROFILE] = profileId.trim()
        }
    }

    suspend fun getCredentials(): MeshCredentials? {
        val prefs = context.meshDataStore.data.first()

        val token = prefs[Keys.TOKEN]
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return MeshCredentials(
            token = token,
            profileId = prefs[Keys.PROFILE].orEmpty()
        )
    }

    suspend fun saveSnapshot(snapshot: MeshSnapshot) {
        context.meshDataStore.edit {
            it[Keys.SNAPSHOT] = json.encodeToString(snapshot)
        }
    }

    suspend fun getSnapshot(): MeshSnapshot? {
        val raw = context.meshDataStore.data.first()[Keys.SNAPSHOT]
            ?: return null

        return runCatching {
            json.decodeFromString<MeshSnapshot>(raw)
        }.getOrNull()
    }

    suspend fun clearCredentials() {
        context.meshDataStore.edit {
            it.remove(Keys.TOKEN)
            it.remove(Keys.PROFILE)
        }
    }
}
