package com.pluk.services.builder;

import com.pluk.services.config.AS400Config;
import com.pluk.services.config.GenericConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Created by c89149 on 9/10/2018.
 */
@Component
public class MessageBuilder implements IMessageBuilder {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageBuilder.class);

    @Autowired
    private AS400Config as400Config;

    @Autowired
    private GenericConfig genericConfig;

    @Override
    public String BuildMessageRequest(String guid, String action, ArrayList<String> requestData, String laUserId) {

        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
        Date date = new Date();
        String delimiter = "\t";
        int fillGUIDLength = this.LengthBuilder(50, guid.length()),
            fillActionLength = this.LengthBuilder(10, action.length()),
            fillUsernameLength = this.LengthBuilder(10, laUserId.trim().length());

        String request = "";
        for(int i = 0; i < requestData.size(); i++) {
            if (i == (requestData.size() - 1)) request += requestData.get(i);
            else request += requestData.get(i) + delimiter;
        }

        String message = guid + this.SpaceFiller(fillGUIDLength) + delimiter + action.toUpperCase() + this.SpaceFiller(fillActionLength) + delimiter + laUserId.trim() + this.SpaceFiller(fillUsernameLength) + delimiter + request;
        LOGGER.info("Message build completed.");

        return message;
    }

    @Override
    public String BuildMessageResponse(String responseMessage) {
        String status = responseMessage.substring(73, 74).trim();
        String action = "";
        Map<String, Object> errorModel = this.genericConfig.getErrorMessage();
        if (status.equals("0")) action = errorModel.get(responseMessage.substring(51, 61).trim()).toString();
        else action = responseMessage.substring(51, 61).trim();
        return action + this.SpaceFiller(10 - action.length()) + "\t"+ responseMessage;
    }

    public String SpaceFiller(int fillSpaceLength) {

        String spacefill = IntStream.range(0, fillSpaceLength).mapToObj(i -> " ").collect(Collectors.joining(""));
        return spacefill;
    }

    public Integer LengthBuilder(int maxLength, int actualLength){
        int length;

        length = maxLength - actualLength;
        return length;
    }

}
