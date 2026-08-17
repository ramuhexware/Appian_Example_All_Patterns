package com.appiancorp.suiteapi.process.framework;

import com.appiancorp.suiteapi.process.exceptions.SmartServiceException;

public interface SmartService {
    void run() throws SmartServiceException;
}
