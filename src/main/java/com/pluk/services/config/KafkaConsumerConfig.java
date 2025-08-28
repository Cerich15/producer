package com.pluk.services.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.HashMap;
import java.util.Map;


@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Autowired
    KafkaServerConfig kafkaServerConfig;

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                kafkaServerConfig.getBootstrapAddress());
        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "LA_DQ_INTEG_TOPICS2");
        props.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        props.put(
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                true);
        props.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        props.put(
                ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG,
                kafkaServerConfig.getKafkaSessionTimeout());
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory
                = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

}

// package com.pluk.services.config;

// import org.apache.kafka.clients.consumer.ConsumerConfig;
// import org.apache.kafka.common.config.SaslConfigs;
// import org.apache.kafka.common.serialization.StringDeserializer;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.kafka.annotation.EnableKafka;
// import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
// import org.springframework.kafka.core.ConsumerFactory;
// import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

// import java.util.HashMap;
// import java.util.Map;

// @EnableKafka
// @Configuration
// public class KafkaConsumerConfig {

//     @Autowired
//     KafkaServerConfig kafkaServerConfig;

//     @Bean
//     public ConsumerFactory<String, String> consumerFactory() {
 

//         Map<String, Object> props = new HashMap<>();
//         props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServerConfig.getBootstrapAddress());
//         props.put(ConsumerConfig.GROUP_ID_CONFIG, "LA_DQ_INTEG_TOPICS2");
//         props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//         props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
//         props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
//         props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, kafkaServerConfig.getKafkaSessionTimeout());
//         props.put("security.protocol", "SASL_SSL");
//         props.put(SaslConfigs.SASL_MECHANISM, "PLAIN");
//         props.put(SaslConfigs.SASL_JAAS_CONFIG, String.format(
//                 "org.apache.kafka.common.security.plain.PlainLoginModule required username=\"%s\" password=\"%s\";",
//                 kafkaServerConfig.getConfluentKafkaApiKey(), kafkaServerConfig.getConfluentKafkaApiSecret()
//         ));
//         return new DefaultKafkaConsumerFactory<>(props);
        
//     }

//     @Bean
//     public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory() {
//         ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
//         factory.setConsumerFactory(consumerFactory());
//         factory.setConcurrency(10);
//         return factory;
//     }
// }
