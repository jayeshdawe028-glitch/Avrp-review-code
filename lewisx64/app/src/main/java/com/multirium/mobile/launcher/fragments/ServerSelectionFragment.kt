package com.multirium.mobile.launcher.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.multirium.mobile.databinding.LauncherServersBinding
import com.multirium.mobile.launcher.fragments.adapter.ServersAdapter
import com.multirium.mobile.launcher.util.Lists
import com.multirium.mobile.launcher.web.ServerInfoResponse
import kotlin.jvm.internal.Intrinsics

class ServerSelectionFragment : Fragment() {
    private var _binding: LauncherServersBinding? = null
    var serversAdapter: ServersAdapter? = null
    var slist: ArrayList<ServerInfoResponse> = ArrayList()
    var recommendedList: ArrayList<ServerInfoResponse> = ArrayList()
    private val binding: LauncherServersBinding?
        get() {
            val launcherServersBinding =
                this._binding
            Intrinsics.checkNotNull(launcherServersBinding)
            return launcherServersBinding
        }

    override fun onCreate(bundle: Bundle?) {
        super.onCreate(bundle)
    }

    override fun onCreateView(
        layoutInflater: LayoutInflater,
        viewGroup: ViewGroup?,
        bundle: Bundle?
    ): View {
        Intrinsics.checkNotNullParameter(layoutInflater, "inflater")
        this._binding = LauncherServersBinding.inflate(layoutInflater, viewGroup, false)
        val root = binding!!.root
        Intrinsics.checkNotNullExpressionValue(root, "getRoot(...)")
        return root
    }

    override fun onViewCreated(view: View, bundle: Bundle?) {
        Intrinsics.checkNotNullParameter(view, "view")
        super.onViewCreated(view, bundle)
        // all servers
        val percentRecyclerView2 = binding!!.serversAllRc
        this.slist = Lists.slist
        val recommendedId = 1
        val onServerClick: Function1<ServerInfoResponse?, Unit> =
            { serverInfoResponse: ServerInfoResponse? ->
                if (serverInfoResponse != null) {
                    saveSelectedServer(serverInfoResponse)
                }
                this@ServerSelectionFragment.ServerSelectionFragmentBack(
                    this@ServerSelectionFragment,
                    view
                )
                Unit
            }
        serversAdapter = ServersAdapter(slist, recommendedId, onServerClick)
        percentRecyclerView2.adapter = serversAdapter
        // recommended
        val serversFavouriteRc = binding!!.serversFavouriteRc
        val recommendedList = ArrayList<ServerInfoResponse>()
        for (server in Lists.slist as List<ServerInfoResponse>) {
            if (server.serverId == recommendedId) {
                recommendedList.add(server)
            }
        }
        val recommendedAdapter = ServersAdapter(
            recommendedList,
            recommendedId
        ) { serverInfoResponse: ServerInfoResponse? ->
            saveSelectedServer(serverInfoResponse!!)
            this@ServerSelectionFragment.ServerSelectionFragmentBack(
                this@ServerSelectionFragment,
                view
            )
            Unit
        }
        serversFavouriteRc.adapter = recommendedAdapter
        binding!!.exitBtn.setOnClickListener { v: View? ->
            ServerSelectionFragmentBack(this, view)
        }
    }

    private fun saveSelectedServer(server: ServerInfoResponse) {
        val sharedPreferences =
            requireContext().getSharedPreferences("server_prefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putInt("serverId", server.serverId)
        editor.putString("serverName", server.serverName)
        editor.putInt("onlinePlayers", server.onlinePlayers)
        editor.putInt("maxPlayers", server.maxPlayers)
        editor.putBoolean("isAvailable", server.isAvailable)
        editor.putString("description", server.description)
        editor.apply()
        //updateServerUI();
    }

    fun ServerSelectionFragmentBack(serverSelectionFragment: ServerSelectionFragment, view: View?) {
        serverSelectionFragment.requireActivity().supportFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        this._binding = null
    }
}
