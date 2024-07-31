package com.hc.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.hc.utils.MD5Util;

import java.util.Date;
import java.util.HashMap;

public class test {
    public static void main(String[] args) {
        String AppKey = "e2fd5a02c5764aab9c2707ac0d939750";

        String AppSecret = "e359cd6f95c2dd223a781323723b77e2";

        String SignKey = "4a3eE5821f6f369C1265";

        long timestamp = new Date().getTime();
        JSONObject param = JSONUtil.createObj()
                .put("client_id",AppKey)
                .put("client_secret",AppSecret)
                .put("grant_type","client_credentials")
                .put("phone","18688636425")
                .put("timestamp",timestamp);

        //Map<String,String> map = Convert.toMap(String.class,String.class,param);

        HashMap<String,String> map1 = new HashMap<>();
        map1.put("client_id",AppKey);
        map1.put("client_secret",AppSecret);
        map1.put("grant_type","client_credentials");
        map1.put("phone","18688636425");
        map1.put("timestamp", Convert.toStr(timestamp));


        String sign = MD5Util.genSign(map1,SignKey);


        param.put("sign",sign);

        //获取token
        String reponse = HttpRequest.post("https://api.es.xiaojukeji.com/river/Auth/authorize")
                .body(param.toString())
                .execute().body();

        String accessToken = new JSONObject(reponse).getStr("access_token");






        HashMap<String,String> paramMap = new HashMap<>();
        paramMap.put("client_id",AppKey);
        paramMap.put("access_token",accessToken);
        paramMap.put("timestamp",Convert.toStr(timestamp));
        paramMap.put("company_id","");
        paramMap.put("app_type","2");
        paramMap.put("phone","");
        paramMap.put("email","");
        paramMap.put("employee_number","09076715");
        paramMap.put("sign",MD5Util.genSign(paramMap,SignKey));

        HashMap<String,Object> params = new HashMap<>();
        BeanUtil.copyProperties(paramMap,params);






        String urlreponse = HttpUtil.get("https://api.es.xiaojukeji.com/river/Login/getLoginEncryptStr",params);
        JSONObject reponseJson = JSONUtil.parseObj(urlreponse);
        String ossUrl = reponseJson.getJSONObject("data").getStr("encrypt_str");

        System.out.println(ossUrl);
    }
}
