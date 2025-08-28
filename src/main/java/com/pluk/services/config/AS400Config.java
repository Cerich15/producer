package com.pluk.services.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Created by c89149 on 9/10/2018.
 */

@Data
@Component
public class AS400Config {

    @Autowired
    private HashicorpVaultService vaultService;

    @Value("${COM.PLUK.SERVICES.AS400.SERVER:10.133.115.160}")//
    private String AS400Server;

    @Value("${COM.PLUK.SERVICES.AS400.USER.NAME:PRUSPS}")//
    private String AS400UserName;

    @Value("${COM.PLUK.SERVICES.AS400.USER.PASSWORD:password}")//
    private String AS400UserPassword;

    @Value("${COM.PLUK.SERVICES.AS400.SERVER.AUS.MQ.ACCOUNTING.PERIOD:202105}")
    private String AS400AUSMQAccountingPeriod;

    @Value("${COM.PLUK.SERVICES.AS400.RESPONSE.DATA.QUEUE:/QSYS.LIB/QGPL.LIB/DQRSPDTAQ.DTAQ}")
    private String ResponseDataQueue;

    @Value("${COM.PLUK.SERVICES.AS400.REQUEST.DATA.QUEUE:/QSYS.LIB/QGPL.LIB/DQRQSDTAQ.DTAQ}")
    private String RequestDataQueue;

    @Value("${COM.PLUK.SERVICES.AS400.SECRET.PATH:dqm}")
    private String secretPath;

    @PostConstruct
    public void updateValues() {
        AS400UserName = vaultService.getSecretValue(secretPath, "COM_PLUK_SERVICES_AS400_USER_NAME");
        AS400UserPassword = vaultService.getSecretValue(secretPath, "COM_PLUK_SERVICES_AS400_USER_PASSWORD");
    }
}
