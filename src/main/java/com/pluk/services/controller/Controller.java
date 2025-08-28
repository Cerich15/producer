//package com.pluk.services.controller;
//
//import com.google.gson.Gson;
//import com.pluk.services.builder.IMessageBuilder;
//import com.pluk.services.config.AS400Config;
//import com.pluk.services.config.RedisConfig;
//import com.pluk.services.config.KafkaServerConfig;
//import com.pluk.services.model.RedisModel;
//import com.pluk.services.model.RequestModel;
//import com.pluk.services.model.ResponseModel;
//import com.pluk.services.processor.IDataQueueProcessor;
//import com.pluk.services.util.HttpUtility;
//import com.pluk.services.util.StringUtility;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.stereotype.Service;
//import org.springframework.web.bind.annotation.*;
//
//
//import org.json.JSONObject;
//import com.mashape.unirest.http.HttpResponse;
//import com.mashape.unirest.http.Unirest;
//
//import java.io.IOException;
//import java.time.LocalDate;
//import java.time.ZoneId;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * Created by c89149 on 9/10/2018.
// */
////@RestController
////@CrossOrigin(origins = "*", allowedHeaders = "*")
////@Service
//public class Controller {
//
//    private static final Logger LOGGER = LoggerFactory.getLogger(Controller.class);
//    private IDataQueueProcessor dataQueueProcessor;
//    private KafkaServerConfig kafkaConfig;
//    private AS400Config as400Config;
//    private StringUtility stringUtility;
//    private IMessageBuilder messageBuilder;
//    private HttpUtility serviceInvoker;
//    private RedisConfig redisConfig;
//
//    private static final Map<String , Object> HEADERSJSON =  Collections.unmodifiableMap(new HashMap<String, Object>() {{
//        put("content-type", "application/json");
//        put("cache-control", "no-cache");
//    }});
//
//
//    @Autowired
//    Controller(IDataQueueProcessor dataQueueProcessor,  KafkaServerConfig kafkaConfig, AS400Config as400Config, StringUtility stringUtility,
//               RedisConfig redisConfig, HttpUtility serviceInvoker) {
//        this.dataQueueProcessor = dataQueueProcessor;
//        this.kafkaConfig = kafkaConfig;
//        this.as400Config = as400Config;
//        this.stringUtility = stringUtility;
//        this.redisConfig = redisConfig;
//        this.serviceInvoker = serviceInvoker;
//    }
//    /*
//    * Can be replace as HTTP POST
//    *
//    *
//    * */
//
//
//    @KafkaListener(topics = "${LA.INTEG.TOPIC:LA_DQ_INTEG_TOPIC}", groupId = "${KAFKA.GROUP.ID:LA_DQ_INTEG_TOPICS2}")
//    public void consume(@RequestBody String message) {
//
////    @RequestMapping(value="/lainteg/produce", method = RequestMethod.POST, produces= MediaType.APPLICATION_JSON_VALUE)
////    public RedisModel produce(@RequestBody Map<String, Object> message) {
//
//        RedisModel redisModel = new RedisModel();
//
//        Map<String, Object> respMsg = new HashMap<String, Object>();
//
//        Map<String,Object> transformedData = new HashMap<>();
//        Map<String,Object> jsonObject =  new HashMap<>();
//        String jsonObjectData = "";
//        try {
//            Gson gson = new Gson();
//            jsonObject = gson.fromJson(message, Map.class);
//            jsonObjectData = jsonObject.get("data").toString();
//            String payloadId = jsonObject.get("payloadId").toString();
//            LOGGER.info("MQ reply" + jsonObject.get("data"));
//            String accountingPeriod = "";
//
//            ZoneId z = ZoneId.of("Asia/Manila");
//            LocalDate today = LocalDate.now( z );
//            Integer currentYear = today.getYear();
//            Integer currentMonth = today.getMonthValue();
//            if(as400Config.getAS400AUSMQAccountingPeriod().equals("00000")) {
//                accountingPeriod = currentYear.toString() + stringUtility.addLeadingZero(currentMonth.toString(), 2);
//            } else {
//                accountingPeriod = as400Config.getAS400AUSMQAccountingPeriod();
//            }
//            //write on Redis
//            LOGGER.info("as400Config.getRequestDataQueue()" + as400Config.getRequestDataQueue() );
//
//
//
//            respMsg.put("key", payloadId);
//            respMsg.put("expirationInMins", Integer.parseInt(redisConfig.getExpirationInMins()));
//            respMsg.put("value", message);
//
//
////            dataQueueProcessor.requestQueuePush(payloadId + stringUtility.SpaceFiller(50 - payloadId.length()) + jsonObject.get("laUserId") + stringUtility.SpaceFiller(20 - jsonObject.get("laUserId").toString().length()) + jsonObject.get("action") + stringUtility.SpaceFiller(10 - jsonObject.get("action").toString().length()) + jsonObject.get("laMethod") + stringUtility.SpaceFiller(10 - jsonObject.get("laMethod").toString().length()) + "320001YIRN0YY                                       SESSION   0004000001          210E" + accountingPeriod + jsonObject.get("action") + stringUtility.SpaceFiller(10 - jsonObject.get("action").toString().length()) + jsonObjectData, as400Config.getRequestDataQueue());
////            dataQueueProcessor.requestQueuePush(as400Config.getRequestDataQueue(),"00000000" + jsonObjectData.get("laUserId") + stringUtility.SpaceFiller(20 - jsonObjectData.get("laUserId").toString().length()) + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + jsonObjectData.get("laMethod") + stringUtility.SpaceFiller(10 - jsonObjectData.get("laMethod").toString().length()) + "320001YIRN0YY                                       SESSION   0004000001          210E" + accountingPeriod + jsonObjectData.get("action") + stringUtility.SpaceFiller(10 - jsonObjectData.get("action").toString().length()) + ((Map<String,Object>)jsonObjectData.get("result")).get("data").toString(), (payloadId + stringUtility.SpaceFiller(50 - payloadId.length())));
//            dataQueueProcessor.requestQueuePush(as400Config.getRequestDataQueue(),"00000000" + jsonObject.get("laUserId") + stringUtility.SpaceFiller(20 - jsonObject.get("laUserId").toString().length()) + jsonObject.get("action") + stringUtility.SpaceFiller(10 - jsonObject.get("action").toString().length()) + jsonObject.get("laMethod") + stringUtility.SpaceFiller(10 - jsonObject.get("laMethod").toString().length()) + "320001YIRN0YY                                       SESSION   0004000001          210E" + accountingPeriod + jsonObject.get("action") + stringUtility.SpaceFiller(10 - jsonObject.get("action").toString().length()) + ((Map<String,Object>)jsonObject.get("result")).get("data").toString(), (payloadId + stringUtility.SpaceFiller(50 - payloadId.length())));
//
//
//            HttpResponse<String> httpResponse = serviceInvoker.HttpPost(redisConfig.getRedisSetUrl(), HEADERSJSON, gson.toJson(respMsg));
//
//
//            redisModel = gson.fromJson(httpResponse.getBody(), RedisModel.class);
//
//            redisModel.setReturnMessage("Success");
//            redisModel.setReturnCode(0);
//            redisModel.setReturnVal(payloadId);
//
//            LOGGER.info("success produce to LA: "+ redisModel );
//
////            return redisModel;
//        } catch (Exception ex){
//
//            Map<String, Object> errorResult = new HashMap<String, Object>();
//            errorResult.put("errorCode", ex.hashCode());
//            errorResult.put("errorMessage", "A Exception DQ error occurred : " + ex);
//
//            redisModel.setReturnMessage("Error in Life Asia");
//            LOGGER.error("A Exception DQ error occurred : " + ex);
//
////            return redisModel;
//
//        }
//
//    }
//
//}
