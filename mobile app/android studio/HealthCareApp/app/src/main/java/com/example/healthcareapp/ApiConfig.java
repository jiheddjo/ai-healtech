package com.example.healthcareapp;

public class ApiConfig {

    public static final String BASE_URL = "http://healtech.atwebpages.com/";

    public static String getApiUrl(String relativePath) {
        return BASE_URL + relativePath;
    }
}