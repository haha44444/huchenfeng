package top.haha44444.huchenfeng.commands

import net.kyori.adventure.text.Component
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import top.haha44444.huchenfeng.Huchenfeng
import java.util.Locale

class ReloadCommand(val plugin: Huchenfeng) : CommandExecutor, TabCompleter {
    val adminPermission = "huchenfeng.admin"

    private fun CommandSender.msg(text: String) {
        this.sendMessage(Component.text(text))
    }

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (!sender.hasPermission(adminPermission)) return true

        if (args.isEmpty()) return false

        val name = command.name.lowercase(Locale.ROOT)
        val arg0 = args[0].lowercase(Locale.ROOT)
        val plugin = plugin
        when (name) {
            "huchenfeng" -> {
                if (args.isEmpty()) {
                    sender.sendMessage("用法/huchenfeng reload")
                }

                if (args.size == 1) {
                    when (arg0) {
                        "reload" -> {
                            sender.msg("户晨风已重新开始分辨安卓/苹果食物")
                            plugin.reloadConfig()

                            plugin.eatListener.loadConfig()
                            plugin.loadConfig()
                            plugin.reloadTeams()
                            plugin.playerBedEnterListener.loadConfig()
                        }
                    }
                }

            }
        }

        return true
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): MutableList<String> {
        // No permission
        if (!sender.hasPermission(adminPermission)) return mutableListOf()

        val name = command.name.lowercase(Locale.ROOT)
        when (name) {
            "huchenfeng" -> {
                if (args.size == 1) {
                    return mutableListOf("reload")
                }
            }
        }
        return mutableListOf()
    }
}