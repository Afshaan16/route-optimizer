package com.routeoptimizer.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

public class RouteDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RouteResponse {
        private Long id;
        private String name;
        private String origin;
        private String destination;
        private double[] originCoords;
        private double[] destCoords;
        private List<double[]> waypoints;
        private String status;
        private Integer riskScore;
        private String distance;
        private String estimatedTime;
        private String mode;
        private List<String> avoids;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatRequest {
        private List<Message> messages;
        private String sessionId;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Message {
            private String role;
            private String content;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatResponse {
        private String reply;
        private String model;
        private long responseTimeMs;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConflictZoneResponse {
        private Long id;
        private String name;
        private Double lat;
        private Double lng;
        private String severity;
        private Integer radius;
    }
}
