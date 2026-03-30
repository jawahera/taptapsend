package com.taptap.TapTapSend.models;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TapTapSend {
    private String transfer_code;
    private Date delivery_date;
}
