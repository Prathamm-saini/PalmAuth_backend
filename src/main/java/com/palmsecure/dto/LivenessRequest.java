package com.palmsecure.dto;

import java.util.List;

public class LivenessRequest {
    private List<Frame> frames;
    private boolean requireGesture;

    public List<Frame> getFrames() { return frames; }
    public void setFrames(List<Frame> frames) { this.frames = frames; }

    public boolean isRequireGesture() { return requireGesture; }
    public void setRequireGesture(boolean requireGesture) { this.requireGesture = requireGesture; }

    public static class Frame {
        private List<List<Double>> landmarks;  // 21 points, each [x, y]
        private double timestamp_ms;

        public List<List<Double>> getLandmarks() { return landmarks; }
        public void setLandmarks(List<List<Double>> landmarks) { this.landmarks = landmarks; }

        public double getTimestamp_ms() { return timestamp_ms; }
        public void setTimestamp_ms(double timestamp_ms) { this.timestamp_ms = timestamp_ms; }
    }
}
