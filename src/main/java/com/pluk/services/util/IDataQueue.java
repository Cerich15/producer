package com.pluk.services.util;

import com.ibm.as400.access.DataQueue;
import com.ibm.as400.access.KeyedDataQueue;

/**
 * Created by c89149 on 9/10/2018.
 */
public interface IDataQueue {

    String Consume(KeyedDataQueue keyedDataQueue, String GUID);

    void PushMessage(KeyedDataQueue keyedDataQueue, String key, String message);

//    void PushMessage(DataQueue dataQueue, String message);

}
