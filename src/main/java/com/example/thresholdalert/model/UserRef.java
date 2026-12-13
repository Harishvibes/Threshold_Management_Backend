package com.example.thresholdalert.model;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/** Embedded user reference stored inside thresholds, monitored_values, and alerts. */
public class UserRef {

    @Field(targetType = FieldType.OBJECT_ID)
    private String userId;

    private String name;

    public UserRef() {
    }

    public UserRef(String userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
