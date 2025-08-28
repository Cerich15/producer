package com.pluk.services.processor;

import com.ibm.as400.access.AS400SecurityException;
import com.ibm.as400.access.ErrorCompletingRequestException;
import com.ibm.as400.access.IllegalObjectTypeException;
import com.ibm.as400.access.ObjectDoesNotExistException;

import java.io.IOException;

public interface IDataQueueProcessor {

   void requestQueuePush( String dQueue, String message, String key);
   String responseQueueConsume(String GUID, String dQueue) throws InterruptedException, IOException, IllegalObjectTypeException, ObjectDoesNotExistException, ErrorCompletingRequestException, AS400SecurityException;
}
