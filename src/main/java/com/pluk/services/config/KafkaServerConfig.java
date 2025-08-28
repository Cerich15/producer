package com.pluk.services.config;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class KafkaServerConfig {

    @Value("${COM.PLUK.PRUONE.KAFKA.BROKER:kafka.phlife-dev-az1-pluk-workflow-common.svc.cluster.local}")
    private String kafkaBroker;

    @Value("${COM.PLUK.PRUONE.KAFKA.BROKER.PORT:9092}")
    private String kafkaBrokerPort;

    @Value("${COM.PLUK.PRUONE.KAFKA.KEY:null}")
    private String kafkaKey;

    @Value("${COM.PLUK.PRUONE.KAFKA.ATTRIBUTES:0}")
    private String kafkaAttributes;

    @Value("${COM.PLUK.PRUONE.KAFKA.TIMESTAMP:null}")
    private String kafkaTimestamp;

    @Value("${COM.PLUK.PRUONE.KAFKA.SESSION.TIMEOUT:180000}")
    private String kafkaSessionTimeout;

    @Value("${CLAIMS.EVENT.RESPONSE.TOPIC:CLAIMS_EVENT_RESPONSE_TOPIC}")
    private String claimsResponseTopic;

    public String getBootstrapAddress() {
        return kafkaBroker + ":" + kafkaBrokerPort;
    }

}
