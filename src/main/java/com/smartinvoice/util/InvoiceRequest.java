package com.smartinvoice.util;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceRequest {
    private Long productId;
    private Integer quantity;
}
