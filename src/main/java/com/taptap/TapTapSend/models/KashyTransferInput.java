package com.taptap.TapTapSend.models;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class KashyTransferInput {
     BigDecimal amount;
     String receiverFirstName;
     String receiverLastName;
     String receiverPhone;
     String senderFirstName;
     String senderLastName;
     String senderCountry;
     String referenceId;
     String receiverCin;
     String receiverBirthDate;
     String senderIdType;
     String senderIdNumber;


}
