package top.haha44444.huchenfeng.listener

import org.bukkit.Sound
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerBedEnterEvent
import org.bukkit.event.player.PlayerBedEnterEvent.BedEnterResult.NOT_SAFE
import top.haha44444.huchenfeng.Huchenfeng
import top.haha44444.huchenfeng.utils.colorize

class PlayerBedEnterListener(val plugin: Huchenfeng): Listener {
    lateinit var bedMsg : String
    private set

    fun loadConfig() {
        bedMsg = plugin.config.getString("messages.bed")?.colorize() ?: ""
    }

    init {
        loadConfig()
    }

    @EventHandler
    fun onPlayerBedEnter(e: PlayerBedEnterEvent) {
        val player = e.player
        if (e.bedEnterResult == NOT_SAFE ) {
            e.isCancelled = true
            player.sendMessage(bedMsg)
            player.playSound(player.location, Sound.ENTITY_WARDEN_ANGRY, 1f, 1f)
        }
    }
}