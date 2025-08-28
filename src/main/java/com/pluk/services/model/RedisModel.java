package com.pluk.services.model;

import lombok.Data;

@Data
public class RedisModel {

    private Integer returnCode;
    private String returnMessage;
    private String returnVal;
}
