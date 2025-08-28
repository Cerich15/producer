package com.pluk.services.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ClaimResponseModel {
    private Integer status;
    private Boolean isSuccess;
    private String message;
    private Result result;

    @Data
    @Builder
    public static class Result {
        private String _id;
        private String payloadId;
        private Integer __v;
        private String applicationName;
        private String description;
        private Output output;
        private String taskId;
        private Date createdAt;
        private Date updatedAt;

        @Data
        @Builder
        public static class Output {
            private String taskId;
            private String webhookURL;
            private String payloadId;
            private String action;
            private String variableName;
            private OutputData data;

            @Data
            @AllArgsConstructor
            public static class OutputData {
                private Boolean isSuccess;
                private String runStatus;
                private String uuid;
            }
        }
    }
}
