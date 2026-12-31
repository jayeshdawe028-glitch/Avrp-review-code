package com.multirium.mobile.gui

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import com.multirium.mobile.GUIWrapper
import com.multirium.mobile.databinding.GameLoadScreenBinding
import org.json.JSONException
import org.json.JSONObject

class LoadingScreen : GUIWrapper {
    private var binding: GameLoadScreenBinding? = null
    private var activity: Activity? = null
    private var root: ViewGroup? = null

    override fun onShow(data: JSONObject?) {
        if (binding!!.root.parent == null) {
            root!!.addView(binding!!.root)
        }
    }

    override fun onClose() {
        if (binding!!.root.parent != null) {
            root!!.removeView(binding!!.root)
        }
    }

    override fun receiveUIpacket(data: JSONObject?) {
        val str: String
        try {
            checkNotNull(data)
            str = data.getString("loading")
        } catch (e: JSONException) {
            throw RuntimeException(e)
        }
        binding!!.gameStatus.text = str
    }

    companion object {
        @JvmStatic
        fun newInstance(activity: Activity?, root: ViewGroup?): LoadingScreen {
            val screen = LoadingScreen()
            screen.activity = activity
            screen.root = root
            screen.binding =
                GameLoadScreenBinding.inflate(LayoutInflater.from(activity), root, false)
            return screen
        }
    }
}