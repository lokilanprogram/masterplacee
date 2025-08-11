package ru.master.service.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayoutWebhookDto {
    private String event;
    private PayoutObject object;

    @Data
    public static class PayoutObject {
        private String id;
        private String status;
        private String description;
        private BigDecimal amount;
        @JsonProperty("payout_destination")
        private PayoutDestination payoutDestination;
    }

    @Data
    public static class PayoutDestination {
        private String type;
        private BankCard bankCard;
    }

    @Data
    public static class BankCard {
        @JsonProperty("last4")
        private String last4;
        @JsonProperty("first6")
        private String first6;
    }
}