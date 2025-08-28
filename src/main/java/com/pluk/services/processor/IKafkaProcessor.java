package com.pluk.services.processor;


public interface IKafkaProcessor {

    void consumerDQM(String message);

    void produce(String topic, Object message);

    void produceError(Exception exception, String message);
}
