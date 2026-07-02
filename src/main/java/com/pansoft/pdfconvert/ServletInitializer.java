package com.pansoft.pdfconvert;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        // External Tomcat loads the war through this path.
        // It does not affect running PdfconvertApplication.main(...) in IDEA.
        return application.sources(PdfconvertApplication.class);
    }
}
