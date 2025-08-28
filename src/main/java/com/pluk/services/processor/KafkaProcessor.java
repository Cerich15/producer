package com.pluk.services.processor;


import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import com.mashape.unirest.http.HttpResponse;
import com.pluk.services.config.AS400Config;
import com.pluk.services.config.KafkaProducerConfig;
import com.pluk.services.config.KafkaServerConfig;
import com.pluk.services.config.RedisConfig;
import com.pluk.services.model.ClaimRequestModel;
import com.pluk.services.model.ClaimResponseModel;
import com.pluk.services.model.RedisModel;
import com.pluk.services.util.HttpUtility;
import com.pluk.services.util.StringUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by c68431 on 3/11/2019.
 */
@Service
public class KafkaProcessor implements IKafkaProcessor {
    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProcessor.class);

    private KafkaProducerConfig kafkaProducerConfig;

    private IDataQueueProcessor dataQueueProcessor;
    private KafkaServerConfig kafkaConfig;
    private AS400Config as400Config;
    private StringUtility stringUtility;
    private HttpUtility serviceInvoker;
    private RedisConfig redisConfig;
    private Gson gson;

    @Autowired
    public KafkaProcessor(IDataQueueProcessor dataQueueProcessor, KafkaServerConfig kafkaConfig, AS400Config as400Config, StringUtility
            stringUtility, RedisConfig redisConfig, HttpUtility serviceInvoker, KafkaProducerConfig kafkaProducerConfig){

        this.kafkaProducerConfig = kafkaProducerConfig;
        this.dataQueueProcessor = dataQueueProcessor;
        this.kafkaConfig = kafkaConfig;
        this.as400Config = as400Config;
        this.stringUtility = stringUtility;
        this.redisConfig = redisConfig;
        this.serviceInvoker = serviceInvoker;
        this.gson = new Gson();
    }

    private static final Map<String , Object> HEADERSJSON =  Collections.unmodifiableMap(new HashMap<String, Object>() {{
        put("Content-Type", "application/json");
        put("cache-control", "no-cache");
    }});

    @Override
