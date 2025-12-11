package top.haha44444.huchenfeng

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.scoreboard.Scoreboard
import top.haha44444.huchenfeng.commands.ReloadCommand
import top.haha44444.huchenfeng.listener.EatListener
import top.haha44444.huchenfeng.listener.PlayerBedEnterListener
import java.util.Locale


open class Huchenfeng : JavaPlugin() {
    lateinit var eatListener: EatListener
    private set
    lateinit var playerBedEnterListener: PlayerBedEnterListener
    private set
    lateinit var androidColor: ChatColor
    private set
    lateinit var appleColor: ChatColor
    private set
    lateinit var scoreboard: Scoreboard
    private set

    fun loadConfig() {
        val androidColorStr = config.getString("glowing-color.android") ?: ""
        androidColor = ChatColor.valueOf(androidColorStr.uppercase(Locale.getDefault()))

        val appleColorStr = config.getString("glowing-color.apple") ?: ""
        appleColor = ChatColor.valueOf(appleColorStr.uppercase(Locale.getDefault()))
    }

    init {
        loadConfig()
    }

    override fun onEnable() {
        // Plugin startup logic
        logger.info("户晨风正在入侵服务器...")
        logger.info("户晨风正在分辨安卓/苹果食物")

        saveDefaultConfig()

        // scoreboard
        scoreboard = Bukkit.getScoreboardManager().newScoreboard
        ensureTeams()

        // listener
        eatListener = EatListener(this)
        playerBedEnterListener = PlayerBedEnterListener(this)

        // register listener
        server.pluginManager.registerEvents(eatListener, this)
        server.pluginManager.registerEvents(playerBedEnterListener, this)

        // command
        getCommand("huchenfeng")!!.setExecutor(ReloadCommand(this))

        // tab complete
        getCommand("huchenfeng")!!.tabCompleter = ReloadCommand(this)

        logger.info("户晨风已成功入侵服务器")
    }

    fun ensureTeams() {
        if (scoreboard.getTeam("androidTeam") == null) {
            val android = scoreboard.registerNewTeam("androidTeam")
            android.color = androidColor

            logger.info("Android color: $androidColor")
        }

        if (scoreboard.getTeam("appleTeam") == null) {
            val apple = scoreboard.registerNewTeam("appleTeam")
            apple.color = appleColor
            logger.info("Apple color: $appleColor")
        }

    }

    fun reloadTeams() {
        val android = scoreboard.getTeam("androidTeam")
        android?.color = androidColor
        logger.info("Android color: $androidColor")

        val apple = scoreboard.getTeam("appleTeam")
        apple?.color = appleColor
        logger.info("Apple color: $appleColor")
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }

}
