package com.codex.donutdoublepay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class DonutDoublePayTest {
    @Test
    void doublesPlainAndSuffixedAmounts() {
        assertEquals("/pay mospodaddy 2", command("mospodaddy paid you $1."));
        assertEquals("/pay mospodaddy 488k", command("mospodaddy paid you $244k."));
        assertEquals("/pay mospodaddy 96m", command("mospodaddy paid you $48m."));
    }

    @Test
    void preservesBedrockLeadingDot() {
        assertEquals("/pay .Bedrock_User 2k", command(".Bedrock_User paid you $1k."));
    }

    private static String command(String message) {
        return DonutDoublePay.findSuggestion(message).orElseThrow().command();
    }
}
