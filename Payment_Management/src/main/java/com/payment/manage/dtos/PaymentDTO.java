package com.payment.manage.dtos;

import com.payment.manage.enums.PaymentStatus;
import lombok.Data;

@Data
public class PaymentDTO {

    private Long id;

    private Long orderId;
    private PaymentStatus status;
}
