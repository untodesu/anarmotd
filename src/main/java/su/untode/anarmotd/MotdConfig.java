package su.untode.anarmotd;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MotdConfig {
    public enum TitleMode {
        HIDDEN,
        PREFIX,
        SUBTITLE,
    }

    private static final String DEFAULT_MOTD = "AnarMOTD unconfigured!!";
    private static final String DEFAULT_MOTDS_TXT = "config/anarmotd/motds.txt";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = Paths.get("config", "anarmotd");
    private static final Path CONFIG_FILE = CONFIG_DIR.resolve("config.json");
    private static final Random RANDOM = new Random();

    private final List<Component> motds;

    private MotdConfig(List<Component> motds) {
        this.motds = motds;
    }

    public int motdCount() {
        return motds.size();
    }

    public Component randomMotd() {
        if(motds.isEmpty()) {
            return null;
        }

        return motds.get(RANDOM.nextInt(motds.size()));
    }

    public static MotdConfig load() {
        try {
            ensureDefaults();

            var jsonSource = Files.readString(CONFIG_FILE);
            var json = GSON.fromJson(jsonSource, JsonObject.class);

            JsonObject titleObject;
            JsonObject motdObject;

            if(json.has("title")) {
                titleObject = json.getAsJsonObject("title");
            }
            else {
                titleObject = new JsonObject();
            }

            if(json.has("motd")) {
                motdObject = json.getAsJsonObject("motd");
            }
            else {
                motdObject = new JsonObject();
            }

            var mode = parseTitleMode(stringOrDefault(titleObject, "mode", "hidden"));
            var titleColor = parseColor(stringOrDefault(titleObject, "color", "gray"));
            var titleStyle = buildStyle(titleColor, stringOrDefault(titleObject, "style", "none"));
            var titleValue = new StringBuilder(stringOrDefault(titleObject, "value", DEFAULT_MOTD));

            while(titleValue.length() < 4) {
                titleValue.append(" ");
            }

            var titleString = titleValue.toString();

            var motdColor = parseColor(stringOrDefault(motdObject, "color", "gold"));
            var motdStyle = buildStyle(motdColor, stringOrDefault(motdObject, "style", "none"));

            var motdsFile = Paths.get(stringOrDefault(motdObject, "file", DEFAULT_MOTDS_TXT));

            var lines = Files.readAllLines(motdsFile);
            var motds = new ArrayList<Component>();

            for(var line : lines) {
                var motdComponent = Component.literal(line).withStyle(motdStyle);

                switch(mode) {
                    case PREFIX -> {
                        var p1 = titleString.substring(0, 2);
                        var p2 = titleString.substring(2, 4);

                        var built = Component.empty();
                        built.append(Component.literal(p1).withStyle(titleStyle));
                        built.append(Component.literal(" "));
                        built.append(motdComponent);
                        built.append(Component.literal("\n"));
                        built.append(Component.literal(p2).withStyle(titleStyle));

                        motds.add(built);
                    }

                    case SUBTITLE -> {
                        var built = Component.empty();
                        built.append(Component.literal(titleString).withStyle(titleStyle));
                        built.append(Component.literal("\n"));
                        built.append(motdComponent);

                        motds.add(built);
                    }

                    default -> motds.add(motdComponent);
                }

            }

            return new MotdConfig(motds);
        }
        catch(Exception ex) {
            AnarMOTD.LOGGER.warn("{}", ex.toString());

            return new MotdConfig(Collections.emptyList());
        }
    }

    private static void ensureDefaults() throws IOException {
        Files.createDirectories(CONFIG_DIR);

        if(!Files.exists(CONFIG_FILE)) {
            var title = new JsonObject();
            title.addProperty("mode", "hidden");
            title.addProperty("color", "gray");
            title.addProperty("style", "none");
            title.addProperty("value", DEFAULT_MOTD);

            var motd = new JsonObject();
            motd.addProperty("file", DEFAULT_MOTDS_TXT);
            motd.addProperty("color", "gold");
            motd.addProperty("style", "none");

            var root = new JsonObject();
            root.add("title", title);
            root.add("motd", motd);

            Files.writeString(CONFIG_FILE, GSON.toJson(root));
        }

        var defaultMotds = CONFIG_DIR.resolve("motds.txt");

        if(!Files.exists(defaultMotds)) {
            Files.writeString(defaultMotds, "Someone forgot to write motds.txt! [1/2]\nSomeone forgot to write motds.txt! [2/2]");
        }
    }

    private static TitleMode parseTitleMode(String value) {
        return switch(value.toLowerCase()) {
            case "prefix"   -> TitleMode.PREFIX;
            case "subtitle" -> TitleMode.SUBTITLE;
            default         -> TitleMode.HIDDEN;
        };
    }

    private static ChatFormatting parseColor(String value) {
        return switch (value.toLowerCase()) {
            case "black"        -> ChatFormatting.BLACK;
            case "dark_blue"    -> ChatFormatting.DARK_BLUE;
            case "dark_green"   -> ChatFormatting.DARK_GREEN;
            case "dark_aqua"    -> ChatFormatting.DARK_AQUA;
            case "dark_red"     -> ChatFormatting.DARK_RED;
            case "dark_purple"  -> ChatFormatting.DARK_PURPLE;
            case "gold"         -> ChatFormatting.GOLD;
            case "dark_gray"    -> ChatFormatting.DARK_GRAY;
            case "blue"         -> ChatFormatting.BLUE;
            case "green"        -> ChatFormatting.GREEN;
            case "aqua"         -> ChatFormatting.AQUA;
            case "red"          -> ChatFormatting.RED;
            case "light_purple" -> ChatFormatting.LIGHT_PURPLE;
            case "yellow"       -> ChatFormatting.YELLOW;
            case "white"        -> ChatFormatting.WHITE;
            default             -> ChatFormatting.GRAY;
        };
    }

    private static Style buildStyle(ChatFormatting color, String styleString) {
        var style = Style.EMPTY.withColor(color);

        if(!styleString.equalsIgnoreCase("none")) {
            for(var part : styleString.toLowerCase().split(",")) {
                style = switch(part.trim()) {
                    case "bold"             -> style.withBold(true);
                    case "italic"           -> style.withItalic(true);
                    case "underline"        -> style.withUnderlined(true);
                    case "strikethrough"    -> style.withStrikethrough(true);
                    case "obfuscated"       -> style.withObfuscated(true);
                    default                 -> style;
                };
            }
        }

        return style;
    }

    private static String stringOrDefault(JsonObject json, String key, String defaultValue) {
        if(json.has(key)) {
            return json.get(key).getAsString();
        }

        return defaultValue;
    }
}
