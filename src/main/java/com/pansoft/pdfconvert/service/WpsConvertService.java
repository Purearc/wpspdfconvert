package com.pansoft.pdfconvert.service;

import com.pansoft.pdfconvert.util.WpsConverter;
import java.io.File;
import java.nio.file.Files;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class WpsConvertService {
   private static final Logger log = LoggerFactory.getLogger(WpsConvertService.class);
   private String tempPath = "D:/temp/wps/";

   public WpsConvertService() {
   }

   public synchronized byte[] convertDocxToPdf(MultipartFile file) throws Exception {
      log.info("开始处理任务......");
      String uuid = UUID.randomUUID().toString();
      File dir = new File(this.tempPath);
      if (!dir.exists()) {
         dir.mkdirs();
      }

      File docxFile = new File(dir, uuid + ".docx");
      File pdfFile = new File(dir, uuid + ".pdf");

      byte[] var6;
      try {
         file.transferTo(docxFile);
         log.info("文件已保存到临时目录......");
         log.info("正在唤起wps进行格式转化......");
         WpsConverter.convertWordToPdf(docxFile.getAbsolutePath(), pdfFile.getAbsolutePath());
         log.info("格式转化已完成......");
         var6 = Files.readAllBytes(pdfFile.toPath());
      } finally {
         log.info("临时文件已删除......");
      }

      return var6;
   }
}