//    @KafkaListener(topics = "${DEFAULT.TOPIC:LA_DQ_INTEG_TOPIC}", groupId = "${KAFKA.GROUP.ID:LA_DQ_INTEG_TOPICS2}")
    public void consumerDQM(String message)  {

        RedisModel redisModel = new RedisModel();

        Map<String, Object> respMsg = new HashMap<String, Object>();

        Map<String,Object> jsonObject;
        Map<String,Object> jsonObjectData;
        try {
            jsonObject = this.gson.fromJson(message, Map.class);
            
            jsonObjectData = (Map<String, Object>) jsonObject.get("data");

            String taskId = jsonObject.get("taskId").toString();
            String accountingPeriod = "";

            String laUserId = jsonObjectData.get("laUserId").toString();
            String user = laUserId + stringUtility.SpaceFiller(10 - laUserId.length());
            String userTaskId = user + taskId;
            String serviceSource = redisConfig.getRedisSetSource();

            // change to info
            Map<String, Object> oneLinerLogs = new HashMap<String, Object>();
            oneLinerLogs.put("payloadId:", jsonObject.get("payloadId"));
            oneLinerLogs.put("taskId:", jsonObject.get("taskId"));
            oneLinerLogs.put("action:", jsonObjectData.get("action"));
            oneLinerLogs.put("laMethod:", jsonObjectData.get("laMethod"));
            oneLinerLogs.put("laUserId:", jsonObjectData.get("laUserId"));
            oneLinerLogs.put("LA unique Key:", userTaskId);
            oneLinerLogs.put("serviceSource:", serviceSource);

            LOGGER.info("------consumerDQM Service request: " + oneLinerLogs);
            LOGGER.debug("------consumerDQM Service request: " + jsonObject);

            ZoneId z = ZoneId.of("Asia/Manila");
            LocalDate today = LocalDate.now( z );
            Integer currentYear = today.getYear();
            Integer currentMonth = today.getMonthValue();
            if(as400Config.getAS400AUSMQAccountingPeriod().equals("00000")) {
                accountingPeriod = currentYear.toString() + stringUtility.addLeadingZero(currentMonth.toString(), 2);
            } else {
                accountingPeriod = as400Config.getAS400AUSMQAccountingPeriod();
            }

            //write on Redis
            LOGGER.debug("as400Config.getRequestDataQueue()" + as400Config.getRequestDataQueue());

            jsonObject.put("serviceSource", serviceSource);

            // ADD DATA TO REDIS
            respMsg.put("key",taskId);
            respMsg.put("expirationInMins", Integer.parseInt(redisConfig.getExpirationInMins()));
            respMsg.put("value", jsonObject);
            HttpResponse<String> httpResponse = serviceInvoker.HttpPost(redisConfig.getRedisSetUrl(), HEADERSJSON, gson.toJson(respMsg));
            // redisModel = gson.fromJson(httpResponse.getBody(), RedisModel.class);
            String responseBody = httpResponse.getBody();
            try {
                // Attempt to parse the response body as JSON
                JsonElement jsonElement = JsonParser.parseString(responseBody);
                
                if (jsonElement.isJsonObject()) {
                    // If the parsed element is a JSON object
                    redisModel = gson.fromJson(responseBody, RedisModel.class);
                } else {
                    // Handle the case where the response doesn't contain a JSON object
                    LOGGER.info("The response does not contain a valid JSON object.");
                }
            } catch (JsonSyntaxException e) {
                // Handle JSON parsing exceptions
                LOGGER.info("Error parsing JSON from the response.{}", e.getMessage());
            }

            // Push to DQ after model added to Redis
            dataQueueProcessor.requestQueuePush(as400Config.getRequestDataQueue(),"00000000" + jsonObjectData.get("laUserId") + stringUtility.SpaceFiller(20 - jsonObjectData.get("laUserId").toString().length()) + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + jsonObjectData.get("laMethod") + stringUtility.SpaceFiller(10 - jsonObjectData.get("laMethod").toString().length()) + "320001YIRN0YY                                       SESSION   0004000001          210E" + accountingPeriod + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + ((Map<String,Object>)jsonObjectData.get("result")).get("data").toString(), (userTaskId + stringUtility.SpaceFiller(50 - userTaskId.length())));

            redisModel.setReturnMessage("Success");
            redisModel.setReturnCode(0);
            redisModel.setReturnVal(taskId);

            LOGGER.info("success produce to LA: {}", redisModel);

        } catch (Exception ex){

            redisModel.setReturnMessage("Error in Life Asia");
            LOGGER.error("A Exception DQ error occurred : {}", ex.getMessage());
            LOGGER.info("An error occured in PRDC: {}", message);

            throw ex;
        }

    }

    @Override
    public void produce(String topic, Object message) {
        try {
            Gson gson = new Gson();
            kafkaProducerConfig.kafkaTemplate().send(topic, gson.toJson(message));

        }catch (Exception e) {
            LOGGER.error("Produce failed: {}", String.valueOf(e));
        }
    }

    @Override
    public void produceError(Exception exception, String message) {
        int status = 400;
        boolean isSuccess = false;
        String runStatus = "ERROR";
        try {
            ClaimRequestModel request = this.gson.fromJson(message, ClaimRequestModel.class);
            if (stringUtility.isEmpty(request.getPayloadId())) {
                throw new Exception("Missing payloadId");
            }
            ClaimResponseModel response = new ClaimResponseModel(
                    status,
                    isSuccess,
                    exception.getMessage(),
                    ClaimResponseModel.Result.builder()
                            .payloadId(request.getPayloadId())
                            .applicationName(request.getApplicationName())
                            .description(request.getDescription())
                            .output(ClaimResponseModel.Result.Output.builder()
                                    .payloadId(request.getPayloadId())
                                    .data(new ClaimResponseModel.Result.Output.OutputData(isSuccess, runStatus, null))
                                    .build())
                            .build()
            );
            this.produce(kafkaConfig.getClaimsResponseTopic(), response);
        } catch (Exception e) {
            LOGGER.error("Unable to produce error message to {}: {}", kafkaConfig.getClaimsResponseTopic(), e.getMessage());
        }
    }
}

// package com.pluk.services.processor;


// import com.google.gson.Gson;
// import com.google.gson.JsonElement;
// import com.google.gson.JsonParser;
// import com.google.gson.JsonSyntaxException;

// import com.mashape.unirest.http.HttpResponse;
// import com.pluk.services.builder.IMessageBuilder;
// import com.pluk.services.config.AS400Config;
// import com.pluk.services.config.KafkaProducerConfig;
// import com.pluk.services.config.KafkaServerConfig;
// import com.pluk.services.config.RedisConfig;
// import com.pluk.services.model.RedisModel;
// import com.pluk.services.util.HttpUtility;
// import com.pluk.services.util.IAPIServiceInvoker;
// import com.pluk.services.util.StringUtility;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.kafka.annotation.KafkaListener;
// import org.springframework.stereotype.Service;

