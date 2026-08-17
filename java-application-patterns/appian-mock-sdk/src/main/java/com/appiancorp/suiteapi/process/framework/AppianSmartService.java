package com.appiancorp.suiteapi.process.framework;

import java.util.logging.Logger;

public abstract class AppianSmartService implements SmartService {
    protected final Logger log = Logger.getLogger(this.getClass().getName());

    public AppianSmartService() {}
}
