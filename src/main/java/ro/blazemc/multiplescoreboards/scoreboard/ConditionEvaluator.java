package ro.blazemc.multiplescoreboards.scoreboard;

import org.bukkit.entity.Player;
import ro.blazemc.multiplescoreboards.config.NamedCondition;
import ro.blazemc.multiplescoreboards.config.PluginConfiguration;
import ro.blazemc.multiplescoreboards.config.ScoreboardDefinition;
import ro.blazemc.multiplescoreboards.placeholder.PlaceholderService;
import ro.blazemc.multiplescoreboards.world.WorldDimensions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public final class ConditionEvaluator {

    private static final int MAX_DEPTH = 8;
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private static final String[] OPERATORS = {
            "!=", "!<-", "!|-", "!-|", ">=", "<=", "<-", "|-", "-|", "=", ">", "<"
    };

    private final PlaceholderService placeholders;
    private final Supplier<PluginConfiguration> configuration;
    private final Supplier<Boolean> dimensionSync;

    public ConditionEvaluator(
            PlaceholderService placeholders,
            Supplier<PluginConfiguration> configuration,
            Supplier<Boolean> dimensionSync
    ) {
        this.placeholders = placeholders;
        this.configuration = configuration;
        this.dimensionSync = dimensionSync;
    }

    public boolean matches(Player player, ScoreboardDefinition definition) {
        if (player == null || definition == null) {
            return false;
        }
        if (!definition.permission().isBlank() && !player.hasPermission(definition.permission())) {
            return false;
        }
        if (!definition.hasConditions()) {
            return true;
        }
        for (String expression : definition.displayConditions()) {
            if (!evaluateExpression(player, expression)) {
                return false;
            }
        }
        return true;
    }

    public String placeholderValue(Player player, String name) {
        PluginConfiguration config = configuration.get();
        if (config == null) {
            return "";
        }
        NamedCondition condition = config.condition(name);
        if (condition == null) {
            return "";
        }
        return evaluateNamed(player, condition) ? condition.trueText() : condition.falseText();
    }

    public boolean evaluateExpression(Player player, String expression) {
        if (expression == null || expression.isBlank()) {
            return true;
        }
        int depth = DEPTH.get();
        if (depth >= MAX_DEPTH) {
            return false;
        }
        DEPTH.set(depth + 1);
        try {
            return evaluateExpression0(player, expression);
        } finally {
            DEPTH.set(depth);
        }
    }

    private boolean evaluateExpression0(Player player, String expression) {
        String trimmed = expression.trim();
        PluginConfiguration config = configuration.get();
        if (config != null) {
            NamedCondition named = config.condition(trimmed);
            if (named != null) {
                return evaluateNamed(player, named);
            }
        }
        if (trimmed.indexOf(';') >= 0) {
            for (String part : trimmed.split(";")) {
                if (!evaluateExpression(player, part)) {
                    return false;
                }
            }
            return true;
        }
        List<String> orParts = splitOr(trimmed);
        if (orParts.size() > 1) {
            for (String part : orParts) {
                if (evaluateExpression(player, part)) {
                    return true;
                }
            }
            return false;
        }
        return evaluateSingle(player, trimmed);
    }

    private boolean evaluateNamed(Player player, NamedCondition condition) {
        if (condition.expressions().isEmpty()) {
            return true;
        }
        if (condition.or()) {
            for (String expression : condition.expressions()) {
                if (evaluateExpression(player, expression)) {
                    return true;
                }
            }
            return false;
        }
        for (String expression : condition.expressions()) {
            if (!evaluateExpression(player, expression)) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluateSingle(Player player, String expression) {
        String trimmed = expression.trim();
        if (trimmed.isEmpty()) {
            return true;
        }
        boolean negatedPermission = trimmed.regionMatches(true, 0, "!permission:", 0, 12);
        if (negatedPermission || trimmed.regionMatches(true, 0, "permission:", 0, 11)) {
            String node = negatedPermission ? trimmed.substring(12).trim() : trimmed.substring(11).trim();
            boolean has = player.hasPermission(node);
            return negatedPermission != has;
        }
        String operator = findOperator(trimmed);
        if (operator == null) {
            PluginConfiguration config = configuration.get();
            if (config != null && config.condition(trimmed) != null) {
                return evaluateExpression(player, trimmed);
            }
            String resolved = resolve(player, trimmed);
            return "true".equalsIgnoreCase(resolved) || "yes".equalsIgnoreCase(resolved);
        }
        int index = trimmed.indexOf(operator);
        String leftRaw = trimmed.substring(0, index);
        String rightRaw = trimmed.substring(index + operator.length());
        String left = resolve(player, leftRaw);
        String right = resolve(player, rightRaw);
        return compare(left, operator, right);
    }

    private boolean compare(String left, String operator, String right) {
        return switch (operator) {
            case "=" -> equalsAny(left, right);
            case "!=" -> !equalsAny(left, right);
            case ">" -> number(left) > number(right);
            case ">=" -> number(left) >= number(right);
            case "<" -> number(left) < number(right);
            case "<=" -> number(left) <= number(right);
            case "<-" -> left.contains(right);
            case "!<-" -> !left.contains(right);
            case "|-" -> left.startsWith(right);
            case "!|-" -> !left.startsWith(right);
            case "-|" -> left.endsWith(right);
            case "!-|" -> !left.endsWith(right);
            default -> false;
        };
    }

    private boolean equalsAny(String left, String right) {
        if (right.indexOf('|') >= 0 && right.indexOf('%') < 0) {
            for (String option : right.split("\\|")) {
                if (left.equals(option)) {
                    return true;
                }
            }
            return false;
        }
        return left.equals(right);
    }

    private double number(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException exception) {
            return Double.NaN;
        }
    }

    private String resolve(Player player, String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw;
        if (Boolean.TRUE.equals(dimensionSync.get()) && player != null && player.getWorld() != null && text.contains("%world%")) {
            text = text.replace("%world%", WorldDimensions.overworldName(player.getWorld().getName()));
        }
        return placeholders.resolve(player, text);
    }

    private static String findOperator(String expression) {
        int bestIndex = -1;
        String best = null;
        for (String operator : OPERATORS) {
            int index = expression.indexOf(operator);
            if (index < 0) {
                continue;
            }
            if (best == null || index < bestIndex || (index == bestIndex && operator.length() > best.length())) {
                best = operator;
                bestIndex = index;
            }
        }
        return best;
    }

    private List<String> splitOr(String expression) {
        String[] rough = expression.split("(?<![-!])\\|(?!-)");
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String piece : rough) {
            if (current.length() == 0) {
                current.append(piece);
                continue;
            }
            if (looksLikeCondition(piece.trim())) {
                parts.add(current.toString());
                current.setLength(0);
                current.append(piece);
            } else {
                current.append('|').append(piece);
            }
        }
        if (current.length() > 0) {
            parts.add(current.toString());
        }
        return parts;
    }

    private boolean looksLikeCondition(String value) {
        if (value.isEmpty()) {
            return false;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.startsWith("permission:") || lower.startsWith("!permission:")) {
            return true;
        }
        PluginConfiguration config = configuration.get();
        if (config != null && config.condition(value) != null) {
            return true;
        }
        return findOperator(value) != null;
    }
}
