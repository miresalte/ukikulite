package knf.kuma.backup.firestore

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import knf.kuma.backup.firestore.data.TopData
import xdroid.toaster.Toaster.toast

/** UKIKU Lite no incluye Firebase: sin sesion ni sincronizacion en la nube. */
object FirestoreManager {
    enum class State { IDLE, UPLOAD, SYNC }

    class User(val uid: String, val displayName: String?)

    val user: User? = null
    val uid: String? = null
    const val isLoggedIn = false

    val favsLiveData = MutableLiveData(State.IDLE)
    val eaLiveData = MutableLiveData(State.IDLE)
    val achievementsLiveData = MutableLiveData(State.IDLE)
    val genresLiveData = MutableLiveData(State.IDLE)
    val historyLiveData = MutableLiveData(State.IDLE)
    val queueLiveData = MutableLiveData(State.IDLE)
    val seeingLiveData = MutableLiveData(State.IDLE)

    fun start() {}
    fun updateTop() {}
    fun updateTopSync(): String? = null

    fun listenTop(callback: (list: List<TopData>) -> Unit): ListenerRegistration {
        callback(emptyList())
        return ListenerRegistration()
    }

    fun doLogin(activity: Activity) {
        toast("No disponible en UKIKU Lite")
    }

    fun doSignOut(context: Context) {}

    fun handleLogin(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?) = false
}

class ListenerRegistration {
    fun remove() {}
}

class SyncRequest {
    fun history() {}
    fun achievements() {}
    fun ea() {}
    fun favs() {}
    fun genres() {}
    fun queue() {}
    fun seeing() {}
    fun top() {}
    fun all() {}
}

fun syncData(uploads: SyncRequest.() -> Unit) {}
