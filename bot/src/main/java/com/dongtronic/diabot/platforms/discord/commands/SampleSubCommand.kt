package com.dongtronic.diabot.platforms.discord.commands

import com.dongtronic.diabot.util.logger
import com.jagrosh.jdautilities.command.Command
import com.jagrosh.jdautilities.command.CommandEvent
import net.dv8tion.jda.api.interactions.InteractionContextType

class SampleSubCommand(category: Category, parent: Command?) : DiscordCommand(category, parent) {

    private val logger = logger()

    init {
        this.name = "sub"
        this.help = "an example sub command"
        this.ownerCommand = false
        this.aliases = arrayOf("s")
        this.category = category
        this.examples = arrayOf(this.parent!!.name + " sub")
        this.children = arrayOf(
                SampleListSubCommand(category, this),
                SampleAddSubCommand(category, this),
                SampleDeleteSubCommand(category, this)
        )
    }

    override fun execute(event: CommandEvent) {
        val subcommands = children.joinToString(", ") { it.name }
        event.replyError("Valid sub-commands are: $subcommands")
    }

    class SampleListSubCommand(category: Category, parent: Command?) : DiscordCommand(category, parent) {
        private val logger = logger()

        init {
            this.name = "list"
            this.help = "an example list subcommand"
            this.contexts = arrayOf(InteractionContextType.GUILD, InteractionContextType.BOT_DM)
            this.aliases = arrayOf("l")
        }

        override fun execute(event: CommandEvent) {
            // do a thing
        }
    }

    class SampleAddSubCommand(category: Category, parent: Command?) : DiscordCommand(category, parent) {
        private val logger = logger()

        init {
            this.name = "add"
            this.help = "an example add subcommand"
            this.contexts = arrayOf(InteractionContextType.GUILD, InteractionContextType.BOT_DM)
            this.aliases = arrayOf("a")
        }

        override fun execute(event: CommandEvent) {
            // do another thing
        }
    }

    class SampleDeleteSubCommand(category: Category, parent: Command?) : DiscordCommand(category, parent) {
        private val logger = logger()

        init {
            this.name = "delete"
            this.help = "an example delete subcommand"
            this.contexts = arrayOf(InteractionContextType.GUILD, InteractionContextType.BOT_DM)
            this.aliases = arrayOf("remove", "d", "r")
        }

        override fun execute(event: CommandEvent) {
            // do the third thing
        }
    }
}
