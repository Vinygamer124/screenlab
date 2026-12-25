package com.hiep.screenlab

import android.service.quicksettings.TileService

class RestoreTile : TileService() {
    override fun onClick() {
        if (Screen.ready()) Thread { Screen.restore(applicationContext) }.start()
    }
}
