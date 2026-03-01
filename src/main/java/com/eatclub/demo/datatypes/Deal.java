package com.eatclub.demo.datatypes;

import lombok.Data;

/** Represents a deal offered by a restaurant, as parsed from the challenge data source. */
@Data
public class Deal {
    private String objectId;
    private String discount;
    private String dineIn;
    private String lightning;
    private String open;
    private String close;
    private String start;
    private String end;
    private String qtyLeft;
}
