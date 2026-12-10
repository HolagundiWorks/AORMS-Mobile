package com.holagundi.aorms.mobile.ui

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.holagundi.aorms.mobile.R
import com.holagundi.aorms.mobile.portal.PortalServer
import com.holagundi.aorms.mobile.portal.PortalService
import com.holagundi.aorms.mobile.portal.WifiAddresses
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class PortalViewModel @Inject constructor(
    private val portal: PortalServer,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    val state = portal.state

    fun start() {
        val address = WifiAddresses.current()
        if (address == null) {
            portal.fail(context.getString(R.string.portal_no_wifi))
            return
        }
        ContextCompat.startForegroundService(
            context,
            Intent(context, PortalService::class.java).putExtra(PortalService.ADDRESS, address),
        )
    }

    fun stop() {
        context.startService(Intent(context, PortalService::class.java).setAction(PortalService.STOP))
    }
}
