package br.com.monopoly.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TradeOffer {

    private final Player proposer;
    private final Player recipient;
    private final List<Property> offeredProperties;
    private final List<Property> requestedProperties;
    private final BigDecimal offeredCash;
    private final BigDecimal requestedCash;
    private final boolean acceptedByRecipient;

    private TradeOffer(Builder builder) {
        this.proposer = builder.proposer;
        this.recipient = builder.recipient;
        this.offeredProperties = Collections.unmodifiableList(new ArrayList<>(builder.offeredProperties));
        this.requestedProperties = Collections.unmodifiableList(new ArrayList<>(builder.requestedProperties));
        this.offeredCash = builder.offeredCash;
        this.requestedCash = builder.requestedCash;
        this.acceptedByRecipient = builder.acceptedByRecipient;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Player getProposer() {
        return proposer;
    }

    public Player getRecipient() {
        return recipient;
    }

    public List<Property> getOfferedProperties() {
        return offeredProperties;
    }

    public List<Property> getRequestedProperties() {
        return requestedProperties;
    }

    public BigDecimal getOfferedCash() {
        return offeredCash;
    }

    public BigDecimal getRequestedCash() {
        return requestedCash;
    }

    public boolean isAcceptedByRecipient() {
        return acceptedByRecipient;
    }

    public static class Builder {
        private Player proposer;
        private Player recipient;
        private List<Property> offeredProperties = new ArrayList<>();
        private List<Property> requestedProperties = new ArrayList<>();
        private BigDecimal offeredCash = BigDecimal.ZERO;
        private BigDecimal requestedCash = BigDecimal.ZERO;
        private boolean acceptedByRecipient = false;

        public Builder proposer(Player proposer) {
            this.proposer = proposer;
            return this;
        }

        public Builder recipient(Player recipient) {
            this.recipient = recipient;
            return this;
        }

        public Builder offeredProperties(List<Property> offeredProperties) {
            this.offeredProperties = offeredProperties != null ? offeredProperties : new ArrayList<>();
            return this;
        }

        public Builder requestedProperties(List<Property> requestedProperties) {
            this.requestedProperties = requestedProperties != null ? requestedProperties : new ArrayList<>();
            return this;
        }

        public Builder offeredCash(BigDecimal offeredCash) {
            this.offeredCash = offeredCash != null ? offeredCash : BigDecimal.ZERO;
            return this;
        }

        public Builder requestedCash(BigDecimal requestedCash) {
            this.requestedCash = requestedCash != null ? requestedCash : BigDecimal.ZERO;
            return this;
        }

        public Builder acceptedByRecipient(boolean acceptedByRecipient) {
            this.acceptedByRecipient = acceptedByRecipient;
            return this;
        }

        public TradeOffer build() {
            return new TradeOffer(this);
        }
    }
}
