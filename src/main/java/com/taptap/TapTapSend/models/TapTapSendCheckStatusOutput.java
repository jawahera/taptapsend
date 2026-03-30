package com.taptap.TapTapSend.models;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TapTapSendCheckStatusOutput {
    private int status;
    private String transfer_code;
}
