package com.underworld.services;

import java.util.Map;

public interface ApiCallback {
    void onSuccess(Map<String, Object> response);
    void onError(Exception error);
}
