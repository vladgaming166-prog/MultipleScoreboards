package ro.blazemc.multiplescoreboards.config;

import java.util.List;
import java.util.Locale;

public final class NamedCondition {

    private final String name;
    private final List<String> expressions;
    private final boolean or;
    private final String trueText;
    private final String falseText;

    public NamedCondition(String name, List<String> expressions, String type, String trueText, String falseText) {
        this.name = name;
        this.expressions = List.copyOf(expressions);
        this.or = type != null && type.equalsIgnoreCase("OR");
        this.trueText = trueText == null ? "true" : trueText;
        this.falseText = falseText == null ? "false" : falseText;
    }

    public String name() {
        return name;
    }

    public String key() {
        return name.toLowerCase(Locale.ROOT);
    }

    public List<String> expressions() {
        return expressions;
    }

    public boolean or() {
        return or;
    }

    public String trueText() {
        return trueText;
    }

    public String falseText() {
        return falseText;
    }
}
