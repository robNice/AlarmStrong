package de.robnice.alarmstrong.wear

import android.app.Application
import android.content.Context
import de.robnice.alarmstrong.core.alarmo.AlarmoRepository
import de.robnice.alarmstrong.core.ha.HaWebSocketClient
import de.robnice.alarmstrong.core.ha.haHttpClient
import de.robnice.alarmstrong.wear.alarm.WatchAlarm
import de.robnice.alarmstrong.wear.data.ConnectionStore
import de.robnice.alarmstrong.wear.data.PanelRemote
import de.robnice.alarmstrong.wear.sync.PhoneLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class WearApp : Application() {
    lateinit var container: WearContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = WearContainer(this)
    }
}

val Context.container: WearContainer get() = (applicationContext as WearApp).container

/** Objects that live as long as the app process. */
class WearContainer(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val connection = ConnectionStore(context.applicationContext)
    val phone = PhoneLink(context.applicationContext, connection)
    val alarm = WatchAlarm(context.applicationContext)

    private val haClient = HaWebSocketClient(haHttpClient(allowInsecure = BuildConfig.ALLOW_INSECURE_HA), scope)
    private val alarmo = AlarmoRepository(haClient, scope) { connection.value.value?.panels.orEmpty() }
    val remote = PanelRemote(haClient, alarmo, phone, connection.value, scope)
}
