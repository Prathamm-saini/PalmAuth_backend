package com.palmsecure.dto;

public class LivenessResponse {
    private boolean is_live;
    private double motion_score;
    private double gesture_score;
    private int frames_analyzed;
    private String reason;

    public LivenessResponse() {}

    public LivenessResponse(boolean is_live, double motion_score, double gesture_score,
                            int frames_analyzed, String reason) {
        this.is_live = is_live;
        this.motion_score = motion_score;
        this.gesture_score = gesture_score;
        this.frames_analyzed = frames_analyzed;
        this.reason = reason;
    }

    public boolean isIs_live() { return is_live; }
    public void setIs_live(boolean is_live) { this.is_live = is_live; }

    public double getMotion_score() { return motion_score; }
    public void setMotion_score(double motion_score) { this.motion_score = motion_score; }

    public double getGesture_score() { return gesture_score; }
    public void setGesture_score(double gesture_score) { this.gesture_score = gesture_score; }

    public int getFrames_analyzed() { return frames_analyzed; }
    public void setFrames_analyzed(int frames_analyzed) { this.frames_analyzed = frames_analyzed; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
