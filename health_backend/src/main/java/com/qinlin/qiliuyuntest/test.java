package com.qinlin.qiliuyuntest;
import com.google.gson.Gson;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;

public class test {
public static void main(String[] args) {
    Configuration cfg =  new Configuration(Region.region2());
    cfg.resumableUploadAPIVersion = Configuration.ResumableUploadAPIVersion.V2;// 指定分片上传版本
//...其他参数参考类注释
    UploadManager uploadManager = new UploadManager(cfg);
//...生成上传凭证，然后准备上传
    String accessKey = System.getenv("QINIU_ACCESS_KEY");
    String secretKey = System.getenv("QINIU_SECRET_KEY");
    if (accessKey == null || secretKey == null) {
        throw new RuntimeException("请设置环境变量 QINIU_ACCESS_KEY 和 QINIU_SECRET_KEY");
    }
    String bucket = "qinlin1";
    String localFilePath = "C:\\\\path\\\\to\\\\your\\\\image.jpg";
//默认不指定key的情况下，以文件内容的hash值作为文件名
    String key = null;
    Auth auth = Auth.create(accessKey, secretKey);
    String upToken = auth.uploadToken(bucket);
    try {
        Response response = uploadManager.put(localFilePath, key, upToken);
        //解析上传成功的结果
        DefaultPutRet putRet = new Gson().fromJson(response.bodyString(), DefaultPutRet.class);
        System.out.println(putRet.key);
        System.out.println(putRet.hash);
    } catch (QiniuException ex) {
        ex.printStackTrace();
        if (ex.response != null) {
            System.err.println(ex.response);
            try {
                String body = ex.response.toString();
                System.err.println(body);
            } catch (Exception ignored) {
            }
        }
    }

}
}