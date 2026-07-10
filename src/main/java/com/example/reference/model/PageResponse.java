package com.example.reference.model;

import java.util.List;
import java.util.Map;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        Map<String, Link> _links
) {}