// import java.nio.charset.StandardCharsets;
// import java.time.LocalDate;
// import java.time.ZoneId;
// import java.util.Base64;
// import java.util.Collections;
// import java.util.HashMap;
// import java.util.Map;


// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RestController;

// import com.pluk.services.util.DecryptUtil;
// import com.pluk.services.config.EncryptionConfig;

// @Service
// public class KafkaProcessor implements IKafkaProcessor {
//     private static final Map<String, Object> HEADERS = Collections.unmodifiableMap(new HashMap<String, Object>() {{
//         put("content-type", "application/json");
//         put("cache-control", "no-cache");
//     }});

//     // private static final java.util.logging.Logger LOGGER = LoggerFactory.getLogger(KafkaProcessor.class);
//     // private static final java.util.logging.Logger LOGGER = LoggerFactory.getLogger(KafkaProcessor.class);
//     private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProcessor.class);
    
//     private KafkaProducerConfig kafkaProducerConfig;

//     private IDataQueueProcessor dataQueueProcessor;
//     private KafkaServerConfig kafkaConfig;
//     private AS400Config as400Config;
//     private StringUtility stringUtility;
//     private IMessageBuilder messageBuilder;
//     private HttpUtility serviceInvoker;
//     private RedisConfig redisConfig;
//     private DecryptUtil decrypt;
//     private EncryptionConfig encryptionConfig;
    

//     @Autowired
//     public KafkaProcessor(IDataQueueProcessor dataQueueProcessor, KafkaServerConfig kafkaConfig, AS400Config as400Config, StringUtility
//             stringUtility, RedisConfig redisConfig, HttpUtility serviceInvoker, KafkaProducerConfig kafkaProducerConfig, 
//             DecryptUtil decrypt, EncryptionConfig encryptionConfig){

//         this.kafkaProducerConfig = kafkaProducerConfig;
//         this.dataQueueProcessor = dataQueueProcessor;
//         this.kafkaConfig = kafkaConfig;
//         this.as400Config = as400Config;
//         this.stringUtility = stringUtility;
//         this.redisConfig = redisConfig;
//         this.serviceInvoker = serviceInvoker;
//         this.decrypt = decrypt;
//         this.encryptionConfig = encryptionConfig;
//     }

//     private static final Map<String , Object> HEADERSJSON =  Collections.unmodifiableMap(new HashMap<String, Object>() {{
//         put("content-type", "application/json");
//         put("cache-control", "no-cache");
//     }});
//     // 

//     @Override
// //    @KafkaListener(topics = "${DEFAULT.TOPIC:LA_DQ_INTEG_TOPIC}", groupId = "${KAFKA.GROUP.ID:LA_DQ_INTEG_TOPICS2}")
//     public void consumerDQM(String message)  {
//         // ENCRYPTION CODE HERE
//         String kek = encryptionConfig.getKEK();
//         String edek = encryptionConfig.getEDEK();
//         LOGGER.debug("------KEK: " + kek);
//         LOGGER.debug("------EDEK: " + edek);
//         String decryptedEDEK = decrypt.decryptText(kek, edek);
//         LOGGER.debug("decryptedEDEK: " + decryptedEDEK);

//         String messageEnc = String.valueOf(message);
//         messageEnc = messageEnc.replace("\"", "");
//         LOGGER.debug("messageEnc: " + messageEnc);

//         String decryptResult = decrypt.decryptText(decryptedEDEK, messageEnc);
//         LOGGER.debug("------decryptResult: " + decryptResult);
//         LOGGER.info("--Message decrypting successful!");

//         // END
//         RedisModel redisModel = new RedisModel();

//         Map<String, Object> respMsg = new HashMap<String, Object>();

//         Map<String,Object> transformedData = new HashMap<>();
//         Map<String,Object> jsonObject =  new HashMap<>();
//         Map<String,Object> jsonObjectData =  new HashMap<>();
//         try {
//             Gson gson = new Gson();
//             jsonObject = gson.fromJson(decryptResult, Map.class);
            
//             jsonObjectData = (Map<String, Object>) jsonObject.get("data");

//             String taskId = jsonObject.get("taskId").toString();
//             String accountingPeriod = "";

//             String laUserId = jsonObjectData.get("laUserId").toString();
//             String user = laUserId + stringUtility.SpaceFiller(10 - laUserId.length());
//             String userTaskId = user + taskId;
//             String serviceSource = redisConfig.getRedisSetSource();

