package com.holagundi.aorms.mobile.compat

import android.content.Context
import java.io.File

/**
 * Earlier stored values that this app still reads (owner answer D-3, 2026-12-01; listed in docs/LEGACY-NAMES.md of AORMS-Hub). Nothing
 * else in the app uses an earlier name. Values here are only read or moved, never written.
 */
object LegacyIds {
    /** Room database file name before the rename; moved once to the current name. */
    const val DATABASE = "archiman.db"

    /** Preferences DataStore name before the rename; moved once to the current name. */
    const val SESSION_DATASTORE = "archiman_session"

    /** Android Keystore aliases: keys cannot be renamed, so the credentials they protect stay under these aliases. */
    const val KEYSTORE_COMPANY_SESSION = "mynahub_company_api_session"
    const val KEYSTORE_CLOUD_SESSION = "mynahub_cloud_session"
    const val KEYSTORE_RECOVERY = "archiman.recovery.aes.v1"

    /** File formats written by earlier releases, still accepted when reading. */
    const val BACKUP_FORMAT = "archiman-backup"
    const val COMPANY_PACKAGE_FORMAT = "archiman-company"

    /** Markers at the start of files written by earlier releases: protected documents and internal recovery copies. */
    const val PROTECTED_FILE_MARKER = "ARCHISEC"
    const val RECOVERY_COPY_MARKER = "ARCHIREC1"

    /** Server identifier sent by AORMS Server for one release next to `product` (apps/server/src/compat.ts). */
    const val SERVER_SERVICE = "myna-api"

    /** Moves the earlier database and DataStore files to their current names once; does nothing when they are absent or already moved. */
    fun moveStoredFiles(context: Context, databaseName: String, sessionDataStore: String) {
        val oldDb = context.getDatabasePath(DATABASE)
        val newDb = context.getDatabasePath(databaseName)
        if (oldDb.exists() && !newDb.exists()) {
            for (suffix in listOf("", "-wal", "-shm", "-journal")) {
                val from = File(oldDb.path + suffix)
                if (from.exists()) from.renameTo(File(newDb.path + suffix))
            }
        }
        val dir = File(context.filesDir, "datastore")
        val oldStore = File(dir, "$SESSION_DATASTORE.preferences_pb")
        val newStore = File(dir, "$sessionDataStore.preferences_pb")
        if (oldStore.exists() && !newStore.exists()) oldStore.renameTo(newStore)
    }
}
