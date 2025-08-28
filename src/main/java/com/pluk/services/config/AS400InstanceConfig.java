package com.pluk.services.config;

import com.ibm.as400.access.AS400;
import com.ibm.as400.access.DataQueue;
import com.ibm.as400.access.KeyedDataQueue;
import com.pluk.services.config.AS400Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Created by c89149 on 9/10/2018.
 */
@Service
public class AS400InstanceConfig {

    @Autowired
    private AS400Config as400Config;

    @Bean
    public AS400 getAS400Instance() {

        AS400 as400 =  new AS400(as400Config.getAS400Server(),as400Config.getAS400UserName(), as400Config.getAS400UserPassword());
        return as400;
    }


    public DataQueue getDataQueueInstance(AS400 as400Instance, String queue) {

        DataQueue dataQueue = new DataQueue(as400Instance, queue);
        return  dataQueue;
    }


    public KeyedDataQueue getKeyedDataQueueInstance(AS400 as400Instance, String queue) {

        KeyedDataQueue keyedDataQueue = new KeyedDataQueue(as400Instance, queue);
        return  keyedDataQueue;
    }
}
