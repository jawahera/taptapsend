package com.taptap.TapTapSend.controller;

import com.taptap.TapTapSend.models.*;
import com.taptap.TapTapSend.services.TapTapSendService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;

import java.util.Date;

@RestController
@RequestMapping("/taptapsend")
//@Profile("mobile")
public class TaptapSendController{
    private static final Logger LOGGER = LoggerFactory.getLogger(TaptapSendController.class);

    private static final String API_KEY ="1Gooaot_mnb8TlAOTyp8Dw8vdvFvdQtsbZwlbU5kSIk";

    @Autowired
    private TapTapSendService tapTapSendService;

@RequestMapping(value = "/cashin/start-order", method = RequestMethod.POST)
public ExternalTransferOutPut startOrderForTapTapSendCashIn(@RequestBody TapTapSendInput tapTapSendInput, HttpServletRequest request) throws Exception {
    LOGGER.info("URL = /taptapsend/cashin/start-order, RequestMethod = POST, Body= {}", tapTapSendInput.toString());
    return tapTapSendService.startOrderForTapTapSendCashIn(tapTapSendInput);
}

    @PostMapping("/webhooks/kashy")
    public ResponseEntity<String> handleCallback(@RequestBody KashyInput kashyInput) {

        TapTapSend tapTapSend = new TapTapSend();
        tapTapSend.setTransfer_code(kashyInput.getVoucherCode());
        tapTapSend.setDelivery_date(Date.from(kashyInput.getConsumedAt().toInstant()));

        try {
            tapTapSendService.callBack(tapTapSend);
        } catch (Exception e) {
            LOGGER.info(e.getMessage());
            throw new RuntimeException(e);
        }

        return ResponseEntity.ok("Callback sent successfully");
    }

    @RequestMapping(value = "/cashin/check-status", method = RequestMethod.POST)
    public TapTapSendCheckStatusOutput checkStatus(@RequestBody TapTapSendCheckStatusInput tapTapSendCheckStatusInput, HttpServletRequest request) {
        LOGGER.info("URL = /taptapsend/cashin/check-status, RequestMethod = POST, Body= {}", tapTapSendCheckStatusInput.getCheck_code());
        return tapTapSendService.checkStatus(tapTapSendCheckStatusInput);
    }

    @RequestMapping(value = "/cashin/cancel", method = RequestMethod.POST)
    public TapTapSendCancelOutput cancelOrder(@RequestBody TapTapSendCancelInput tapTapSendCancelInput, HttpServletRequest request) throws Exception {
        LOGGER.info("URL = /taptapsend/cashin/cancel, RequestMethod = POST, Body= {}", tapTapSendCancelInput.getTransfer_code());
        return tapTapSendService.cancelOrder(tapTapSendCancelInput.getTransfer_code());
    }

    @RequestMapping(value = "/cashin/check-balance", method = RequestMethod.POST)
    public CheckBalanceOutput checkBalance(@RequestBody CheckBalanceInput checkBalanceInput, HttpServletRequest request) throws Exception {
        LOGGER.info("URL = /taptapsend/cashin/check-balance, RequestMethod = POST, Body= {}", checkBalanceInput.toString());
        return tapTapSendService.checkBalance(checkBalanceInput);
    }
}
