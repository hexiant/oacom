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
import weaver.conn.RecordSetData;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class PurchaseCreateService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("采购信息记录同步SAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF008");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            List<Map<String, String>> detail1 = detailtable.get("detailtable1");

            int count = getDetailParam(formId,requestInfo.getRequestid(),accountconfig,apiCode,requestInfo.getWorkflowid());




            if (count == 0){
                DataUtils.UpdateByCount(formId,requestInfo.getRequestid(),count);
                return Action.SUCCESS;
            }
            if (count == -1){
                return Action.SUCCESS;
            }
            else {
                DataUtils.UpdateByCount(formId,requestInfo.getRequestid(),count);
                return Action.FAILURE_AND_CONTINUE;
            }
        }catch (Exception e){
            logger.error(e.toString());
        }
        return result;
    }

    public int getDetailParam(int formID,String requestId,Map<String,String> accountconfig,Map<String,String> apiCode,String workflowId) throws Exception{
        int failcount = 0;
        String mainId = "";
        String checkSql = "select * from formtable_main_"+formID+" where requestid = '"+requestId+"' ";
        logger.info(checkSql);
        RecordSet rs2 = new RecordSet();
        rs2.execute(checkSql);
        while (rs2.next()){
            mainId = rs2.getString("id");
        }
        String detailSql = "select * from formtable_main_"+formID+"_dt1 where mainid = '"+mainId+"' ";
        logger.info(detailSql);
        RecordSet rs = new RecordSet();
        rs.execute(detailSql);

        if (StringUtils.isEmpty(rs2.getString("LIFNR"))){
            return -1;
        }

        while (rs.next()){
            if ("0".equals(rs.getString("issap"))){
                continue;
            }

            JSONObject json = new JSONObject();
            JSONObject param = DataUtils.getparam();

            String MATNR = rs.getString("MATNR");
            if (StringUtils.isEmpty(MATNR)){
                continue;
            }



            json.put("LIFNR",rs2.getString("LIFNR"));
            json.put("MATNR",rs.getString("MATNR"));
            json.put("EKORG",rs2.getString("EKORG"));
            json.put("WERKS",rs2.getString("WERKS"));
            json.put("ESOKZ",rs2.getString("ESOKZ"));
            json.put("APLFZ",rs.getString("APLFZ"));
            json.put("EKGRP",rs.getString("EKGRP"));
            json.put("NORBM",rs.getString("NORBM"));
            json.put("MINBM",rs.getString("MINBM"));
            json.put("LIFBI",rs.getString("LIFBI"));
            json.put("LIFAB",rs.getString("LIFAB"));
            json.put("NETPR",rs.getString("NETPR"));
            json.put("WAERS",rs.getString("WAERS"));
            json.put("PEINH",rs.getString("PEINH"));
            json.put("MWSKZ",rs.getString("MWSKZ"));
            json.put("WEBRE",rs.getString("WEBRE"));
            json.put("INCO1",rs.getString("INCO1"));
            json.put("INCO2_L",rs.getString("INCO2_L"));
            json.put("BPRME",rs.getString("BPRME"));
            json.put("UMREN",rs.getString("UMREN"));
            json.put("NAME1",rs.getString("NAME1"));
            json.put("MAKTX",rs.getString("MAKTX"));
            json.put("MEINS","");
            json.put("UMREZ","");



            param.put("IS_INPUT",json);
            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toJSONString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseobj = JSONObject.parseObject(reponse);
            String CODE = reponseobj.getJSONObject("ES_RET").getString("CODE");
            String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
            DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),workflowId);
            if (!"S".equals(CODE)){
                failcount = failcount + 1;
            }
            UpdateDetail(formID,CODE,MSG,rs.getString("id"));
        }

        return failcount;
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
