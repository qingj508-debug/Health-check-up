package com.qinlin.utils;
import com.google.gson.Gson;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;
public class QiniuUtils {
    // 七牛云密钥 — 从环境变量读取，保护敏感信息不上传Git
    public static String accessKey = env("QINIU_ACCESS_KEY");
    public static String secretKey = env("QINIU_SECRET_KEY");
    public static String bucket = env("QINIU_BUCKET", "qinlin1");

    private static String env(String key) {
        String v = System.getenv(key);
        if (v == null) throw new RuntimeException("请设置环境变量 " + key);
        return v;
    }
    private static String env(String key, String defaultVal) {
        String v = System.getenv(key);
        return v != null ? v : defaultVal;
    }
    /* 测试入口（仅调试用，路径为示例）
    public static void main(String[] args) {
        String testFile = "C:\\\\path\\\\to\\\\your\\\\image.jpg";
        QiniuUtils.upload2Qiniu(testFile, "test.jpg");
    }
    */
    public static void upload2Qiniu(String filePath,String fileName){
//构造一个带指定 Region 对象的配置类
        Configuration cfg = new Configuration(Region.region2());
        UploadManager uploadManager = new UploadManager(cfg);
        Auth auth = Auth.create(accessKey, secretKey);
        String upToken = auth.uploadToken(bucket);
        try {
            Response response = uploadManager.put(filePath, fileName,
                    upToken);
//解析上传成功的结果
            DefaultPutRet putRet =
                    new Gson().fromJson(response.bodyString(),
                            DefaultPutRet.class);
        } catch (QiniuException ex) {
            Response r = ex.response;
            try {
                System.err.println(r.bodyString());
            } catch (QiniuException ex2) {
//ignore
            }
        }
    }
    //上传文件
    public static void upload2Qiniu(byte[] bytes, String fileName){
//构造一个带指定Zone对象的配置类
        Configuration cfg = new Configuration(Region.region2());
//...其他参数参考类注释
        UploadManager uploadManager = new UploadManager(cfg);
//默认不指定key的情况下，以文件内容的hash值作为文件名
        String key = fileName;
        Auth auth = Auth.create(accessKey, secretKey);
        String upToken = auth.uploadToken(bucket);
        try {
            Response response = uploadManager.put(bytes, key, upToken);
//解析上传成功的结果
            DefaultPutRet putRet =
                    new Gson().fromJson(response.bodyString(),
                            DefaultPutRet.class);
            System.out.println(putRet.key);
            System.out.println(putRet.hash);
        } catch (QiniuException ex) {
            //打印失败的真实原因（网络异常时ex.response为null，不能直接toString）
            ex.printStackTrace();
            Response r = ex.response;
            if (r != null) {
                try {
                    System.err.println(r.bodyString());
                } catch (QiniuException ex2) {
//ignore
                }
            }
            //向外抛出异常，让调用方知道上传失败
            throw new RuntimeException("上传图片到七牛云失败", ex);
        }
    }
    //删除文件
    public static void deleteFileFromQiniu(String fileName){
//构造一个带指定Zone对象的配置类
        Configuration cfg = new Configuration(Region.region2());
        String key = fileName;
        Auth auth = Auth.create(accessKey, secretKey);
        BucketManager bucketManager = new BucketManager(auth, cfg);
        try {
            bucketManager.delete(bucket, key);
        } catch (QiniuException ex) {
//如果遇到异常，说明删除失败
            System.err.println(ex.code());
            System.err.println(ex.response.toString());
        }
    }
}
