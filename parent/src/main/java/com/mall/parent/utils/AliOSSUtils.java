package com.mall.parent.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 阿里云 OSS 工具类
 */
@Component
public class AliOSSUtils {

    @Value("${alioss.endpoint}")
    private String endpoint;

    @Value("${alioss.access-key-id}")
    private String accessKeyId;

    @Value("${alioss.access-key-secret}")
    private String accessKeySecret;

    @Value("${alioss.bucket-name}")
    private String bucketName;

    /**
     * 上传文件到阿里云 OSS
     * @param file 要上传的文件
     * @return 文件的访问 URL
     */
    public String upload(MultipartFile file) throws IOException {
        // 创建 OSS 客户端
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

        try {
            // 获取文件输入流
            InputStream inputStream = file.getInputStream();

            // 生成唯一的文件名
            String originalFilename = file.getOriginalFilename();
            String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));

            // 上传文件到指定目录
            String objectName = "avatar/" + fileName;

            // 上传文件
            ossClient.putObject(bucketName, objectName, inputStream);

            // 生成文件的访问 URL
            String url = "https://" + bucketName + "." + endpoint + "/" + objectName;

            return url;
        } finally {
            // 关闭 OSS 客户端
            ossClient.shutdown();
        }
    }
}
