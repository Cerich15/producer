package com.pluk.services.config;


import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by 351380 on 9/16/2019.
 */
@Service
public class KafkaProducerConfig {
    @Autowired
    KafkaServerConfig kafkaServerConfig;


    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServerConfig.getBootstrapAddress());
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

}
// package com.pluk.services.config;

// import org.apache.kafka.clients.producer.ProducerConfig;
// import org.apache.kafka.common.config.SaslConfigs;
// import org.apache.kafka.common.serialization.StringSerializer;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.kafka.core.DefaultKafkaProducerFactory;
// import org.springframework.kafka.core.KafkaTemplate;
// import org.springframework.kafka.core.ProducerFactory;
// import org.springframework.stereotype.Service;

// import java.util.HashMap;
// import java.util.Map;

// @Service
// public class KafkaProducerConfig {
//     @Autowired
//     KafkaServerConfig kafkaServerConfig;

//     public ProducerFactory<String, String> producerFactory() {

//         Map<String, Object> configProps = new HashMap<>();
//         configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServerConfig.getBootstrapAddress());
//         configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//         configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//         configProps.put("security.protocol", "SASL_SSL");
//         configProps.put(SaslConfigs.SASL_MECHANISM, "PLAIN");
//         configProps.put(SaslConfigs.SASL_JAAS_CONFIG,
//                 String.format(
//                         "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
//                         kafkaServerConfig.getConfluentKafkaApiKey(), kafkaServerConfig.getConfluentKafkaApiSecret()
//                 )
//         );
//         return new DefaultKafkaProducerFactory<>(configProps);
//     }

//     public KafkaTemplate<String, String> kafkaTemplate() {
//         return new KafkaTemplate<>(producerFactory());
//     }
// }
