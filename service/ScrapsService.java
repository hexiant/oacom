package com.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class ScrapsService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("固定资产报废传SAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF010");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());

            List<Map<String, String>> detail1 = detailtable.get("detailtable1");


            boolean count = doPost(formId,requestInfo.getRequestid(), requestInfo.getWorkflowid(), accountconfig,apiCode);
            if (count){
                DataUtils.Update(formId,"S","成功",requestInfo.getRequestid());
                return Action.SUCCESS;
            }else {
                DataUtils.Update(formId,"E","失败",requestInfo.getRequestid());
                return Action.FAILURE_AND_CONTINUE;
            }

        }catch (Exception e){
            logger.info(e.toString());
        }
        return result;
    }

    public boolean doPost(int formId,String requestid,String workflowid,Map<String,String> accountconfig,Map<String,String> apiCode) throws Exception{
        boolean result = false;
        int failCount = 0;
        String detail1Sql = "SELECT * from formtable_main_"+formId+"_dt1 a " +
                "left join formtable_main_"+formId+" b on a.mainid = b.id where b.requestid = '"+requestid+"' ";
        RecordSet rs = new RecordSet();
        rs.execute(detail1Sql);
        while (rs.next()){
            String issap = rs.getString("issap");
            if ("0".equals(issap)){
                continue;
            }

            JSONObject param = DataUtils.getparam();
            JSONArray ET_OUT = new JSONArray();
            JSONObject item = new JSONObject();
            item.put("BUKRS",rs.getString("gsdm"));
            item.put("BUDAT",rs.getString("gzrq"));
            item.put("ANLN1",rs.getString("zzch"));
            item.put("SGTXT",rs.getString("xmwb"));
            item.put("BELNR","");
            item.put("GJAHR","");
            ET_OUT.add(item);
            param.put("ET_OUT",ET_OUT);

            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseobj = JSONObject.parseObject(reponse);
            String CODE = reponseobj.getJSONObject("ES_RET").getString("CODE");
            String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
            DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),workflowid);
            UpdateDetail(formId,CODE,MSG,rs.getString("id"));
            if (!"S".equals(CODE)){
                failCount++;
            }
        }

        if (failCount == 0){
            return true;
        }
        return result;
    }

    public void UpdateDetail(int formId,String CODE,String MSG,String id){


        String updateSql = "";
        if ("S".equals(CODE) && StringUtils.isNotEmpty(id)){
            updateSql = "update formtable_main_"+formId+"_dt1 set issap = 0,fhxx = '"+MSG+"' where id = '"+id+"' ";
            logger.info("更新语句："+updateSql);
        }else if (StringUtils.isNotEmpty(id)){
            updateSql = "update formtable_main_"+formId+"_dt1 set issap = 1,fhxx = '"+MSG+"' where id = '"+id+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }


}
