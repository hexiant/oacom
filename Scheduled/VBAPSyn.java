package com.Scheduled;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.schedule.BaseCronJob;
import weaver.interfaces.schedule.CronJob;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class VBAPSyn extends BaseCronJob implements CronJob {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void execute() {
        logger.info("定时任务获取VBAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount("");

            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF031");


            //拼接请求参数
            JSONObject param = DataUtils.getparam();
            param.put("IV_FIELDS","VBELN/MATNR/KWMENG");
            param.put("IV_TABLE","VBAP");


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
                JSONArray EV_JSON = reponseobj.getJSONArray("EV_JSON");
                if (EV_JSON != null){
                    insert(EV_JSON);
                }


            }
        }catch (Exception e){
            logger.info(e.toString());
        }
    }

    public void insert(JSONArray array){
        logger.info("item-->{}",array);
        array.forEach(it ->{
            JSONObject item = (JSONObject) it;
            String VBELN = item.getString("VBELN");
            String MATNR = item.getString("MATNR");
            String MATKL = item.getString("MATKL");

            String checkSql = "select * from uf_vbap where matnr = '"+MATNR+"' and vbeln = '"+VBELN+"' ";
            logger.info("checksql:"+checkSql);

            RecordSet rs = new RecordSet();
            rs.execute(checkSql);
            if (rs.getCounts() == 0){
                //'"+item.getStr("KUNNR")+"','"+item.getStr("NAME")+"','"+item.getStr("BU_SORT1")+"',"+
                //                "'"+item.getStr("BU_SORT2")+"','"+item.getStr("NAME_ORG1")+"','"+item.getStr("NAME_ORG2")+"'
                String insertSQL = "insert into uf_sapmateial (VBELN,MATNR,MATKL) " +
                        "values ('"+VBELN+"','"+MATNR+"','"+MATKL+"') ";
                logger.info("插入语句："+insertSQL);
                rs.execute(insertSQL);
            }else {
                String updateSQL = "update uf_sapmateial set VBELN = '"+VBELN+"',MATNR = '"+MATNR+"',MATKL = '"+MATKL+"' " +
                        "where id = "+rs.getString("id")+" ";
                logger.info("更新语句："+updateSQL);
                rs.execute(updateSQL);
            }
        });

    }
}
