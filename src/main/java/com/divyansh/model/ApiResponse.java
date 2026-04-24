package com.divyansh.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponse {
    public String regNo;
    public String setId;
    public int pollIndex;
    public List<Event> events;
}