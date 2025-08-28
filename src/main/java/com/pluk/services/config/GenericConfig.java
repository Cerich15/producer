package com.pluk.services.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/**
 * Created by c89149 on 10/20/2018.
 */

@Data
@Configuration
@EnableConfigurationProperties
@ConfigurationProperties
public class GenericConfig {

    private String[] origins;
    private Map<String, Object> clientRoles;
    private List<String> actions;
    private List<String> processes;
    private Map<String, Object> requestData;
    private Map<String, Object> requestLength;
    private List<String> lartenqConvertion;
    private List<String> fixedRequestLength;
    private List<String> arrayOfStringParameter;
    private List<String> arrayOfObjectParamater;
    private List<String> flsurinqMoneyConvertion;
    private List<String> flsurinqDateConvertion;
    private List<String> prsurinqMoneyConvertion;
    private List<String> prsurinqDateConvertion;
    private List<String> prsurvalMoneyConvertion;
    private List<String> prsurvalDateConvertion;
    private List<String> colffinqMoneyConvertion;
    private List<String> colffinqDateConvertion;
    private List<String> pdfpwInqMoneyConvertion;
    private List<String> pdfpwInqDateConvertion;
    private List<String> moneyConvertion;
    private List<String> dateConvertion;
    private Map<String, Object> errorMessage;
    private List<String> unformattedMoneyList;

}
