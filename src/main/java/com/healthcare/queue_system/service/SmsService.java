package com.healthcare.queue_system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

@Service
public class SmsService {

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.phone.number}")
    private String fromNumber;

    public void sendSms(String toNumber, String message) {
        try {
            Twilio.init(accountSid, authToken);
            Message.creator(
                new PhoneNumber(toNumber),
                new PhoneNumber(fromNumber),
                message
            ).create();
            System.out.println("SMS sent successfully to: " + toNumber);
        } catch (Exception e) {
            System.out.println("SMS failed: " + e.getMessage());
        }
    }
}