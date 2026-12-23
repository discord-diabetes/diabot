package com.dongtronic.diabot.platforms.discord.commands

import com.dongtronic.diabot.util.logger
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.components.actionrow.ActionRow
import net.dv8tion.jda.api.components.buttons.Button

interface ApplicationCommand {
    val commandName: String

    suspend fun execute(event: SlashCommandInteractionEvent)

    suspend fun execute(event: ButtonInteractionEvent): Boolean = false

    suspend fun execute(event: ModalInteractionEvent): Boolean = false

    fun config(): CommandData

    fun String.generateId(): String = "$commandName:$this"

    fun replyError(event: SlashCommandInteractionEvent, exception: Throwable, message: String) {
        val reportButton = Button.link("https://github.com/discord-diabetes/diabot/issues/new?assignees=&labels=bug&template=bug_report.md", "Report bug")

        if (event.isAcknowledged) {
            event.hook.setEphemeral(true).editOriginal(message).setComponents(ActionRow.of(reportButton)).queue()
        } else {
            event.reply(message).addComponents(ActionRow.of(reportButton)).setEphemeral(true).queue()
        }
        logger().error(exception.message, exception)
    }

    fun replyError(event: ButtonInteractionEvent, exception: Throwable, message: String) {
        event.editMessage(message).setComponents(ActionRow.of(
                Button.link("https://github.com/discord-diabetes/diabot/issues/new?assignees=&labels=bug&template=bug_report.md", "Report bug")
        )).queue()
        logger().error(exception.message, exception)
    }
}
