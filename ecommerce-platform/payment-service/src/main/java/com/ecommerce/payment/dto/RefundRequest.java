package com.ecommerce.payment.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO for refund request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Reason is required")
    @Size(max = 255, message = "Reason must be less than 255 characters")
    private String reason;

    private String reasonCode;
    private String notes;
    private String requestedBy;
}
