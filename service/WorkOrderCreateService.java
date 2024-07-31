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

public class WorkOrderCreateService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());



    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("工单创建传入SAP");
        try{
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF012");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());

            int failCount = getDetail(requestInfo.getRequestid(),formId,requestInfo.getWorkflowid(),accountconfig,apiCode);

            if (failCount == 0){
                DataUtils.Update(formId,"S","成功",requestInfo.getRequestid());
                return Action.SUCCESS;
            }else {
                DataUtils.Update(formId,"E","失败",requestInfo.getRequestid());
                return Action.FAILURE_AND_CONTINUE;
            }

        }catch (Exception e){
            logger.error(e.toString());
        }

        return result;
    }

    public int getDetail(String requestid,int formId,String workflowId,Map<String,String> accountconfig,Map<String,String> apiCode) throws Exception {

        int failcount = 0;
        String mainId = "";
        String checkSql = "select id from formtable_main_"+formId+" where requestid = '"+requestid+"' ";
        logger.info(checkSql);
        RecordSet rs = new RecordSet();
        rs.execute(checkSql);
        while (rs.next()){
            mainId = rs.getString("id");
        }


        String detailSql = "select * from formtable_main_"+formId+"_dt1 where mainid = '"+mainId+"' ";
        logger.info(detailSql);
        rs.execute(detailSql);

        while (rs.next()){
            String selectSql = "select * from formtable_main_"+formId+" where requestid = '"+requestid+"' ";
            logger.info(selectSql);
            RecordSet rs2 = new RecordSet();
            rs2.execute(selectSql);
            rs2.next();

            if ("0".equals(rs.getString("issap"))){
                continue;
            }

            JSONObject json = new JSONObject();
            JSONArray IT_OUT = new JSONArray();
            JSONObject param = DataUtils.getparam();
            if ("233".equals(workflowId)){
                param.put("IV_AUART","ZPP2");
            }else {
                param.put("IV_AUART","ZPP9");
            }


            json.put("MATNR",rs.getString("MATNR"));
            json.put("WERKS",rs.getString("WERKS"));
            json.put("GAMNG",rs.getString("GAMNG"));
            json.put("GMEIN",rs.getString("GMEIN"));
            json.put("GLTRP",rs.getString("GLTRP"));
            json.put("GSTRP",rs.getString("GSTRP"));
            json.put("ARBPL",rs.getString("ARBPL"));
            IT_OUT.add(json);



            param.put("IT_OUT",IT_OUT);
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
            JSONArray ET_RETURN = reponseobj.getJSONArray("ET_RETURN");
            if (ET_RETURN != null){
                String CODE = ET_RETURN.getJSONObject(0).getString("TYPE");
                String MSG = ET_RETURN.getJSONObject(0).getString("MESSAGE_V1");
                DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),workflowId);
                if (!"S".equals(CODE)){
                    failcount = failcount + 1;
                }
                UpdateDetail(formId,CODE,MSG,rs.getString("id"));
            }
        }

        return failcount;


    }


    public void UpdateDetail(int formId,String CODE,String MSG,String id){


        String updateSql = "";
        if ("S".equals(CODE) && StringUtils.isNotEmpty(id)){
            updateSql = "update formtable_main_"+formId+"_dt2 set issap = 0,fhxx = '"+MSG+"' where id = '"+id+"' ";
            logger.info("更新语句："+updateSql);
        }else if (StringUtils.isNotEmpty(id)){
            updateSql = "update formtable_main_"+formId+"_dt2 set issap = 1,fhxx = '"+MSG+"' where id = '"+id+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }



}