//             // change to info
//             Map<String, Object> oneLinerLogs = new HashMap<String, Object>();
//             oneLinerLogs.put("payloadId:", jsonObject.get("payloadId"));
//             oneLinerLogs.put("taskId:", jsonObject.get("taskId"));
//             oneLinerLogs.put("action:", jsonObjectData.get("action"));
//             oneLinerLogs.put("laMethod:", jsonObjectData.get("laMethod"));
//             oneLinerLogs.put("laUserId:", jsonObjectData.get("laUserId"));
//             oneLinerLogs.put("LA unique Key:", userTaskId);
//             oneLinerLogs.put("serviceSource:", serviceSource);

//             LOGGER.info("------consumerDQM Service request: " + oneLinerLogs);
//             LOGGER.debug("------consumerDQM Service request: " + jsonObject);

//             ZoneId z = ZoneId.of("Asia/Manila");
//             LocalDate today = LocalDate.now( z );
//             Integer currentYear = today.getYear();
//             Integer currentMonth = today.getMonthValue();
//             if(as400Config.getAS400AUSMQAccountingPeriod().equals("00000")) {
//                 accountingPeriod = currentYear.toString() + stringUtility.addLeadingZero(currentMonth.toString(), 2);
//             } else {
//                 accountingPeriod = as400Config.getAS400AUSMQAccountingPeriod();
//             }
//             try {
//                 //write on Redis
//                 LOGGER.debug("as400Config.getRequestDataQueue()" + as400Config.getRequestDataQueue());
            
//                 jsonObject.put("serviceSource", serviceSource);
            
//                 // ADD DATA TO REDIS
//                 respMsg.put("key",taskId);
//                 respMsg.put("expirationInMins", Integer.parseInt(redisConfig.getExpirationInMins()));
//                 respMsg.put("value", jsonObject);
            
//                 HttpResponse<String> httpResponse = serviceInvoker.HttpPost(redisConfig.getRedisSetUrl(), HEADERSJSON, gson.toJson(respMsg));
//                 String responseBody = httpResponse.getBody();
//                 // Attempt to parse the response body as JSON
//                 JsonElement jsonElement = JsonParser.parseString(responseBody);
                
//                 if (jsonElement.isJsonObject()) {
//                     // If the parsed element is a JSON object
//                     redisModel = gson.fromJson(responseBody, RedisModel.class);
//                 } else {
//                     // Handle the case where the response doesn't contain a JSON object
//                     LOGGER.info("The response does not contain a valid JSON object.");
//                 }
//             } catch (Exception e) {
//                 // Handle exceptions related to Redis operation
//                 e.printStackTrace();
//                 LOGGER.error("Error during Redis operation: " + e);
//             } finally {
//                 redisModel.setReturnMessage("Success");
//                 redisModel.setReturnCode(0);
//                 redisModel.setReturnVal(taskId);
//             }
            
//             try {
//                 // Write data to LA
//                 dataQueueProcessor.requestQueuePush(as400Config.getRequestDataQueue(),"00000000" + jsonObjectData.get("laUserId") + stringUtility.SpaceFiller(20 - jsonObjectData.get("laUserId").toString().length()) + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + jsonObjectData.get("laMethod") + stringUtility.SpaceFiller(10 - jsonObjectData.get("laMethod").toString().length()) + "320001YIRN0YY                                       SESSION   0004000001          210E" + accountingPeriod + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + ((Map<String,Object>)jsonObjectData.get("result")).get("data").toString(), (userTaskId + stringUtility.SpaceFiller(50 - userTaskId.length())));
//                 // LOGGER.info("--Message sent to LA!");
//             } catch (Exception e) {
//                 // Handle exceptions related to LA operation
//                 e.printStackTrace();
//                 LOGGER.error("Error during LA operation: " + e);
//             } 
//         } catch (Exception ex){

//             Map<String, Object> errorResult = new HashMap<String, Object>();
//             errorResult.put("errorCode", ex.hashCode());
//             errorResult.put("errorMessage", "A Exception DQ error occurred : " + ex);

//             redisModel.setReturnMessage("Error in Life Asia");
//             LOGGER.error("A Exception DQ error occurred : " + ex);
//             LOGGER.info("An error occured in PRDC: " + message);
//         } finally {
//             LOGGER.info("success produce to LA: "+ redisModel );
//         }

//     }

//     @Override
//     public void produce(String topic, Object message) {
//         try {
//             Gson gson = new Gson();
//             kafkaProducerConfig.kafkaTemplate().send(topic, gson.toJson(message));

//         }catch (Exception e) {
//             LOGGER.error("" + e);
//         }


//     }
// }
