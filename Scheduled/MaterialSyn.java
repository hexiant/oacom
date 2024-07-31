package com.Scheduled;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.icbc.api.internal.apache.http.impl.cookie.S;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.schedule.BaseCronJob;
import weaver.interfaces.schedule.CronJob;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

public class MaterialSyn extends BaseCronJob implements CronJob {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void execute() {
        logger.info("定时任务获取物料");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount("");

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
        }catch (Exception e){
            logger.info(e.toString());
        }
    }

    public void insert(JSONObject item){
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
            rs.execute(insertSQL);
        }else {
            rs.next();
            String updateSQL = "update uf_sapmateial set MATNR = '"+MATNR+"',MAKTX = '"+MAKTX+"'," +
                    "MATKL = '"+MATKL+"',BISMT = '"+BISMT+"'," +
                    "MEINS = '"+MEINS+"',WERKS = '"+WERKS+"',EKGRP = '"+EKGRP+"',STPRS = '"+STPRS+"' " +
                    " where id = "+rs.getString("id")+" ";
            logger.info("更新语句："+updateSQL);
            rs.execute(updateSQL);
        }

    }

    public static void main(String[] args) {

        MathOneOperation subtraction = (a) -> 5;


        List<Integer> arr = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        arr.stream().filter(v -> v.compareTo(3) > 0).sorted((a, b) -> b.compareTo(a)).skip(2).limit(3).forEach(System.out::println);

    }

    interface MathOperation {
        int operation(int a, int b);
    }

    interface MathOneOperation {
        int operation(int a);
    }

    interface GreetingService {
        void sayMessage(String message);
    }

    private int operate(int a, int b, MathOperation mathOperation){
        return mathOperation.operation(a, b);
    }


}
