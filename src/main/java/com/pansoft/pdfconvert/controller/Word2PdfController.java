package com.pansoft.pdfconvert.controller;

import com.pansoft.pdfconvert.service.WpsConvertService;
import com.pansoft.pdfconvert.util.WpsConverter;
import java.io.OutputStream;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/convert"})
public class Word2PdfController {
   @Autowired
   private WpsConvertService wpsConvertService;

   public Word2PdfController() {
   }

   @PostMapping({"/convert-pdf"})
   public void convert(@RequestParam("file") MultipartFile file, HttpServletResponse response) {
      try {
         byte[] pdfBytes = this.wpsConvertService.convertDocxToPdf(file);
         response.setContentType("application/pdf");
         response.setHeader("Content-Disposition", "attachment; filename=result.pdf");

         try (OutputStream os = response.getOutputStream()) {
            os.write(pdfBytes);
            os.flush();
         }
      } catch (Exception e) {
         response.setStatus(500);
         e.printStackTrace();
      }

   }

   @PostMapping({"/convert-test"})
   public void convertTest(@RequestParam("src") String arcPath, @RequestParam("tgt") String tgtPath) {
      try {
         WpsConverter.convertWordToPdf(arcPath, tgtPath);
      } catch (Exception e) {
         throw new RuntimeException("出错了:" + e);
      }
   }
}
