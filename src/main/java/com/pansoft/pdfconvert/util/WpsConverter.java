package com.pansoft.pdfconvert.util;

import com.jacob.activeX.ActiveXComponent;
import com.jacob.com.Dispatch;
import com.jacob.com.Variant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WpsConverter {
    private static final Logger log = LoggerFactory.getLogger(WpsConverter.class);

    static {
        JacobLibraryLoader.loadJacobLibrary();
    }

    private WpsConverter() {
    }

    public static void convertWordToPdf(String inputPath, String outputPath) {
        ActiveXComponent wpsApp = null;
        Dispatch doc = null;
        try {
            log.info("Starting WPS conversion process.");
            wpsApp = new ActiveXComponent("Kwps.Application");
            wpsApp.setProperty("Visible", new Variant(false));
            Dispatch documents = wpsApp.getProperty("Documents").toDispatch();
            doc = Dispatch.call(documents, "Open", inputPath).toDispatch();
            Dispatch.call(doc, "ExportAsFixedFormat", outputPath, 17);
            log.info("WPS conversion finished.");
        } catch (Exception e) {
            log.error("Failed to convert file with WPS.", e);
            throw new RuntimeException("Failed to convert file with WPS: " + e.getMessage(), e);
        } finally {
            if (doc != null) {
                Dispatch.call(doc, "Close", false);
            }
            if (wpsApp != null) {
                wpsApp.invoke("Quit");
                wpsApp.safeRelease();
            }
        }
    }
}
