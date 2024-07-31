package com.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.icbc.api.internal.apache.http.impl.cookie.S;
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

public class CreatePurchaseService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("采购申请创建传入SAP");
        try{
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF009");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            List<Map<String, String>> detail1 = detailtable.get("detailtable1");

            String workFlowId = requestInfo.getWorkflowid();

            boolean re = getDetail(detail1,formId,requestInfo.getRequestid(),accountconfig,apiCode,requestInfo.getWorkflowid(),maintable);
            if (re){
                return Action.SUCCESS;
            }else {
                return Action.FAILURE_AND_CONTINUE;
            }
        }catch (Exception e){
            logger.error(e.toString());
        }

        return result;
    }

    public boolean getDetail(List<Map<String, String>> detail1,int formId,String requestId,Map<String,String> accountconfig,
                             Map<String,String> apiCode,String workflowid,Map maintable)throws Exception{
        int failCount = 0;
        JSONObject param = DataUtils.getparam();
        JSONArray IT_INPUT = new JSONArray();
        for (Map<String, String> item : detail1) {
            JSONObject out = new JSONObject();
            item.forEach((k,v)->{
                if (StringUtils.isAllUpperCase(k)){
                    out.put(k,v);
                }
            });
            out.put("BSART", maintable.get("BSART"));
            out.put("WERKS", item.get("WERKS"));
            //零部件
            if ("212".equals(workflowid)){
                out.put("TXZ01",item.get("TXZ01"));
                out.put("KNTTP", maintable.get("KNTTP"));
                out.put("BSART", item.get("BSART"));
                out.put("PREIS", item.get("zje"));
            }
            //研发
            if ("245".equals(workflowid)){
                out.put("PS_POSID",item.get("PS_POSID"));
                out.put("WERKS",maintable.get("WERKS"));
                out.put("EPSTP",item.get("EPSTP"));
            }
            //服务型请购
            if ("247".equals(workflowid)){
                out.put("PS_POSID",item.get("PS_POSID"));
            }
            //固定资产
            if ("249".equals(workflowid)){
                out.put("ANLN1",item.get("ANLN1"));
                out.put("TXZ01",item.get("TXZ01"));
            }
            IT_INPUT.add(out);
        }
        param.put("IT_INPUT",IT_INPUT);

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

        JSONArray ET_RETURN = reponseobj.getJSONArray("ET_RETURN");
        if (ET_RETURN != null){
            JSONObject ITEM = (JSONObject) ET_RETURN.get(0);
            String MSG = ITEM.getString("MESSAGE_V2");
            String CODE = ITEM.getString("TYPE");
            DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),workflowid);
            if (!"S".equals(CODE)){
                MSG = ITEM.getString("MESSAGE");
                UpdateMain(formId,CODE,requestId,MSG);
                return false;
            }else {
                MSG = ITEM.getString("MESSAGE");
                UpdateMain(formId,CODE,requestId,MSG);
                return true;
            }

        }
        return false;
    }

//    public void UpdateDetail(int formId,String CODE,String MSG,String requestId,String TXZ01){
//        String mainId = "";
//        String checkSql = "select id from formtable_main_"+formId+" where requestid = '"+requestId+"' ";
//        logger.info(checkSql);
//        RecordSet rs = new RecordSet();
//        rs.execute(checkSql);
//        while (rs.next()){
//            mainId = rs.getString("id");
//        }
//
//        String updateSql = "";
//        if ("S".equals(CODE) && StringUtils.isNotEmpty(mainId)){
//            updateSql = "update formtable_main_"+formId+"_dt1 set issap = 0,fhxx = '"+MSG+"' where mainid = '"+mainId+"' and TXZ01 = '"+TXZ01+"' ";
//            logger.info("更新语句："+updateSql);
//        }else if (StringUtils.isNotEmpty(mainId)){
//            updateSql = "update formtable_main_"+formId+"_dt1 set issap = 1,fhxx = '"+MSG+"' where mainid = '"+mainId+"' and TXZ01 = '"+TXZ01+"'  ";
//            logger.info("更新语句："+updateSql);
//        }
//
//        rs.execute(updateSql);
//    }

    public void UpdateMain(int formId,String CODE,String requestId,String fhxx){


        String updateSql = "";
        if ("S".equals(CODE)){
            updateSql = "update formtable_main_"+formId+" set issap = 0,fhxx = '"+fhxx+"' where requestId = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }else{
            updateSql = "update formtable_main_"+formId+" set issap = 1,fhxx = '"+fhxx+"' where requestId = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }

    public static void main(String[] args) {
        String s = "PS_POSID";
        System.out.println(StringUtils.isAllUpperCase(s));
    }
}
