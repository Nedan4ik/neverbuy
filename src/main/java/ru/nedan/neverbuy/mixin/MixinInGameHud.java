package ru.nedan.neverbuy.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.nedan.neverbuy.NeverBuy;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(InGameHud.class)
public class MixinInGameHud {

    @Unique
    private final Pattern PATTERN = Pattern.compile("Монет[^0-9]*([0-9][0-9,]*)");

    @Inject(
            method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V"
            )
    )
    private void onRenderSidebar(DrawContext context,
                                 ScoreboardObjective objective,
                                 CallbackInfo ci) {

        Scoreboard scoreboard = objective.getScoreboard();

        scoreboard.getScoreboardEntries(objective).stream()
                .filter(score -> !score.hidden())
                .limit(15L)
                .forEach(scoreboardEntry -> {

                    Team team = scoreboard.getScoreHolderTeam(scoreboardEntry.owner());
                    Text name = scoreboardEntry.name();
                    Text decorated = Team.decorateName(team, name);

                    String strip = Formatting.strip(decorated.getString());

                    if (!strip.contains("Монет")) return;

                    Matcher matcher =
                            PATTERN.matcher(strip);

                    if (matcher.find()) {
                        String raw = matcher.group(1);

                        int value = Integer.parseInt(raw.replace(",", ""));
                        NeverBuy.clientInstance().playerContext().setBalance(value);
                    }
                });
    }
}
