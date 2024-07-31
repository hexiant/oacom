package com.Scheduled;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.icbc.api.internal.apache.http.impl.cookie.S;
import com.utils.DataUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.schedule.BaseCronJob;
import weaver.interfaces.schedule.CronJob;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class SapDataSyn extends BaseCronJob implements CronJob {
    private static Logger logger = LoggerFactory.getLogger(SapDataSyn.class);

    @Override
    public void execute() {
        logger.info("定时任务从SAP同步信息");
        try {
            //获取sap账号信息
            Map<String,String> accountconfig = DataUtil.getAccount("");

            //获取函数对应code
            Map<String,String> apiCode = DataUtil.getAPICode("ZGPFG_IF001_U001");

            String checkSql = "SELECT * from uf_sapdatasyn where bm is not null AND zdm is not null AND oabm is not NULL";
            RecordSet rs = new RecordSet();
            rs.execute(checkSql);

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
            while (rs.next()){
                String IV_TABLE = rs.getString("bm");
                String IV_FIELDS = rs.getString("zdm");
                String OABM = rs.getString("oabm");
                String KEY = rs.getString("zj");
                //拼接请求参数
                JSONObject param = new JSONObject();
                param.put("IV_FIELDS",IV_FIELDS);
                param.put("IV_TABLE",IV_TABLE);
                param.put("IS_REQ",REQ);

                logger.info("传入参数-->{}",param);
                //发送请求
                String reponse = HttpRequest.post(accountconfig.get("url"))
                        .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                        .header("sndprn","OA")
                        .header("zrfcid",apiCode.get("code"))
                        .body(param.toString())
                        .execute()
                        .body();
                logger.info("返回结果："+reponse);

                JSONObject reponseJson = JSONObject.parseObject(reponse);
                if (reponseJson == null){
                    continue;
                }
                if (reponseJson.containsKey("EV_JSON") && reponseJson.getJSONArray("EV_JSON") != null){
                    insert(reponseJson.getJSONArray("EV_JSON"),OABM,KEY);
                }

            }

        }catch (Exception e){
            logger.error(e.toString());
        }
    }

    public void insert(JSONArray array,String form,String zj)throws Exception{
        Map<String,String> fields = new HashMap<>();
        array.forEach(i ->{
            JSONObject item = (JSONObject) i;
            String checkSql = "select * from "+form+" where "+zj+"='"+item.getString(zj)+"' ";
            RecordSet rs = new RecordSet();
            rs.execute(checkSql);
            logger.info(checkSql);

            if (rs.getCounts()>0){
                rs.next();
                StringBuilder updateSql = new StringBuilder("update "+form+" set ");

                StringBuilder updateField = new StringBuilder();

                item.forEach((k,v)->{
                    String key = Convert.toStr(k);

                    String value = Convert.toStr(v);

                    if (StringUtils.isEmpty(updateField)){
                        updateField.append(" "+key+"='"+value+"' ");
                    }else {
                        updateField.append(" ,"+key+"='"+value+"' ");
                    }

                });
                String update = updateSql.append(updateField).append(" where id = "+rs.getString("id")+" ").toString();
                logger.info("更新语句："+update);
                rs.execute(update);
            }else {
                StringBuilder insertSql = new StringBuilder("insert into "+form+" ");
                StringBuilder insertField = new StringBuilder();
                StringBuilder insertValue = new StringBuilder();

                item.forEach((k,v)->{
                    String key = Convert.toStr(k);
                    String value = Convert.toStr(v);

                    if (StringUtils.isEmpty(insertField)){
                        insertField.append("("+key+" ");
                    }else {
                        insertField.append(" ,"+key+" ");
                    }

                    if (StringUtils.isEmpty(insertValue)){
                        insertValue.append("('"+value+"' ");
                    }else {
                        insertValue.append(" ,'"+value+"' ");
                    }

                });
                insertField.append(")");
                insertValue.append(")");
                String insert = insertSql.append(insertField).append(" values ").append(insertValue).toString();
                rs.execute(insert);
            }


        });

    }

    public static void inserttest(JSONArray array,String form,String zj)throws Exception{
        //Map<String,String> fields = new HashMap<>();
        array.forEach(i ->{
            System.out.println(i);
            JSONObject item = (JSONObject) i;
            String checkSql = "select * from "+form+" where "+zj+"='"+item.getString(zj)+"' ";
            RecordSet rs = new RecordSet();
            rs.execute(checkSql);
            logger.info(checkSql);

            if (rs.getCounts()>0){
                rs.next();
                StringBuilder updateSql = new StringBuilder("update "+form+" set ");

                StringBuilder updateField = new StringBuilder();

                item.forEach((k,v)->{
                    String key = (String) k;
                    String value = (String) v;

                    if (StringUtils.isEmpty(updateField)){
                        updateField.append(" "+key+"='"+value+"' ");
                    }else {
                        updateField.append(" ,"+key+"='"+value+"' ");
                    }

                });
                String update = updateSql.append(updateField).append(" where id = 1 ").toString();
                logger.info("更新语句："+update);
                rs.execute(update);
            }else {
                StringBuilder insertSql = new StringBuilder("insert into "+form+" ");
                StringBuilder insertField = new StringBuilder();
                StringBuilder insertValue = new StringBuilder();

                item.forEach((k,v)->{
                    String key = (String) k;
                    String value = (String) v;

                    if (StringUtils.isEmpty(insertField)){
                        insertField.append("("+key+" ");
                    }else {
                        insertField.append(" ,"+key+" ");
                    }

                    if (StringUtils.isEmpty(insertValue)){
                        insertValue.append("('"+value+"' ");
                    }else {
                        insertValue.append(" ,'"+value+"' ");
                    }

                });
                insertField.append(")");
                insertValue.append(")");
                String insert = insertSql.append(insertField).append(insertValue).toString();
                logger.info("插入语句："+insert);
                rs.execute(insert);
            }


        });

    }


    public static void main(String[] args) {
        try {
            Integer in = new Integer(10223211);
            String s = Convert.toStr(in);
            System.out.println(s);
        }catch (Exception e){
            System.out.println(e.toString());
        }
    }

}
