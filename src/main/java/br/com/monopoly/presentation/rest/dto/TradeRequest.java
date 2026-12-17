package br.com.monopoly.presentation.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record TradeRequest(
        String proposerId,
        String recipientId,
        List<String> offeredPropertyIds,
        List<String> requestedPropertyIds,
        BigDecimal offeredCash,
        BigDecimal requestedCash,
        boolean acceptedByRecipient
) {
}
