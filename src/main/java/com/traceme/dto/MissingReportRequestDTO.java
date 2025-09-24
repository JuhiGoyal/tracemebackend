package com.traceme.dto;

import lombok.Data;

@Data
public class MissingReportRequestDTO {
    private String name;
    private Integer ageMin;
    private Integer ageMax;
    private String gender;
    private String photoUrl;
    private String location; // lat,lng
}
