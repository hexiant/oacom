package com.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class PriceService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("销售订单回传SAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF006");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            List<Map<String, String>> detail1 = detailtable.get("detailtable1");


            JSONObject param = DataUtils.getparam();
            String lx = "0".equals(maintable.get("tjlx"))? "905":"305";
            param.put("IV_KOTABNR",lx);
            JSONArray INPUT = getDetailParam(detail1,maintable);
            param.put("IT_INPUT",INPUT);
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
            DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),requestInfo.getWorkflowid());
            if ("S".equals(CODE)){
                DataUtils.Update(formId,CODE,MSG,requestInfo.getRequestid());
                return Action.SUCCESS;
            }else {
                DataUtils.Update(formId,CODE,MSG,requestInfo.getRequestid());
                requestInfo.getRequestManager().setMessagecontent(MSG);
                return Action.FAILURE_AND_CONTINUE;
            }
        }catch (Exception e){
            System.out.println(e.toString());
        }
        return result;
    }

    public JSONArray getDetailParam(List<Map<String, String>> detail1,Map maintable){
        JSONArray INPUT = new JSONArray();
        detail1.forEach(item->{
            JSONObject json = new JSONObject();
            json.put("KAPPL","V");
            String tjlx = getTJLX(item.get("tjlx"));

            json.put("KSCHL",tjlx);
            json.put("VKORG",maintable.get("xszz"));
            json.put("VTWEG",maintable.get("fxqd"));
            json.put("KUNNR",maintable.get("kh"));
            json.put("MATNR",item.get("wlbh"));
            json.put("KBETR",item.get("je"));
            json.put("WAERK",item.get("hb"));
            json.put("KPEIN",item.get("sl"));
            json.put("MEINS",item.get("jbdw"));
            json.put("ZYXQC",item.get("yxksrq"));
            json.put("ZYXQZ",item.get("yxjsrq"));
            json.put("KMEIN",item.get("xsdw"));
            json.put("KDMAT",item.get("khwl"));

            INPUT.add(json);
        });

        return INPUT;

    }
    public String getTJLX(String tjlx){
        String lx = "";
        switch (tjlx){
            case "0":
                return "ZBOS";
            case "1":
                return "ZPB1";
            case "2":
                return "ZPI1";
            case "3":
                return "ZPR2";
            case "4":
                return "ZPRP";
        }
        return lx;
    }

}
