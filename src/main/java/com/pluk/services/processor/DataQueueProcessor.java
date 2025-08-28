package com.pluk.services.processor;

import com.ibm.as400.access.*;
import com.pluk.services.config.AS400InstanceConfig;
import com.pluk.services.util.IDataQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class DataQueueProcessor implements IDataQueueProcessor{

    private static final Logger LOGGER = LoggerFactory.getLogger(DataQueueProcessor.class);

    private AS400InstanceConfig as400Instance;
    private IDataQueue dataqueue;

    @Autowired
    DataQueueProcessor(AS400InstanceConfig as400Instance, IDataQueue dataqueue){
        this.as400Instance = as400Instance;
        this.dataqueue = dataqueue;
    }

    public void requestQueuePush(String dQueue, String message, String key) {

        AS400 as400 = as400Instance.getAS400Instance();
        KeyedDataQueue dataQueue = as400Instance.getKeyedDataQueueInstance(as400, dQueue);
        dataqueue.PushMessage(dataQueue, key, message);
        as400.disconnectAllServices();
    }

    public String responseQueueConsume(String GUID, String dQueue) throws InterruptedException, IOException, IllegalObjectTypeException, ObjectDoesNotExistException, ErrorCompletingRequestException, AS400SecurityException { // GUID payloadId

        AS400 as400 = as400Instance.getAS400Instance();
        KeyedDataQueue keyedDataQueue = as400Instance.getKeyedDataQueueInstance(as400, dQueue);
        String responseMessage = dataqueue.Consume(keyedDataQueue, GUID);
        as400.disconnectAllServices();
        return responseMessage;

    }

}
