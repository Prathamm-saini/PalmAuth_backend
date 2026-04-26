package com.palmsecure.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "enrolled_users")
public class EnrolledUserEntity {

    @Id
    @Column(name = "user_id", nullable = false, unique = true)
    private String userId;

    @Column(name = "bio_hash", nullable = false)
    private String bioHash;

    // Storing the features as JSON string
    @Lob
    @Column(name = "features_json", columnDefinition = "LONGTEXT")
    private String featuresJson;

    public EnrolledUserEntity() {}

    public EnrolledUserEntity(String userId, String bioHash, String featuresJson) {
        this.userId = userId;
        this.bioHash = bioHash;
        this.featuresJson = featuresJson;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getBioHash() {
        return bioHash;
    }

    public void setBioHash(String bioHash) {
        this.bioHash = bioHash;
    }

    public String getFeaturesJson() {
        return featuresJson;
    }

    public void setFeaturesJson(String featuresJson) {
        this.featuresJson = featuresJson;
    }
}
