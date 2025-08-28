package com.pluk.services.builder;

import java.util.ArrayList;

/**
 * Created by c89149 on 9/10/2018.
 */
public interface IMessageBuilder {
    public String BuildMessageRequest(String guid, String action, ArrayList<String> requestData, String laUserId);
    public String BuildMessageResponse(String responseMessage);

}
