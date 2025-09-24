package com.traceme.dto;

import lombok.Data;

@Data
public class SightingReportRequestDTO {
    private String traitsJson;
    private String photoUrl;
    private String location; // lat,lng
}
