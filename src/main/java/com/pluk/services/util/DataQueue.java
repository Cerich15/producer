package com.pluk.services.util;

import com.ibm.as400.access.KeyedDataQueue;
import com.ibm.as400.access.KeyedDataQueueEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;


/**
 * Created by c89149 on 9/10/2018.
 */
@Component
public class DataQueue implements IDataQueue {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataQueue.class);

    @Override
    public String Consume(KeyedDataQueue keyedDataQueue, String message) {
        try{
            return this.readDataQueue(keyedDataQueue, message);
        }catch (Exception ex){
            LOGGER.error(ex.getMessage());
        }
        return null;
    }

    @Override
    public void PushMessage(KeyedDataQueue keyedDataQueue, String key, String message) {

         String data = "";
        try {

            byte[] byteKey = key.getBytes(Charset.forName("IBM285")); //Convert GUID to bytes
            byte[] bytemessage = message.getBytes(Charset.forName("IBM285"));
            keyedDataQueue.write( byteKey, bytemessage);
            LOGGER.debug("GUID: " + message + ";");

        }catch (Exception ex){
            LOGGER.error(ex.getMessage());
        }
    }

//
//    @Override
//    public void PushMessage(com.ibm.as400.access.DataQueue dataQueue, String message) {
//
//        try {
//            byte[] byteData = message.getBytes("IBM285");
//            dataQueue.write(byteData);
//            return;
//        }catch (Exception ex){
//            LOGGER.error(ex.getMessage());
//        }
//    }

    private String readDataQueue(KeyedDataQueue keyedDataQueue, String GUID){

        String data = "";
        try {

            byte[] byteKey = GUID.getBytes(Charset.forName("IBM285")); //Convert GUID to bytes
            LOGGER.debug("GUID: " + GUID + ";");

            KeyedDataQueueEntry keyedDataQueueEntry = keyedDataQueue.read(byteKey, -1, "NE"); //Read the message in the data queue that is equal to the GUID
            if (keyedDataQueueEntry != null) {
                byte[] bytes = keyedDataQueueEntry.getData();
                data = new String(bytes, "IBM285");
                if ((data.substring(0, 50)).equals(GUID)) {
                    LOGGER.debug("Consumed is equal to GUID: " + data);
                }
                else {
                    LOGGER.debug("Consumed : " + data);
                }
            }
        }catch (Exception ex){
            LOGGER.error(ex.getMessage());
        }
        return data;
    }
}
