package com.eatclub.demo.datatypes;

import java.util.List;

import lombok.Data;

/** Represents a restaurant and its associated deals, as parsed from the challenge data source. */
@Data
public class Restaurant {
    private String objectId;
    private String name;
    private String address1;
    private String suburb;
    private List<String> cuisines;
    private String imageLink;
    private String open;
    private String close;
    private List<Deal> deals;
}
