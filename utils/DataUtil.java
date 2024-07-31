package com.utils;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gbasedbt.base64.BASE64Encoder;
import com.icbc.api.internal.apache.http.impl.cookie.S;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;

import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class DataUtil {
    private static Logger logger = LoggerFactory.getLogger(DataUtil.class);

    public static Map getAccount(String workflowId){
        RecordSet rs = new RecordSet();
        if (StringUtils.isEmpty(workflowId)){
            Map<String,String> config = new HashMap<>();
            String sql = "select * from uf_sapauth where env = 'SAP' limit 1";
            logger.info(sql);
            rs.execute(sql);
            while (rs.next()){
                config.put("username",rs.getString("username"));
                config.put("password",rs.getString("password"));
                config.put("url",rs.getString("url"));
            }
            return config;
        }

        String configSql = "select * from uf_oaconfig where workflowid = '"+workflowId+"' ";
        rs.execute(configSql);
        String isformal = "";
        while (rs.next()){
            isformal = rs.getString("isformal");
        }

        Map<String,String> config = new HashMap<>();
        String sql = "";

        logger.info(isformal);

        if ("0".equals(isformal)){
            sql = "select * from uf_sapauth where env = 'SAP' limit 1";
            logger.info(sql);
        }else {
            sql = "select * from uf_sapauth where env = 'QAS' limit 1";
            logger.info(sql);
        }

        rs.execute(sql);
        while (rs.next()){
            config.put("username",rs.getString("username"));
            config.put("password",rs.getString("password"));
            config.put("url",rs.getString("url"));
        }
        return config;
    }

    public static Map getAPICode(String key){
        Map<String,String> config = new HashMap<>();
        String sql = "SELECT * FROM uf_sapapicode where key1 = '"+key+"' limit 1";
        logger.info(sql);
        RecordSet rs = new RecordSet();
        rs.execute(sql);
        while (rs.next()){
            config.put("key1",rs.getString("key1"));
            config.put("code",rs.getString("code"));
        }
        return config;
    }

    public static Map getfunname(String key){
        Map<String,String> config = new HashMap<>();
        String sql = "SELECT * FROM uf_sapfileconfig where workflowid = '"+key+"' limit 1";
        logger.info(sql);
        RecordSet rs = new RecordSet();
        rs.execute(sql);
        while (rs.next()){
            config.put("workflowid",rs.getString("workflowid"));
            config.put("sapname",rs.getString("sapname"));
            config.put("dh",rs.getString("dh"));
            config.put("sapdhfield",rs.getString("sapdhfield"));
        }
        return config;
    }

    public static String convertFileToBase64(String imgPath) {
        byte[] data = null;
        // 读取文件字节数组
        try {
            InputStream in = new FileInputStream(imgPath);
            System.out.println("文件大小（字节）="+in.available());
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e){
            System.out.println(e);
        }
        // 对字节数组进行Base64编码，得到Base64编码的字符串
        BASE64Encoder encoder = new BASE64Encoder();
        String base64Str = encoder.encode(data);
        return base64Str;
    }

    public static void updateMaterialSyn(){
        Map<String,String> accountconfig = DataUtil.getAccount("60");

        Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF003");


        JSONObject param = new JSONObject();
        param.put("IV_NAME","");
        param.put("IV_TYPE","");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Date oldDate = DateUtil.offset(new Date(), DateField.DAY_OF_MONTH,-1);

        param.put("IV_SERSDA",sdf.format(oldDate));
        param.put("IV_EERSDA",sdf.format(new Date()));
//            param.put("IV_SERSDA","20231001");
//            param.put("IV_EERSDA","20231016");
        JSONObject REQ = new JSONObject();
        REQ.put("REQKEYID","");
        REQ.put("BUSINESSID","");
        REQ.put("MESSAGEID","");
        REQ.put("SNDPRN","");
        REQ.put("RCVPRN","");
        REQ.put("REQUSER","");
        REQ.put("NOTE1","");
        REQ.put("NOTE2","");
        REQ.put("NOTE3","");
        param.put("IS_REQ","");

        logger.info("传入参数-->{}",param.toString());
        String reponse = HttpRequest.post(accountconfig.get("url"))
                .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                .header("sndprn","OA")
                .header("zrfcid",apiCode.get("code"))
                .body(param.toString())
                .execute()
                .body();
        logger.info("返回结果："+reponse);

        JSONObject reponseobj = JSONObject.parseObject(reponse);
        String Code = reponseobj.getJSONObject("ES_RET").getString("CODE");
        if ("S".equals(Code)){
            JSONArray OUT = reponseobj.getJSONArray("ET_OUT");
            OUT.forEach(k-> insert((JSONObject) k));

        }
    }

    public static void insert(JSONObject item){
        logger.info("item-->{}",item);
        String MATNR = item.getString("MATNR");
        String MAKTX = item.getString("MAKTX");
        String MATKL = item.getString("MATKL");
        String BISMT = item.getString("BISMT");
        String MEINS = item.getString("MEINS");
        String WERKS = item.getString("WERKS");
        String EKGRP = item.getString("EKGRP");
        //标准价格
        String STPRS = item.getString("STPRS");
        //价格2
        String VERPR = item.getString("VERPR");
        //价格单位
        String PEINH = item.getString("PEINH");


        String checkSql = "select * from uf_sapmateial where matnr = '"+MATNR+"' ";
        logger.info("checksql:"+checkSql);

        String je = "1";
        try {
            if (StringUtils.isNotEmpty(STPRS) && !"0".equals(STPRS) && StringUtils.isNotEmpty(PEINH)){
                BigDecimal jg = new BigDecimal(STPRS);
                BigDecimal jgdw = new BigDecimal(PEINH);

                je = jg.divide(jgdw).toString();
            }else if (StringUtils.isNotEmpty(VERPR) && !"0".equals(VERPR) && StringUtils.isNotEmpty(PEINH)){
                BigDecimal jg = new BigDecimal(VERPR);
                BigDecimal jgdw = new BigDecimal(PEINH);

                je = jg.divide(jgdw).toString();
            }
        }catch (Exception e){
            logger.error("计算价格时错误："+e);
        }


        RecordSet rs = new RecordSet();
        rs.execute(checkSql);


        if (rs.getCounts() == 0){

            String insertSQL = "insert into uf_sapmateial (MATNR,MAKTX,MATKL,BISMT,MEINS,WERKS,EKGRP,STPRS,VERPR,PEINH,je) " +
                    "values ('"+MATNR+"','"+MAKTX+"','"+MATKL+"','"+BISMT+"','"+MEINS+"','"+WERKS+"','"+EKGRP+"','"+STPRS+"'," +
                    "'"+VERPR+"','"+PEINH+"','"+je+"') ";
            logger.info("插入语句："+insertSQL);
            //rs.execute(insertSQL);
        }else {
            rs.next();
            String updateSQL = "update uf_sapmateial set MATNR = '"+MATNR+"',MAKTX = '"+MAKTX+"'," +
                    "MATKL = '"+MATKL+"',BISMT = '"+BISMT+"'," +
                    "MEINS = '"+MEINS+"',WERKS = '"+WERKS+"',EKGRP = '"+EKGRP+"',STPRS = '"+STPRS+"' " +
                    " where id = "+rs.getString("id")+" ";
            logger.info("更新语句："+updateSQL);
            //rs.execute(updateSQL);
        }

    }


    public static void main(String[] args) {
        try {
            //FileInputStream fis = new FileInputStream("C:\\Users\\hxt\\Documents\\主数据模板.xlsx");
            //String file = convertFileToBase64("C:\\Users\\hxt\\Documents\\主数据模板.xlsx");

            String file = Base64Utils.fileToBase64Str(new File("C:\\Users\\hxt\\Documents\\供应商模板.xlsx"));



            String param = "{\"IS_REQ\":{\"NOTE2\":\"\",\"MESSAGEID\":\"\",\"NOTE3\":\"\",\"RCVPRN\":\"\",\"REQUSER\":\"\",\"REQKEYID\":\"\",\"BUSINESSID\":\"\",\"SNDPRN\":\"\",\"NOTE1\":\"\"}}";
            JSONObject paramJson = JSONObject.parseObject(param);
            paramJson.put("IS_XML_XSTRING",file);
            System.out.println(paramJson.toString());
            String reponse = HttpRequest.post("http://192.168.8.12:8002/sap/zrestsrv/zrestful")
                    .basicAuth("sapoa","init01")
                    .header("sndprn","OA")
                    .header("zrfcid","OA005")
                    .body(paramJson.toJSONString())
                    .execute()
                    .body();

            System.out.println(reponse);


        }catch (Exception e){
            System.out.println(e);
        }
    }
}
