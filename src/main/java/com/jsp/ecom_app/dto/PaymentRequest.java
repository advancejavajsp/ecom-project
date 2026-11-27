package com.jsp.ecom_app.dto;

import com.jsp.ecom_app.entity.PaymentType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    private String payment_Status;
    private PaymentType type;
}
