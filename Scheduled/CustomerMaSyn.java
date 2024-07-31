package com.Scheduled;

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

import java.util.Map;

public class CustomerMaSyn extends BaseCronJob implements CronJob {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void execute() {
        logger.info("定时任务获取VBAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount("");

            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF031");


            //拼接请求参数
            JSONObject param = DataUtils.getparam();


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
                JSONArray ET_OUT = reponseobj.getJSONArray("ET_OUT");
                if (ET_OUT != null){
                    insert(ET_OUT);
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
            String MANDT = item.getString("MANDT");
            String VBELN = item.getString("VBELN");
            String KUNNR = item.getString("KUNNR");
            String BU_SORT1 = item.getString("BU_SORT1");
            String BU_SORT2 = item.getString("BU_SORT2");
            String NAME_ORG1 = item.getString("NAME_ORG1");
            String NAME_ORG2 = item.getString("NAME_ORG2");
            String POSNR = item.getString("POSNR");
            String MATNR = item.getString("MATNR");
            String ARKTX = item.getString("ARKTX");
            String KWMENG = item.getString("KWMENG");
            String VBELN_VL = item.getString("VBELN_VL");
            String LFIMG = item.getString("LFIMG");
            String KDMAT = item.getString("KDMAT");

            String checkSql = "select * from uf_sapcustomermat where matnr = '"+MATNR+"' and vbeln = '"+VBELN+"' and posnr = '"+POSNR+"' ";
            logger.info("checksql:"+checkSql);

            RecordSet rs = new RecordSet();
            rs.execute(checkSql);
            if (rs.getCounts() == 0){
                String insertSQL = "insert into uf_sapcustomermat (mandt,vbeln,kunnr,busort1,busort2,nameorg1,nameorg2," +
                        "posnr,matnr,arktx,kwmeng,vbelnvl,lfimg,kdmat) " +
                        "values ('"+MANDT+"','"+VBELN+"','"+KUNNR+"','"+BU_SORT1+"','"+BU_SORT2+"','"+NAME_ORG1+"'," +
                        "'"+NAME_ORG2+"','"+POSNR+"','"+MATNR+"','"+ARKTX+"','"+KWMENG+"','"+VBELN_VL+"','"+LFIMG+"','"+KDMAT+"') ";
                logger.info("插入语句："+insertSQL);
                rs.execute(insertSQL);
            }else {
                String updateSQL = "update uf_sapcustomermat set mandt = '"+MANDT+"',vbeln = '"+VBELN+"',kunnr = '"+KUNNR+"'," +
                        " busort1 = '"+BU_SORT1+"',busort2 = '"+BU_SORT2+"',nameorg1 = '"+NAME_ORG1+"',nameorg2 = '"+NAME_ORG2+"'," +
                        " posnr = '"+POSNR+"',matnr = '"+MATNR+"',arktx = '"+ARKTX+"',kwmeng = '"+KWMENG+"'" +
                        " vbelnvl = '"+VBELN_VL+"',lfimg = '"+LFIMG+"',kdmat = '"+KDMAT+"' " +
                        " where id = "+rs.getString("id")+" ";
                logger.info("更新语句："+updateSQL);
                rs.execute(updateSQL);
            }
        });

    }
}
