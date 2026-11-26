package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class LauncherCloudProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val layoutMode: String = HomeLayoutMode.MINIMAL_LIST.key,
    val icon3DStyle: String = Icon3DStyle.KEYCAP_3D.key,
    val showBatteryPercent: Boolean = true,
    val use24HourClock: Boolean = true,
    val showGridLabels: Boolean = true,
    val hiddenPackages: List<String> = emptyList(),
    val favorites: List<Map<String, String>> = emptyList(),
    val gestures: Map<String, Map<String, String>> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class LauncherCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("El usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    fun observeProfile(userId: String): Flow<LauncherCloudProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión activa cambió; se rechaza lectura cruzada." }
        val docRef = db.collection("users")
            .document(userId)
            .collection("launcher_profiles")
            .document(DEFAULT_PROFILE_ID)
        val path = docRef.path

        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            LauncherCloudProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(userId: String, prefs: LauncherPreferences): Result<Unit> {
        val path = "users/$userId/launcher_profiles/$DEFAULT_PROFILE_ID"
        var op = OperationType.WRITE
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión activa cambió; se rechaza escritura cruzada." }

            val docRef = db.collection("users")
                .document(userId)
                .collection("launcher_profiles")
                .document(DEFAULT_PROFILE_ID)

            val boundedHidden = prefs.hiddenPackages
                .filter { it.isNotBlank() }
                .take(MAX_HIDDEN_PACKAGES)

            val boundedFavorites = prefs.favorites
                .take(MAX_FAVORITES)
                .map { slot ->
                    mapOf(
                        "id" to slot.id,
                        "kind" to slot.kind.name,
                        "label" to slot.label,
                        "subtitle" to slot.subtitle,
                        "functionId" to (slot.functionType?.id ?: ""),
                        "packageName" to (slot.packageName ?: "")
                    )
                }

            val boundedGestures = prefs.gestures
                .entries
                .take(MAX_GESTURES)
                .associate { (trigger, binding) ->
                    trigger.key to mapOf(
                        "action" to binding.action.key,
                        "targetPackageName" to (binding.targetPackageName ?: ""),
                        "targetAppLabel" to (binding.targetAppLabel ?: "")
                    )
                }

            val existingSnapshot = docRef.get().await()
            if (!existingSnapshot.exists()) {
                op = OperationType.CREATE
                val createPayload = mapOf(
                    "userId" to userId,
                    "layoutMode" to prefs.layoutMode.key,
                    "icon3DStyle" to prefs.icon3DStyle.key,
                    "showBatteryPercent" to prefs.showBatteryPercent,
                    "use24HourClock" to prefs.use24HourClock,
                    "showGridLabels" to prefs.showGridLabels,
                    "hiddenPackages" to boundedHidden,
                    "favorites" to boundedFavorites,
                    "gestures" to boundedGestures,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                op = OperationType.UPDATE
                val updatePayload = mapOf(
                    "layoutMode" to prefs.layoutMode.key,
                    "icon3DStyle" to prefs.icon3DStyle.key,
                    "showBatteryPercent" to prefs.showBatteryPercent,
                    "use24HourClock" to prefs.use24HourClock,
                    "showGridLabels" to prefs.showGridLabels,
                    "hiddenPackages" to boundedHidden,
                    "favorites" to boundedFavorites,
                    "gestures" to boundedGestures,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }
    }

    fun toLauncherPreferences(
        profile: LauncherCloudProfile,
        honorGuideDismissed: Boolean
    ): LauncherPreferences {
        val favorites = profile.favorites.mapNotNull { item ->
            val id = item["id"]?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val kindRaw = item["kind"] ?: return@mapNotNull null
            val kind = FavoriteKind.entries.firstOrNull { it.name == kindRaw }
                ?: return@mapNotNull null
            val label = item["label"] ?: return@mapNotNull null
            val subtitle = item["subtitle"].orEmpty()
            val functionId = item["functionId"]?.takeIf { it.isNotBlank() }
            val packageName = item["packageName"]?.takeIf { it.isNotBlank() }
            FavoriteSlot(
                id = id,
                kind = kind,
                label = label,
                subtitle = subtitle,
                functionType = functionId?.let { QuickFunctionType.fromId(it) },
                packageName = packageName
            )
        }

        val gestures = LauncherPreferences.defaultGestures().toMutableMap()
        profile.gestures.forEach { (triggerKey, map) ->
            val trigger = GestureTrigger.fromKey(triggerKey) ?: return@forEach
            val actionKey = map["action"] ?: return@forEach
            val action = GestureAction.fromKey(actionKey)
            val pkg = map["targetPackageName"]?.takeIf { it.isNotBlank() }
            val appLabel = map["targetAppLabel"]?.takeIf { it.isNotBlank() }
            gestures[trigger] = GestureBinding(
                trigger = trigger,
                action = action,
                targetPackageName = pkg,
                targetAppLabel = appLabel
            )
        }

        return LauncherPreferences(
            favorites = favorites,
            hiddenPackages = profile.hiddenPackages.toSet(),
            gestures = gestures,
            layoutMode = HomeLayoutMode.fromKey(profile.layoutMode),
            icon3DStyle = Icon3DStyle.fromKey(profile.icon3DStyle),
            showBatteryPercent = profile.showBatteryPercent,
            use24HourClock = profile.use24HourClock,
            showGridLabels = profile.showGridLabels,
            honorGuideDismissed = honorGuideDismissed
        )
    }

    companion object {
        const val DEFAULT_PROFILE_ID = "default"
        private const val MAX_HIDDEN_PACKAGES = 200
        private const val MAX_FAVORITES = 40
        private const val MAX_GESTURES = 10
    }
}
