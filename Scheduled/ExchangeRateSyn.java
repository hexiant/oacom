package com.Scheduled;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.schedule.BaseCronJob;
import weaver.interfaces.schedule.CronJob;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.Map;

public class ExchangeRateSyn extends BaseCronJob implements CronJob {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public void execute() {
        logger.info("汇率定时任务同步");
        try {
            //获取sap账号信息
            Map<String,String> accountconfig = DataUtil.getAccount("");

            //获取函数对应code
            Map<String,String> apiCode = DataUtil.getAPICode("ZGPFG_IF001_U001");

            JSONObject param = DataUtils.getparam();
            param.put("IV_FIELDS","KURST/FCURR/TCURR/GDATU/UKURS/FFACT/TFACT");
            param.put("IV_TABLE","TCURR");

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
            if (reponseJson.containsKey("EV_JSON") && reponseJson.getJSONArray("EV_JSON") != null){
                //做汇率表处理
                String deleteSql = "delete from uf_saphl";
                RecordSet rs = new RecordSet();
                rs.execute(deleteSql);

                JSONArray EV_JSON = reponseJson.getJSONArray("EV_JSON");
                EV_JSON.forEach(item ->{
                    JSONObject hl = (JSONObject) item;
                    StringBuilder insertSql = new StringBuilder("insert into uf_saphl ");
                    StringBuilder field = new StringBuilder();
                    StringBuilder value = new StringBuilder();
                    hl.forEach((k,v)->{
                        if (StringUtils.isEmpty(field)){
                            field.append("("+k+" ");
                        }else {
                            field.append(" ,"+k+" ");
                        }

                        if (StringUtils.isEmpty(value)){
                            value.append("('"+v+"' ");
                        }else {
                            value.append(" ,'"+v+"' ");
                        }
                    });
                    field.append(")");
                    value.append(")");
                    String insert = insertSql.append(field).append(" values ").append(value).toString();
                    logger.info(insert);
                    rs.execute(insert);
                });

                String insert = "insert into uf_saphl (KURST,FCURR,TCURR,UKURS) values ('M','CNY','CNY','1')";
                new RecordSet().execute(insert);

            }



        }catch (Exception e){
            logger.error(e.toString());
        }
    }
}
