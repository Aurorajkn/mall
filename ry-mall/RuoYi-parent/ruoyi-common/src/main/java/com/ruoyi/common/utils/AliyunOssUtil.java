package com.ruoyi.common.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.UUID;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class AliyunOssUtil {

    @Value("${alioss.endpoint}")
    private String endpoint;

    @Value("${alioss.access-key-id}")
    private String accessKeyId;

    @Value("${alioss.access-key-secret}")
    private String accessKeySecret;

    @Value("${alioss.bucket-name}")
    private String bucketName;

    private String urlPrefix;
    
    @PostConstruct
    public void init() {
        this.urlPrefix = "https://" + bucketName + "." + endpoint + "/";
    }

    /**
     * 上传文件并返回完整的 URL
     */
    public String upload(MultipartFile file) {
        return upload(file, "mall-product");
    }
    
    /**
     * 上传文件并返回完整的 URL
     * @param file 文件
     * @param businessDir 业务目录，例如：mall-product
     * @return 完整的文件URL
     */
    public String upload(MultipartFile file, String businessDir) {
        if (file == null || file.getSize() <= 0) {
            return null;
        }
        
        // 1. 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        
        // 2. 构建最终路径：业务目录/原始文件名
        String fileName = businessDir + "/" + originalFilename;

        OSS ossClient = null;
        try {
            // 2. 创建 OSS 实例
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            InputStream inputStream = file.getInputStream();
            
            // 3. 上传
            ossClient.putObject(bucketName, fileName, inputStream);
            
            // 4. 返回完整访问路径
            return urlPrefix + fileName;
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}