package com.gabriele.object_detection_api.dto;

public record ImageResponse(
    String name,
    long size,
    int width,
    int height,
    int faces
) {}