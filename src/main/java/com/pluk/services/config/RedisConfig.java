package com.pluk.services.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;


@Data
@Component
public class RedisConfig {

    @Value("${EXPIRATION.IN.MINS:5}")
    private String ExpirationInMins;

    @Value("${com.pluk.services.REDIS.SET.URL:https://redis-redis-claims-az1.aks-lb1-phlife-uat-az1-ntibul.pru.intranet.asia/setKeyValue}")
    private String RedisSetUrl;

    @Value("${com.pluk.services.REDIS.SET.SOURCE:GL}")
    private String RedisSetSource;

//    @Value("${com.pluk.services.REDIS.GET.URL:http://redis.aks-lb1-phlife-uat-az1-ntibul.pru.intranet.asia/getKeyValue}")
//    private String RedisGetUrl;
// test
}

