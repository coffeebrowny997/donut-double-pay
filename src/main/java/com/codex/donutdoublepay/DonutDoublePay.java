package com.codex.donutdoublepay;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DonutDoublePay {
    private static final Pattern PAYMENT_PATTERN = Pattern.compile(
            "(?i)(?<![A-Za-z0-9_.])(\\.?[A-Za-z0-9_]{1,16})\\s+paid\\s+you\\s+\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?\\s*[kmbt]?)\\b"
    );

    private DonutDoublePay() {
    }

    public static Text decorate(Text message) {
        Optional<Suggestion> suggestion = findSuggestion(message.getString());

        if (suggestion.isEmpty()) {
            return message;
        }

        return withSuggestion(message, suggestion.get().command());
    }

    static Optional<Suggestion> findSuggestion(String line) {
        Matcher matcher = PAYMENT_PATTERN.matcher(line);

        if (!matcher.find()) {
            return Optional.empty();
        }

        String username = matcher.group(1);
        String amount = matcher.group(2);
        Optional<String> doubledAmount = doubleAmount(amount);

        return doubledAmount.map(value -> new Suggestion("/pay " + username + " " + value));
    }

    private static MutableText withSuggestion(Text message, String command) {
        ClickEvent clickEvent = new ClickEvent.SuggestCommand(command);
        HoverEvent hoverEvent = new HoverEvent.ShowText(Text.literal("Click to fill " + command).formatted(Formatting.GRAY));

        return message.copy().styled(style -> style
                .withClickEvent(clickEvent)
                .withHoverEvent(hoverEvent)
                .withInsertion(command));
    }

    private static Optional<String> doubleAmount(String rawAmount) {
        String normalized = rawAmount.toLowerCase(Locale.ROOT).replace(",", "").replace(" ", "");

        if (normalized.isEmpty()) {
            return Optional.empty();
        }

        char lastChar = normalized.charAt(normalized.length() - 1);
        BigDecimal multiplier = suffixMultiplier(lastChar);
        String numberPart = multiplier.equals(BigDecimal.ONE)
                ? normalized
                : normalized.substring(0, normalized.length() - 1);

        if (numberPart.isEmpty()) {
            return Optional.empty();
        }

        try {
            BigDecimal baseAmount = new BigDecimal(numberPart);
            BigDecimal doubledUnits = baseAmount.multiply(multiplier).multiply(BigDecimal.valueOf(2));
            return Optional.of(formatCompact(doubledUnits));
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    private static BigDecimal suffixMultiplier(char suffix) {
        return switch (suffix) {
            case 'k' -> BigDecimal.valueOf(1_000L);
            case 'm' -> BigDecimal.valueOf(1_000_000L);
            case 'b' -> BigDecimal.valueOf(1_000_000_000L);
            case 't' -> BigDecimal.valueOf(1_000_000_000_000L);
            default -> BigDecimal.ONE;
        };
    }

    private static String formatCompact(BigDecimal units) {
        BigDecimal abs = units.abs();

        if (abs.compareTo(BigDecimal.valueOf(1_000_000_000_000L)) >= 0) {
            return formatWithSuffix(units, BigDecimal.valueOf(1_000_000_000_000L), "t");
        }

        if (abs.compareTo(BigDecimal.valueOf(1_000_000_000L)) >= 0) {
            return formatWithSuffix(units, BigDecimal.valueOf(1_000_000_000L), "b");
        }

        if (abs.compareTo(BigDecimal.valueOf(1_000_000L)) >= 0) {
            return formatWithSuffix(units, BigDecimal.valueOf(1_000_000L), "m");
        }

        if (abs.compareTo(BigDecimal.valueOf(1_000L)) >= 0) {
            return formatWithSuffix(units, BigDecimal.valueOf(1_000L), "k");
        }

        return trimNumber(units);
    }

    private static String formatWithSuffix(BigDecimal units, BigDecimal divisor, String suffix) {
        BigDecimal value = units.divide(divisor, 6, RoundingMode.DOWN);
        return trimNumber(value) + suffix;
    }

    private static String trimNumber(BigDecimal value) {
        BigDecimal trimmed = value.stripTrailingZeros();
        return trimmed.scale() < 0 ? trimmed.setScale(0).toPlainString() : trimmed.toPlainString();
    }

    record Suggestion(String command) {
    }
}
