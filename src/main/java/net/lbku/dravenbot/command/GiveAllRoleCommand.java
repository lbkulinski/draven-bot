package net.lbku.dravenbot.command;

import jakarta.annotation.PostConstruct;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public final class GiveAllRoleCommand extends ListenerAdapter {
    private final JDA jda;

    private static final String COMMAND_NAME;

    private static final String COMMAND_DESCRIPTION;

    private static final String ROLE_OPTION_NAME = "role";

    private static final String ROLE_OPTION_DESCRIPTION = "The role to give to all members";

    static {
        COMMAND_NAME = "giveallrole";

        COMMAND_DESCRIPTION = "Gives a role to all members in the server";
    }

    @Autowired
    public  GiveAllRoleCommand(JDA jda) {
        this.jda = jda;
    }

    @PostConstruct
    public void init() {
        SlashCommandData command = Commands.slash(COMMAND_NAME, COMMAND_DESCRIPTION)
                                           .addOption(OptionType.ROLE, ROLE_OPTION_NAME, ROLE_OPTION_DESCRIPTION, true)
                                           .setContexts(InteractionContextType.GUILD)
                                           .setDefaultPermissions(DefaultMemberPermissions.DISABLED);

        this.jda.updateCommands()
                .addCommands(command)
                .complete();

        this.jda.addEventListener(this);
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        event.deferReply(true)
             .queue();

        String name = event.getName();

        if (!Objects.equals(name, COMMAND_NAME)) {
            return;
        }

        OptionMapping option = event.getOption(ROLE_OPTION_NAME);

        if ((option == null) || (option.getType() != OptionType.ROLE)) {
            event.getHook()
                 .setEphemeral(true)
                 .sendMessage("The specified role is invalid.")
                 .queue();

            return;
        }

        Role role = option.getAsRole();

        Guild guild = event.getGuild();

        if (guild == null) {
            event.getHook()
                 .setEphemeral(true)
                 .sendMessage("This command can only be used in a server.")
                 .queue();

            return;
        }

        event.getGuild()
             .loadMembers()
             .onSuccess(members -> {
                 int processedCount = 0;

                 for (Member member : members) {
                     User user = member.getUser();

                     if (user.isBot()) {
                         continue;
                     }

                     List<Role> roles = member.getRoles();

                     if (roles.contains(role)) {
                         continue;
                     }

                     processedCount++;

                     guild.addRoleToMember(member, role)
                          .queue();
                 }

                 String mention = role.getAsMention();

                 String message = "Attempted to assign the role %s to %d members.".formatted(mention, processedCount);

                 event.getHook()
                      .setEphemeral(true)
                      .sendMessage(message)
                      .queue();
             })
             .onError(_ -> event.getHook()
                                .setEphemeral(true)
                                .sendMessage("An error occurred while loading members.")
                                .queue());
    }
}
