package com.pluk.services.processor;

import com.google.gson.Gson;
import com.pluk.services.config.AS400Config;
import com.pluk.services.config.KafkaProducerConfig;
import com.pluk.services.config.KafkaServerConfig;
import com.pluk.services.config.RedisConfig;
import com.pluk.services.model.ClaimResponseModel;
import com.pluk.services.util.HttpUtility;
import com.pluk.services.util.StringUtility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KafkaProcessorTest {

    @Mock
    private KafkaProducerConfig kafkaProducerConfig;

    @Mock
    private IDataQueueProcessor dataQueueProcessor;

    @Mock
    private KafkaServerConfig kafkaConfig;

    @Mock
    private AS400Config as400Config;

    @Mock
    private StringUtility stringUtility;

    @Mock
    private HttpUtility serviceInvoker;

    @Mock
    private RedisConfig redisConfig;

    @InjectMocks
    private KafkaProcessor kafkaProcessor;

    private Gson gson = new Gson();

    @Test
    public void testProduceError() {
        // Given
        String mockTopic = "MOCK_TOPIC";
        KafkaTemplate<String, String> mockTemplate = mock(KafkaTemplate.class);
        when(kafkaProducerConfig.kafkaTemplate()).thenReturn(mockTemplate);
        when(kafkaConfig.getClaimsResponseTopic()).thenReturn(mockTopic);

        // When
        Exception exception = new Exception("something is wrong");
        String payloadId = "9b85a78c-3b87-4766-b487-1745a9d53c9j";
        String description = "Death Claim Registration";
        String applicationName = "BOCLMDTRG";
        String message = String.format(
                "{\"applicationName\":\"%s\",\"description\":\"%s\",\"payloadId\":\"%s\",\"id\":\"PLUK2934825\",\"policyNo\":\"22895955\",\"planCode\":\"P12\",\"clientNo\":\"001\",\"contractType\":\"P1\",\"lifeNo\":\"01\",\"coverageNo\":\"01\",\"riderNo\":\"01\",\"riderCode\":\"DD12\",\"reasonForClaim\":\"DENG\",\"effectiveDate\":\"20240720\",\"dateOfDeath\":\"20240720\",\"laUserId\":\"PRUSPS\"}",
                applicationName,
                description,
                payloadId
        );
        kafkaProcessor.produceError(exception, message);

        // Then
        int status = 400;
        boolean isSuccess = false;
        String runStatus = "ERROR";
        ClaimResponseModel expectedResponse = new ClaimResponseModel(
                status,
                isSuccess,
                exception.getMessage(),
                ClaimResponseModel.Result.builder()
                        .payloadId(payloadId)
                        .applicationName(applicationName)
                        .description(description)
                        .output(ClaimResponseModel.Result.Output.builder()
                                .payloadId(payloadId)
                                .data(new ClaimResponseModel.Result.Output.OutputData(isSuccess, runStatus, null))
                                .build())
                        .build());
        String expectedJson = gson.toJson(expectedResponse);
        verify(mockTemplate).send(eq(mockTopic), eq(expectedJson));
    }
}
