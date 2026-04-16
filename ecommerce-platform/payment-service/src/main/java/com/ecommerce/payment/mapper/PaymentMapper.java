package com.ecommerce.payment.mapper;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.Refund;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.dto.RefundResponse;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Payment entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentResponse toResponse(Payment payment);

    List<PaymentResponse> toResponseList(List<Payment> payments);

    RefundResponse toRefundResponse(Refund refund);

    List<RefundResponse> toRefundResponseList(List<Refund> refunds);
}
