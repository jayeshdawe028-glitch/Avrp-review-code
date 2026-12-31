package com.multirium.mobile.launcher.fragments.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.multirium.mobile.R
import com.multirium.mobile.databinding.LauncherServersItemBinding
import com.multirium.mobile.launcher.fragments.adapter.ServersAdapter.ServerViewHolder
import com.multirium.mobile.launcher.web.ServerInfoResponse
import kotlin.jvm.internal.Intrinsics

class ServersAdapter(
    servers: List<ServerInfoResponse>,
    recommendedServerId: Int,
    onServerClick: Function1<ServerInfoResponse?, Unit>
) :
    RecyclerView.Adapter<ServerViewHolder>() {
    private val servers: List<ServerInfoResponse>
    private val recommendedServerId: Int
    private val onServerClick: Function1<ServerInfoResponse, Unit>

    init {
        Intrinsics.checkNotNullParameter(servers, "servers")
        Intrinsics.checkNotNullParameter(onServerClick, "onServerClick")
        this.servers = servers
        this.recommendedServerId = recommendedServerId
        this.onServerClick = onServerClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServerViewHolder {
        Intrinsics.checkNotNullParameter(parent, "parent")
        val binding =
            LauncherServersItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        Intrinsics.checkNotNullExpressionValue(binding, "inflate(...)")
        return ServerViewHolder(this, binding)
    }

    override fun onBindViewHolder(holder: ServerViewHolder, position: Int) {
        Intrinsics.checkNotNullParameter(holder, "holder")
        holder.bind(servers[position], position)
    }

    override fun getItemCount(): Int {
        return servers.size
    }

    inner class ServerViewHolder(`this$0`: ServersAdapter, binding: LauncherServersItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val binding: LauncherServersItemBinding
        val `this$0`: ServersAdapter

        init {
            Intrinsics.checkNotNullParameter(binding, "binding")
            this.`this$0` = `this$0`
            this.binding = binding
            binding.root.setOnClickListener {
                val pos = this@ServerViewHolder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onServerClick.invoke(servers[pos])
                }
            }
        }

        @SuppressLint("SetTextI18n")
        fun bind(server: ServerInfoResponse, position: Int) {
            Intrinsics.checkNotNullParameter(server, "server")

            binding.launcherServersItemNum.text = "#" + server.serverId
            binding.launcherServersItemName.text = server.serverName
            val progress = calculatePlayerProgress(server.onlinePlayers, server.maxPlayers)
            binding.launcherServersItemProgress.progress = progress

            val onlinePlayers = server.onlinePlayers
            if (onlinePlayers > 600) {
                //binding.launcherServersItemBusy.setText("ВЫСОКАЯ");
                binding.launcherServersItemProgress.progressDrawable =
                    AppCompatResources.getDrawable(
                        binding.root.context,
                        R.drawable.launcher_server_online_high_progress_bar
                    )
            } else if (onlinePlayers < 300 || onlinePlayers >= 601) {
                //binding.launcherServersItemBusy.setText("НИЗКАЯ");
                binding.launcherServersItemProgress.progressDrawable =
                    AppCompatResources.getDrawable(
                        binding.root.context,
                        R.drawable.launcher_server_online_low_progress_bar
                    )
            } else {
                //binding.launcherServersItemBusy.setText("СРЕДНЯЯ");
                binding.launcherServersItemProgress.progressDrawable =
                    AppCompatResources.getDrawable(
                        binding.root.context,
                        R.drawable.launcher_server_online_medium_progress_bar
                    )
            }

            //binding.launcherServersItemProgress.setVisibility(server.getHasCharacter() ? View.VISIBLE : View.GONE);
            val recommendedImageView = binding.launcherServersItemIsRecommended
            val visibility =
                if ((server.serverId == `this$0`.recommendedServerId)) View.VISIBLE else View.GONE
            if (visibility == View.VISIBLE) {
                binding.launcherServersItemBusy.text = "ТОП"
                binding.launcherServersItemBusy.visibility = View.VISIBLE
            } else {
                binding.launcherServersItemBusy.text = ""
                binding.launcherServersItemBusy.visibility = View.GONE
            }
            recommendedImageView.visibility = visibility

            setServerNumberStyle(server.serverId)
            if (!server.isAvailable) {
                binding.launcherServersItemProgress.visibility = View.GONE
                binding.launcherServersItemBusy.visibility = View.GONE
                binding.textview10000.text = "СЕРВЕР ВЫКЛЮЧЕН"
                binding.textview10000.visibility = View.VISIBLE
                binding.root.isEnabled = false
            } else {
                binding.launcherServersItemProgress.visibility = View.VISIBLE
                binding.launcherServersItemBusy.visibility = View.VISIBLE
                binding.textview10000.visibility = View.VISIBLE
                binding.textview10000.text =
                    "ОНЛАЙН СЕРВЕРА: " + server.onlinePlayers + " из " + server.maxPlayers
                binding.root.isEnabled = true
            }
        }

        private fun calculatePlayerProgress(onlinePlayers: Int, maxPlayers: Int): Int {
            if (maxPlayers > 0) {
                return (((onlinePlayers.toDouble()) / (maxPlayers.toDouble())) * 100).toInt()
            }
            return 0
        }

        private fun setServerNumberStyle(serverId: Int) {
            when (serverId) {
                1 -> {
                    binding.launcherServersItemNum.setBackgroundResource(R.drawable.launcher_servers_item_gold_bg)
                    binding.launcherServersItemNum.setTextColor(Color.parseColor("#4D3709"))
                }

                2 -> {
                    binding.launcherServersItemNum.setBackgroundResource(R.drawable.launcher_servers_item_purple_bg)
                    binding.launcherServersItemNum.setTextColor(Color.parseColor("#FFFFFF"))
                }

                else -> {}
            }
        }
    }
}