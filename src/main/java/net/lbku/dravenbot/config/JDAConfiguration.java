package net.lbku.dravenbot.config;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class JDAConfiguration {
    @Bean
    public JDA buildJDA(Environment env) {
        String botToken = env.getRequiredProperty("app.discord.bot-token");

        return JDABuilder.createDefault(botToken)
                         .enableIntents(GatewayIntent.GUILD_MEMBERS)
                         .build();
    }
}
