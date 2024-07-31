package com.Scheduled;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.schedule.BaseCronJob;
import weaver.interfaces.schedule.CronJob;

import java.util.Map;

public class SupplierSyn extends BaseCronJob implements CronJob {
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public void execute() {
        logger.info("定时任务获取SAP供应商");
        try {
            //获取sap账号信息
            Map<String,String> accountconfig = DataUtil.getAccount("");

            //获取函数对应code
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF002");



            //拼接请求参数
            JSONObject param = new JSONObject();
            param.put("IV_NAME","");
            param.put("IV_TYPE","S");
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
            param.put("IS_REQ",REQ);

            logger.info("传入参数-->{}",param.toString());
            //发送请求
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            //解析返回结果
            JSONObject reponseobj = JSONObject.parseObject(reponse);
            String Code = reponseobj.getJSONObject("ES_RET").getString("CODE");
            if ("S".equals(Code)){
                JSONArray OUT = reponseobj.getJSONArray("ET_OUT");
                OUT.forEach(k-> insert((JSONObject) k));

            }
        }catch (Exception e){
            logger.error(e.toString());
        }
    }


    //更新数据库信息
    public void insert(JSONObject item){

        logger.info("item-->{}",item);
        String KUNNR = item.getString("KUNNR");
        String NAME = item.getString("NAME");
        String BU_SORT1 = item.getString("BU_SORT1");
        String BU_SORT2 = item.getString("BU_SORT2");
        String NAME_ORG1 = item.getString("NAME_ORG1");
        String NAME_ORG2 = item.getString("NAME_ORG2");
        String EKORG = item.getString("EKORG");
        String BANKA = item.getString("BANKA");
        String BANKN = item.getString("BANKN");
        String ZTERM = item.getString("ZTERM");
        String XDELE = item.getString("XDELE");

        String checkSql = "SELECT * from uf_gysbianma where kunnr = '"+KUNNR+"' ";
        logger.info("checksql:"+checkSql);

        RecordSet rs = new RecordSet();
        rs.execute(checkSql);
        if (rs.getCounts() == 0){
            String insertSQL = "insert into uf_gysbianma (kunnr,name,busort1,busort2,nameorg1,nameorg2,ekorg,banka,bankn,zterm,xdele) values " +
                    "('"+item.getString("KUNNR")+"','"+item.getString("NAME")+"','"+item.getString("BU_SORT1")+"'," +
                    "'"+item.getString("BU_SORT2")+"','"+item.getString("NAME_ORG1")+"','"+item.getString("NAME_ORG2")+"','"+EKORG+"'" +
                    ",'"+BANKA+"','"+BANKN+"','"+ZTERM+"','"+XDELE+"')";
            logger.info("插入语句："+insertSQL);
            rs.execute(insertSQL);
        }else {
            rs.next();
            String updateSQL = "update uf_gysbianma set kunnr = '"+item.getString("KUNNR")+"',name = '"+item.getString("NAME")+"'," +
                    "busort1 = '"+item.getString("BU_SORT1")+"',busort2 = '"+item.getString("BU_SORT2")+"'," +
                    "nameorg1 = '"+item.getString("NAME_ORG1")+"',nameorg2 = '"+item.getString("NAME_ORG2")+"'," +
                    "ekorg = '"+EKORG+"',banka = '"+BANKA+"',bankn = '"+BANKN+"',zterm = '"+ZTERM+"',xdele = '"+XDELE+"' " +
                    " where id = "+rs.getString("id")+" ";
            logger.info("更新语句："+updateSQL);
            rs.execute(updateSQL);
        }

    }

    public static void main(String[] args) {

    }


}
