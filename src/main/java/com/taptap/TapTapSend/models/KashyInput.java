package com.taptap.TapTapSend.models;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;

@Getter
@Setter
@ToString
public class KashyInput {
    private String voucherCode;
    private String status;
    private OffsetDateTime consumedAt;
    private Consumer consumedBy;
    private String referenceId;

    @Getter
    @Setter
    @ToString
    public class Consumer {

        private String firstName;
        private String lastName;
        private String phone;
    }
    }
