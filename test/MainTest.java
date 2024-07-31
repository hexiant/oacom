package com.test;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.icbc.api.internal.apache.http.impl.cookie.S;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MainTest {
    /**
     * 模拟缓存服务
     */
    private static final Map<String,String> SYSTEM_CACHE = new HashMap<>();
    /**
     * ecology系统发放的授权许可证(appid)
     */
    private static final String APPID = "112";

    public static void main(String[] args) {
        MainTest test = new MainTest();

        RSA rsa = new RSA();

        //testGetoken("http://oa.jddtech.com:8090");
        String jsonparam = "{\n" +
                "\"mainData\":[\n" +
                "{\n" +
                "\"fieldname\":\"xshfxpzh\",\n" +
                "\"fieldvalue\":\"60006034\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"khbh\",\n" +
                "\"fieldvalue\":\"701004458\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"xszz\",\n" +
                "\"fieldvalue\":\"1010\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"xsz\",\n" +
                "\"fieldvalue\":\"A44\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"hzje\",\n" +
                "\"fieldvalue\":\"195.040 \"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"je\",\n" +
                "\"fieldvalue\":\"195.040\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"hb\",\n" +
                "\"fieldvalue\":\"\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"hl\",\n" +
                "\"fieldvalue\":\"1.00000 \"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"khmc\",\n" +
                "\"fieldvalue\":\"安波福电气系统有限公司芜湖分公司\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"khdm\",\n" +
                "\"fieldvalue\":\"WYL-666-10\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"ywy\",\n" +
                "\"fieldvalue\":\"邓海明\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldname\":\"zryy\",\n" +
                "\"fieldvalue\":\"23年11月份折让（172.6，阶梯单价）\"\n" +
                "}\n" +
                "],\n" +
                "\"detailData\":[\n" +
                "{\n" +
                "\"tableDbname\":\"formtable_main_239_dt1\",\n" +
                "\"workflowRequestTableRecords\":[\n" +
                "{\n" +
                "\"recordOrder\":\"0\",\n" +
                "\"workflowRequestTableFields\":[\n" +
                "{\n" +
                "\"fieldName\":\"xshfxpzdxmh\",\n" +
                "\"fieldV alue\":\"000010\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"wlbh\",\n" +
                "\"fieldValue\":\"10050320017\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"wlms\",\n" +
                "\"fieldValue\":\"裁切汽车自卷纺织管32mm/L=80mm/B K/FMVSS302/25%\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"zykhdwl\",\n" +
                "\"fieldValue\":\"35789425\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"yjbdwbsdljqrsl\",\n" +
                "\"fieldValue\":\"195.038 \"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"xsdw\",\n" +
                "\"fieldValue\":\"ST\"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"fljehbfb\",\n" +
                "\"fieldValue\":\"195.04 \"\n" +
                "},\n" +
                "{\n" +
                "\"fieldName\":\"hbm\",\n" +
                "\"fieldValue\":\" CNY\"\n" +
                "}\n" +
                "]\n" +
                "}\n" +
                "]\n" +
                "}\n" +
                "],\n" +
                "\"requestName\":\"折让销售订单\",\n" +
                "\"workflowId\":\"223\",\n" +
                "\"otherParams\":[\n" +
                "{\n" +
                "\"isnextflow\":\"1\"\n" +
                "}\n" +
                "]\n" +
                "}";
//        String data = HttpRequest
//                .get("http://oa.jddtech.com:8090/api/workflow/paService/doCreateRequest")
//                .body(jsonparam)
//                .execute().body();
//        System.out.println("testRestful()："+data);


        testRestful("http://oa.jddtech.com:8090","/api/workflow/paService/doCreateRequest",jsonparam);

    }
    /**
     * 第一步：
     *
     * 调用ecology注册接口,根据appid进行注册,将返回服务端公钥和Secret信息
     */
    public static Map<String,Object> testRegist(String address){
        //获取当前系统RSA加密的公钥
        RSA rsa = new RSA();
        String publicKey = rsa.getPublicKeyBase64();
        String privateKey = rsa.getPrivateKeyBase64();
        // 客户端RSA私钥
        SYSTEM_CACHE.put("LOCAL_PRIVATE_KEY",privateKey);
        // 客户端RSA公钥
        SYSTEM_CACHE.put("LOCAL_PUBLIC_KEY",publicKey);
        //调用ECOLOGY系统接口进行注册
        String data = HttpRequest.post(address + "/api/ec/dev/auth/regist")
                .header("appid",APPID)
                .header("cpk",publicKey)
                .timeout(2000)
                .execute().body();
        // 打印ECOLOGY响应信息
        System.out.println("testRegist()："+data);
        Map<String,Object> datas = JSONUtil.parseObj(data);
        //ECOLOGY返回的系统公钥
        SYSTEM_CACHE.put("SERVER_PUBLIC_KEY",StrUtil.nullToEmpty((String)datas.get("spk")));
        //ECOLOGY返回的系统密钥
        SYSTEM_CACHE.put("SERVER_SECRET",StrUtil.nullToEmpty((String)datas.get("secrit")));
        return datas;
    }
    /**
     * 第二步：
     *
     * 通过第一步中注册系统返回信息进行获取token信息
     */
    public static Map<String,Object> testGetoken(String address){
        // 从系统缓存或者数据库中获取ECOLOGY系统公钥和Secret信息
        String secret = SYSTEM_CACHE.get("SERVER_SECRET");
        String spk = SYSTEM_CACHE.get("SERVER_PUBLIC_KEY");
        // 如果为空,说明还未进行注册,调用注册接口进行注册认证与数据更新
        if (Objects.isNull(secret)||Objects.isNull(spk)){
            testRegist(address);
            // 重新获取最新ECOLOGY系统公钥和Secret信息
            secret = SYSTEM_CACHE.get("SERVER_SECRET");
            spk = SYSTEM_CACHE.get("SERVER_PUBLIC_KEY");
        }
        // 公钥加密,所以RSA对象私钥为null
        RSA rsa = new RSA(null,spk);
        //对秘钥进行加密传输，防止篡改数据
        String encryptSecret = rsa.encryptBase64(secret,CharsetUtil.CHARSET_UTF_8,KeyType.PublicKey);
        //调用ECOLOGY系统接口进行注册
        String data = HttpRequest.post(address+ "/api/ec/dev/auth/applytoken")
                .header("appid",APPID)
                .header("secret",encryptSecret)
                .header("time","3600")
                .execute().body();
        System.out.println("testGetoken()："+data);
        Map<String,Object> datas = JSONUtil.parseObj(data);
        //ECOLOGY返回的token
        // TODO 为Token缓存设置过期时间
        SYSTEM_CACHE.put("SERVER_TOKEN",StrUtil.nullToEmpty((String)datas.get("token")));
        return datas;
    }
    /**
     * 第三步：
     *
     * 调用ecology系统的rest接口，请求头部带上token和用户标识认证信息
     *
     * @param address ecology系统地址
     * @param api rest api 接口地址(该测试代码仅支持GET请求)
     * @param jsonParams 请求参数json串
     *
     * 注意：ECOLOGY系统所有POST接口调用请求头请设置 "Content-Type","application/x-www-form-urlencoded; charset=utf-8"
     */
    public static String testRestful(String address, String api, String jsonParams){
        //ECOLOGY返回的token
        String token= SYSTEM_CACHE.get("SERVER_TOKEN");
        if (StrUtil.isEmpty(token)){
            token = (String) testGetoken(address).get("token");
        }
        String spk = SYSTEM_CACHE.get("SERVER_PUBLIC_KEY");
        //封装请求头参数
        RSA rsa = new RSA(null,spk);
        //对用户信息进行加密传输,暂仅支持传输OA用户ID
        String encryptUserid = rsa.encryptBase64("1",CharsetUtil.CHARSET_UTF_8,KeyType.PublicKey);
        //调用ECOLOGY系统接口，注意此处的disableCookie，可翻阅hutool的文档查看
        String data = HttpRequest
                .get(address + api)
                .header("appid",APPID)
                .header("token",token)
                .header("userid",encryptUserid)
                .body(jsonParams)
                .execute().body();
        System.out.println("testRestful()："+data);
        return data;
    }
}