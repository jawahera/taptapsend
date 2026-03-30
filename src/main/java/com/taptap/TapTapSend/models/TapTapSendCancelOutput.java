package com.taptap.TapTapSend.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TapTapSendCancelOutput {
    private int status;
    private String transactionId;
}
