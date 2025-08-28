package com.pluk.services;

import com.pluk.services.processor.IKafkaProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * Created by c89149 on 9/10/2018.
 */
@SuppressWarnings("unused")
// @ComponentScan({"com.pluk.services.*"})
@ComponentScan("com.pluk.services")
@SpringBootApplication
public class Boot {

//    public static void main(String[] args) {
//        ApplicationContext context = SpringApplication.run(Boot.class, args);
//    }

    private static final Logger LOGGER = LoggerFactory.getLogger(Boot.class);

    @Autowired
    private IKafkaProcessor iKafkaProcessor;

    public static void main(String[] args) {
        SpringApplication.run(Boot.class, args);
    }
//
    @KafkaListener(topics = "${COM.PLUK.NOVUS.CompleteTaskTopic:LA_DQ_INTEG_TOPIC_SERVICES_CLAIMS}", groupId = "LA_DQ_INTEG_TOPICS2")
    public void completeTaskLister(String message) {
        try {
            LOGGER.debug("--- CompleteTaskTopic CONSUMING ---" + message);
            if (message != null) {
                iKafkaProcessor.consumerDQM(message);
            } else {
                LOGGER.error("Received null message");
            }
        } catch (Exception e) {
            LOGGER.error("Error processing message: ", e);
            iKafkaProcessor.produceError(e, message);
        }
    }


}


// package com.pluk.services;

// import com.pluk.services.processor.IKafkaProcessor;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.context.ApplicationContext;
// import org.springframework.context.annotation.ComponentScan;
// import org.springframework.kafka.annotation.KafkaListener;

// /**
//  * Created by c89149 on 9/10/2018.
//  */
// @ComponentScan({"com.pluk.services.*"})
// @SpringBootApplication
// public class Boot {

// //    public static void main(String[] args) {
// //        ApplicationContext context = SpringApplication.run(Boot.class, args);
// //    }

//     private static final Logger LOGGER = LoggerFactory.getLogger(Boot.class);

//     @Autowired
//     private IKafkaProcessor iKafkaProcessor;

//     public static void main(String[] args) {
//         SpringApplication.run(Boot.class, args);
//     }
// //
//         @KafkaListener(topics = "${COM.PLUK.NOVUS.CompleteTaskTopic:LA_DQ_INTEG_TOPIC}", groupId = "LA_DQ_INTEG_TOPICS2")
//         public void completeTaskLister(String message) {
//         try {
//             LOGGER.debug("--- CompleteTaskTopic CONSUMING ---" + message);
//             iKafkaProcessor.consumerDQM(message);


//         }catch (Exception e){
//             LOGGER.error("--- CompleteTaskTopic CONSUMING ---");
//         }
//     }


// }
