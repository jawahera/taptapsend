package com.taptap.TapTapSend.services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.taptap.TapTapSend.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class TapTapSendService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TapTapSendService.class);

    private static final String API_KEY = "69b021440b461f3227169dff:lK68MzIqIykTcc7Z0LTgYn5q1Mh9ypCe";
    private static final String BASE_URL = "https://api.kashy.tn/api/v1/taptapsend";
    /*private static final String API_KEY = "69a6ba24f954b8985e1c0bd5:RdFDNJiSpKfI6AuCawHbEeniRHyUg1Lm";
    private static final String BASE_URL = "https://api-dev.kashy.tn/api/v1/taptapsend";

*/

    public ExternalTransferOutPut startOrderForTapTapSendCashIn(TapTapSendInput tapTapSendInput) throws Exception {

        KashyTransferInput  kashyTransferInput = new KashyTransferInput();
        kashyTransferInput.setAmount((new BigDecimal(tapTapSendInput.getAmount())).multiply(BigDecimal.valueOf(1000)));
        kashyTransferInput.setReceiverFirstName(tapTapSendInput.getDest_firstnam());
        kashyTransferInput.setReceiverLastName(tapTapSendInput.getDest_lastname());
        kashyTransferInput.setReceiverPhone(tapTapSendInput.getDest_tel());
        kashyTransferInput.setSenderFirstName(tapTapSendInput.getEm_firstname());
        kashyTransferInput.setSenderLastName(tapTapSendInput.getEm_lastname());
        kashyTransferInput.setSenderCountry(tapTapSendInput.getEm_pays());
        kashyTransferInput.setReferenceId(tapTapSendInput.getCheck_code());
        kashyTransferInput.setReceiverCin(tapTapSendInput.getEm_num_id());
        //kashyTransferInput.setReceiverBirthDate(tapTapSendInput.getDest_birth());
        kashyTransferInput.setSenderIdType(tapTapSendInput.getEm_type_id());
        kashyTransferInput.setSenderIdNumber(String.valueOf(tapTapSendInput.getEm_num_id()));
        LOGGER.info("kashyTransferInput={}", kashyTransferInput.toString());


        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", API_KEY);

        HttpEntity<KashyTransferInput> entity = new HttpEntity<>(kashyTransferInput,headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                BASE_URL + "/transfer",
                HttpMethod.POST,
                entity,
                JsonNode.class
        );

        JsonNode body = response.getBody();

        String code = body.path("voucher").path("code").asText();

        ExternalTransferOutPut result = new ExternalTransferOutPut();
        result.setTransfer_code(code);
        return result;
    }


    /*public void callBack(TapTapSend tapTapSend) {
        LOGGER.info("Start callback for tap tap send code {}", tapTapSend.getTransfer_code());

        try {
            RestTemplate rt = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<TapTapSend> request = new HttpEntity<>(tapTapSend, headers);

            ResponseEntity<Void> response = rt.postForEntity(
                    "https://3.213.197.211:7003/api/swared/notify",
                    request,
                    Void.class
            );

            LOGGER.info("End callback for tap tap send code {} and response status {}",
                    tapTapSend.getTransfer_code(),
                    response.getStatusCode());
        } catch (Exception e) {
            LOGGER.error("Callback failed for tap tap send code {}: {}", tapTapSend.getTransfer_code(), e.getMessage(), e);
        }
    }*/

    public void callBack(TapTapSend tapTapSend) throws Exception {
        LOGGER.info("Start callback for tap tap send code {}", tapTapSend.getTransfer_code());

        try {
            RestTemplate rt = new RestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<TapTapSend> request = new HttpEntity<>(tapTapSend, headers);

            ResponseEntity<Void> response = rt.postForEntity(
                    "https://3.213.197.211:7003/api/swared/notify",
                    request,
                    Void.class
            );

            LOGGER.info("End callback for tap tap send code {} and response status {}",
                    tapTapSend.getTransfer_code(),
                    response.getStatusCode());

        } catch (Exception e) {
            LOGGER.error("Callback failed for tap tap send code {}", tapTapSend.getTransfer_code(), e);
            throw e;
        }
    }

