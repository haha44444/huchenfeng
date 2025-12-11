package top.haha44444.huchenfeng.listener

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.attribute.Attribute
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import top.haha44444.huchenfeng.Huchenfeng
import top.haha44444.huchenfeng.utils.colorize
import java.util.*


class EatListener(val plugin: Huchenfeng): Listener {
    data class PotionEffects(
        val type: PotionEffectType,
        val durationTicks: Int,
        val level: Int
    )

    data class Attributes(
        val type: Attribute,
        val durationTicks: Long,
        val value: Double
    )

    var prefix: String? = null
    var appleMsg: String? = null
    var androidMsg: String? = null
    var undefinedMsg: String? = null
    var appleScale: Double = 1.0
    var androidScale: Double = 1.0

    private val appleFoods = EnumSet.noneOf(Material::class.java)
    private val androidFoods = EnumSet.noneOf(Material::class.java)

    private val applePotionEffects = mutableListOf<PotionEffects>()
    private val androidPotionEffects = mutableListOf<PotionEffects>()

    private val appleAttributes = mutableListOf<Attributes>()
    private val androidAttributes = mutableListOf<Attributes>()

    fun loadConfig() {
        val config = plugin.config
        prefix = config.getString("messages.prefix")?.colorize()
        appleMsg = config.getString("messages.apple")?.colorize()
        androidMsg = config.getString("messages.android")?.colorize()
        undefinedMsg = config.getString("messages.undefined")?.colorize()
        loadFoodsFromConfig(config)
        loadPotionEffectsFromConfig(config)
        loadAttributesFromConfig(config)
        appleScale = config.getDouble("scale.apple")
        androidScale = config.getDouble("scale.android")
    }

    init {
        loadConfig()
    }

    private fun addPotionEffect(player: Player, effects: List<PotionEffects>) {
        for (effect in effects) {
            player.addPotionEffect(PotionEffect(effect.type, effect.durationTicks, effect.level))
        }
    }

    private fun addAttribute(player: Player, attributes: List<Attributes>) {
        for (attribute in attributes) {
            val type = attribute.type
            val time = attribute.durationTicks
            val inst = player.getAttribute(type)
            inst?.baseValue = attribute.value
            delAttributeWithTime(player, type, time)
        }
    }

