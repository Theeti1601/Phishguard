package com.example.phishguard;

public class CheckResponse {
    public String url;
    public boolean is_phishing;
    public double confidence;

    public boolean isPhishing() {
        return is_phishing;
    }

    public double getConfidence() {
        return confidence;
    }
}
