package top.haha44444.huchenfeng.utils

import org.bukkit.ChatColor

fun String.colorize(): String =
    ChatColor.translateAlternateColorCodes('&', this)