    private fun delAttributeWithTime(player: Player, attribute: Attribute, time: Long) {
        Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            val inst = player.getAttribute(attribute)
            inst?.baseValue = inst.defaultValue
        }, time)
    }


    @EventHandler
    fun onPlayerEat(e: PlayerItemConsumeEvent) {
        val player = e.player
        val item = e.item
        val scoreboard = plugin.scoreboard
        val appleTeam = scoreboard.getTeam("appleTeam")
        val androidTeam = scoreboard.getTeam("androidTeam")

        when {
            appleFoods.contains(item.type) -> {
                appleMsg?.let { Bukkit.broadcastMessage(prefix + it.replace("%player%", player.name)) }
                // Remove
                scoreboard.getEntryTeam(player.name)?.removeEntry(player.name)
                //Set
                player.scoreboard = scoreboard
                // Add
                appleTeam?.addEntry(player.name)
                // Potion
                addPotionEffect(player, applePotionEffects)
//                // Scale
//                val inst = player.getAttribute(Attribute.SCALE)
//                inst?.baseValue = appleScale
                addAttribute(player, appleAttributes)

//                player.sendMessage("effect:" + applePotionEffects.joinToString("\n"))
//                player.sendMessage("player team: " + scoreboard.getEntryTeam(player.name)?.name)
//                player.sendMessage("team color: ${appleTeam?.color()}")
            }

            androidFoods.contains(item.type) -> {
                androidMsg?.let { Bukkit.broadcastMessage(prefix + it.replace("%player%", player.name)) }
                // Remove
                scoreboard.getEntryTeam(player.name)?.removeEntry(player.name)
                //Set
                player.scoreboard = scoreboard
                // Add
                androidTeam?.addEntry(player.name)
                // Potion
                addPotionEffect(player, androidPotionEffects)
//                // Scale
//                val inst = player.getAttribute(Attribute.SCALE)
//                inst?.baseValue = androidScale
                addAttribute(player, androidAttributes)

//                player.sendMessage("effect:" + androidPotionEffects.joinToString("\n"))
//                player.sendMessage("player team: " + scoreboard.getEntryTeam(player.name)?.name)
//                player.sendMessage("team color: ${androidTeam?.color()}")
            }

            else -> {
                undefinedMsg?.let { Bukkit.broadcastMessage(prefix + it.replace("%player%", player.name)) }
            }
        }
    }

    private fun loadFoodsFromConfig(cfg: FileConfiguration) {
        appleFoods.clear()
        androidFoods.clear()


        fun parseList(path: String, target: MutableSet<Material>) {
            val list = cfg.getStringList(path)
            list.forEach { name ->
                val mat = runCatching { Material.valueOf(name.uppercase(Locale.getDefault())) }.getOrNull()
                if (mat != null) target.add(mat) else plugin.logger.warning("未知的Material: $name")
            }
        }


        parseList("foods.apple", appleFoods)
        parseList("foods.android", androidFoods)


        plugin.logger.info("Apple foods: ${appleFoods.size}, Android foods: ${androidFoods.size}")
    }

    private fun loadPotionEffectsFromConfig(cfg: FileConfiguration) {
        applePotionEffects.clear()
        androidPotionEffects.clear()

        fun parseList(path: String, target: MutableList<PotionEffects>) {
            val list = cfg.getStringList(path)
            if (list.isEmpty()) {
                plugin.logger.info("effect节点下没有配置药水效果")
                return
            }

            list.forEach { line ->
                val parts = line.split(",").map { it.trim() }

                if (parts.size < 3) {
                    plugin.logger.warning("药水效果格式错误 ($path): $line，应为 PotionEffectType,Ticks,Level")
                    return@forEach
                }

                val typeStr = parts[0]
                val durationTicksStr = parts[1]
                val levelStr = parts[2]

                val type = PotionEffectType.getByName(typeStr.uppercase(Locale.getDefault()))
                if (type == null) {
                    plugin.logger.warning("未知的 PotionEffectType: $typeStr (路径: $path)")
                    return@forEach
                }

                val durationTicks = durationTicksStr.toIntOrNull()
                if (durationTicks == null) {
                    plugin.logger.warning("无效的持续时间(tick): $durationTicksStr (路径: $path, 行: $line)")
                    return@forEach
                }

                val level = levelStr.toIntOrNull()
                if (level == null) {
                    plugin.logger.warning("无效的等级: $levelStr (路径: $path, 行: $line)")
                    return@forEach
                }

                target += PotionEffects(type, durationTicks, level)

            }


        }


        parseList("effect.apple", applePotionEffects)
        parseList("effect.android", androidPotionEffects)

        plugin.logger.info("Apple Potion effects: ${applePotionEffects.size}, Android Potion effects: ${androidPotionEffects.size}")
    }

    fun loadAttributesFromConfig(cfg: FileConfiguration) {
        appleAttributes.clear()
        androidAttributes.clear()

        fun parseList(path: String, target: MutableList<Attributes>) {
            val list = cfg.getStringList(path)
            if (list.isEmpty()) {
                plugin.logger.info("attribute节点下没有配置属性")
                return
            }

            list.forEach { line ->
                val parts = line.split(",").map { it.trim() }

                if (parts.size < 3) {
                    plugin.logger.warning("属性格式错误 ($path): $line，应为 Attribute,Tick,Value")
                    return@forEach
                }

                val typeStr = parts[0]
                val durationTicksStr = parts[1]
                val valueStr = parts[2]

                val key = NamespacedKey.fromString(typeStr) ?: return@forEach
//                plugin.logger.warning("key: $key")
                val type = Registry.ATTRIBUTE.get(key)
//                plugin.logger.warning("type: $type")

                if (type == null) {
                    plugin.logger.warning("未知的 Attribute: $typeStr (路径: $path)")
                    return@forEach
                }

                val durationTicks = durationTicksStr.toLongOrNull()
                if (durationTicks == null) {
                    plugin.logger.warning("无效的持续时间(tick): $durationTicksStr (路径: $path, 行: $line)")
                    return@forEach
                }

                val value = valueStr.toDoubleOrNull()
                if (value == null) {
                    plugin.logger.warning("无效的值: $valueStr (路径: $path, 行: $line)")
                    return@forEach
                }

                target += Attributes(type, durationTicks, value)

            }


        }
        parseList("attribute.apple", appleAttributes)
        parseList("attribute.android", androidAttributes)

        plugin.logger.info("Apple attribute: ${appleAttributes.size}, Android attribute: ${androidAttributes.size}")

    }

}