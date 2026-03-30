package com.taptap.TapTapSend.models;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CheckBalanceOutput {
    private BigDecimal balance;
}
