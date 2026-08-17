package com.appian.patterns.config;

import com.appian.patterns.servlet.HRReviewServlet;
import com.appian.patterns.servlet.ITSetupServlet;
import org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServletConfig {

    // 1. IT Setup Servlet Registration
    @Bean
    public ServletRegistrationBean<ITSetupServlet> itSetupServletRegistration() {
        return new ServletRegistrationBean<>(new ITSetupServlet(), "/servlet/it-setup");
    }

    // 2. HR Review Servlet Registration
    @Bean
    public ServletRegistrationBean<HRReviewServlet> hrReviewServletRegistration() {
        return new ServletRegistrationBean<>(new HRReviewServlet(), "/servlet/hr-review");
    }

    // 3. Struts 2 Filter Registration
    @Bean
    public FilterRegistrationBean<StrutsPrepareAndExecuteFilter> strutsFilterRegistration() {
        FilterRegistrationBean<StrutsPrepareAndExecuteFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new StrutsPrepareAndExecuteFilter());
        registration.addUrlPatterns("/struts/*");
        registration.setName("struts2");
        registration.setOrder(1);
        return registration;
    }
}