public TapTapSendCheckStatusOutput checkStatus( TapTapSendCheckStatusInput input){
    LOGGER.info("Start to check status tap tap send with check code {}", input.getCheck_code());
    RestTemplate restTemplate = new RestTemplate();
    String url = BASE_URL + "/status/"+input.getCheck_code();
    HttpHeaders headers = new HttpHeaders();
    headers.set("X-API-KEY", API_KEY);
    headers.setAccept(List.of(MediaType.APPLICATION_JSON));

    HttpEntity<Void> request = new HttpEntity<>(headers);
    TapTapSendCheckStatusOutput tapTapSendCheckStatusOutput = new TapTapSendCheckStatusOutput();
    try {
        ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                Map.class
        );

        //if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
        tapTapSendCheckStatusOutput.setTransfer_code(response.getBody().get("code").toString());
        LOGGER.info("Tap tap send exist with code {}", tapTapSendCheckStatusOutput.getTransfer_code());
        String status = (String) response.getBody().get("status");
        switch (status) {
            case "pending": {
                tapTapSendCheckStatusOutput.setStatus(1);
                break;
            }
            case "credited": {
                tapTapSendCheckStatusOutput.setStatus(2);
                break;
            }
            case "canceled": {
                tapTapSendCheckStatusOutput.setStatus(3);
                break;
            }
        }
        return tapTapSendCheckStatusOutput;
        //  } else {
    }catch (HttpClientErrorException e) {
        if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
            LOGGER.info("Tap tap send not found with check code {}", input.getCheck_code());
            tapTapSendCheckStatusOutput.setStatus(0);
            return tapTapSendCheckStatusOutput;
        } else {
            throw new RuntimeException("HTTP error: " + e.getStatusCode());
        }
    }
    }


public TapTapSendCancelOutput cancelOrder(String transfer_code) {
    LOGGER.info("Cancel TapTapSend transfer_code={}", transfer_code);

    RestTemplate restTemplate = new RestTemplate();

    HttpHeaders headers = new HttpHeaders();
    headers.set("X-API-KEY", API_KEY);

    HttpEntity<Void> entity = new HttpEntity<>(headers);

    ResponseEntity<JsonNode> response = restTemplate.exchange(
            BASE_URL + "/cancel/"+transfer_code,
            HttpMethod.POST,
            entity,
            JsonNode.class
    );

    JsonNode body = response.getBody();
    TapTapSendCancelOutput result = new TapTapSendCancelOutput();

    result.setTransactionId(body.path("voucher").path("code").asText());
    String status = body.path("voucher").path("status").asText();
    if(status.equals("credited")){
        result.setStatus(1);
    }
    else if(status.equals("canceled")){
        result.setStatus(2);
    }
    return result;


}
     public CheckBalanceOutput checkBalance(CheckBalanceInput checkBalanceInput){

            LOGGER.info("Start to check Balance tap tap send ");
            RestTemplate restTemplate = new RestTemplate();
            String url = BASE_URL + "/balance";
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-KEY", API_KEY);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));

            HttpEntity<Void> request = new HttpEntity<>(headers);
            CheckBalanceOutput checkBalanceOutput= new CheckBalanceOutput();
            try {
                ResponseEntity<Map> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        request,
                        Map.class
                );

                Object balanceObj = response.getBody().get("balance");

                if (balanceObj != null) {
                    BigDecimal balance = new BigDecimal(balanceObj.toString())
                            .divide(BigDecimal.valueOf(1000));

                    checkBalanceOutput.setBalance(balance);
                }

                return checkBalanceOutput;
            }catch (HttpClientErrorException e) {

                    throw new RuntimeException("HTTP error: " + e.getStatusCode());
                }
        }


}
