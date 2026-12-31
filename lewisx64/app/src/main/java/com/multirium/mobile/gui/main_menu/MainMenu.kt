package com.multirium.mobile.gui.main_menu

import android.app.AlertDialog
import android.content.DialogInterface
import android.view.View
import android.view.ViewGroup
import com.multirium.mobile.R
import com.multirium.mobile.core.Samp.activity
import com.multirium.mobile.databinding.MainMenuLayoutBinding
import com.multirium.mobile.gui.NativeGui
import com.multirium.mobile.gui.main_menu.obj.MapIcon
import com.multirium.mobile.gui.main_menu.utils.MainMenuTimer
import com.multirium.mobile.gui.main_menu.adapter.MainMenuAdapter
import com.multirium.mobile.gui.pausemenu.SettingsMenu
import com.multirium.mobile.gui.util.LinearItemDecoration
import com.multirium.mobile.gui.util.NoScrollLinearLayoutManager
import java.util.Locale
import kotlin.jvm.internal.Reflection

class MainMenu : NativeGui<MainMenuLayoutBinding>(
    Reflection.getOrCreateKotlinClass(MainMenuLayoutBinding::class.java),
    false, false, true, false
) {
    // Выносим получение binding в ленивое свойство, чтобы оно запрашивалось при фактическом показе/обращении
    private val bind by lazy { getBinding() as MainMenuLayoutBinding }
    val view: View by lazy { bind.root }

    private val list: List<MapIcon> = listOf(
        MapIcon("ВЫЙТИ ИЗ ИГРЫ", R.drawable.target_notify_exit),
        MapIcon("НАСТРОЙКИ", R.drawable.main_menu_settings_icon),
        MapIcon("КАРТА", R.drawable.main_menu_map_icon),
        MapIcon("ПРОДОЛЖИТЬ", R.drawable.main_menu_continue_icon)
    )

    private val adapter = MainMenuAdapter(list)
    private lateinit var timer: MainMenuTimer

    external fun exit()

    init {
        // Принудительно переносим всю инициализацию элементов интерфейса в UI-поток Android
        activity.runOnUiThread {
            setupUI()
        }
    }

    private fun setupUI() {
        // Инициализируем таймер, когда binding гарантированно готов
        timer = MainMenuTimer(bind.gameMenuAfkText, "НА ПАУЗЕ :")

        adapter.onItemClick = { item ->
            val upperCase = item.title.uppercase(Locale.ROOT) // Заменили устаревший toUpperCase
            when (upperCase) { // Уходим от ненадежных hashCode в String-константах для читаемости и стабильности
                "НАСТРОЙКИ" -> {
                    setChildrenVisibility(bind.root, false)
                    val settingsMenu = SettingsMenu()
                    settingsMenu.showSettingsMenu()
                    settingsMenu.exitCallback = {
                        settingsMenu.destroy()
                        setChildrenVisibility(bind.root, true)
                    }
                }
                "ПРОДОЛЖИТЬ" -> {
                    destroy()
                    timer.stop()
                    exit()
                }
                "ВЫЙТИ ИЗ ИГРЫ" -> {
                    showExitDialog()
                }
                "КАРТА" -> {
                    val menuMap = MenuMap()
                    bind.root.visibility = View.GONE
                    menuMap.exitCallback = {
                        bind.root.visibility = View.VISIBLE
                    }
                }
            }
        }
        bind.menuRc.layoutManager = NoScrollLinearLayoutManager(activity, 0)
        bind.menuRc.adapter = adapter
        bind.menuRc.addItemDecoration(LinearItemDecoration(0.22115f, 1.0f, 0.036f))

        timer.reset()
        timer.start()

        bind.root.visibility = View.VISIBLE
        bind.root.requestLayout()
        bind.root.invalidate()
    }

    private fun showExitDialog() {
        AlertDialog.Builder(activity).apply {
            setTitle("Подтверждение выхода")
            setMessage("Вы уверены, что хотите выйти из игры?")
            setPositiveButton("Да") { _, _ -> activity.finishAndRemoveTask() }
            setNegativeButton("Нет") { dialog, _ -> dialog.dismiss() }
            create()
            show()
        }
    }

    fun setChildrenVisibility(viewGroup: ViewGroup, toggle: Boolean) {
        viewGroup.visibility = if (toggle) View.VISIBLE else View.GONE
    }

    override fun receivePacket(type: Int, data: String?) {
        TODO("Not yet implemented")
    }
}
