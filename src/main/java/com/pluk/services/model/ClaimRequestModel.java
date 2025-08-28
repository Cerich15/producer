package com.pluk.services.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class ClaimRequestModel {
    private String taskId;
    private String payloadId;
    private String applicationName;
    private String variableName;
    private String description;
    private String topic;
    private ClaimData data;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ClaimData {
        private String laUserId;
        private String laMethod;
        private String action;
        private String fromTopic;
        private Result result;

        @Getter
        @Setter
        @NoArgsConstructor
        public static class Result {
            private String id;
            private String template;
            private String data;
        }
    }

}
