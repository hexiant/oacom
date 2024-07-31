package com.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jcraft.jsch.MAC;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class SettleService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        logger.info("供应商清账传SAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF019");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());

            List<Map<String, String>> detail2 = detailtable.get("detailtable2");
            List<Map<String, String>> detail1 = detailtable.get("detailtable1");

            JSONObject param = DataUtils.getparam();
            JSONArray IT_OUT = new JSONArray();
            JSONObject item = new JSONObject();
            item.put("BUKRS", maintable.get("BUKRS"));
            item.put("BKTXT", maintable.get("BKTXT"));
            item.put("WAERS", maintable.get("WAERS"));
            item.put("BELNR", maintable.get("BELNR"));
            item.put("GJAHR", maintable.get("GJAHR"));
//            item.put("LIFNR", maintable.get("LIFNR"));
//            item.put("HKONT", maintable.get("HKONT"));
//            item.put("WRBTR", maintable.get("WEBTR"));
            item.put("RSTGR", maintable.get("RSTGR"));
            item.put("SGTXT", maintable.get("bz"));
            item.put("BUDAT", maintable.get("qzrq"));
            IT_OUT.add(item);
            param.put("IT_OUT",IT_OUT);
            logger.info(String.valueOf(param));

            JSONArray IT_ITEM = new JSONArray();
            if (detail2 != null){
                for (Map<String, String> map : detail2) {
                    JSONObject items = new JSONObject();
                    items.put("WRBTR", StrUtil.isEmpty(map.get("WRBTR"))? "":map.get("WRBTR").replaceAll("-",""));
                    items.put("BELNR",map.get("BELNR"));
                    items.put("GJAHR",map.get("GJAHR"));
                    items.put("LIFNR",map.get("LIFNR"));
                    items.put("HKONT",map.get("HKONT"));
                    //items.put("WRBTR",map.get("WRBTR"));
                    IT_ITEM.add(items);
                }
            }
            param.put("IT_ITEM",IT_ITEM);

            JSONArray IT_ITEMF = new JSONArray();
            if (detail1 != null){
                for (Map<String, String> map : detail1) {
                    JSONObject items = new JSONObject();
                    items.put("KUNNR",map.get("hpkhh"));
                    items.put("UMSKZ",map.get("pjlx"));
                    items.put("SGTXT",map.get("pjhm"));
                    items.put("WRBTR",map.get("WEBTR"));
                    items.put("RSTGR",map.get("RSTGR"));

                    IT_ITEMF.add(items);
                }
            }
            param.put("IT_ITEMF",IT_ITEMF);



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
            logger.info(e.toString());
        }
        return result;
    }

    public String getPJLX(String code){
        switch (code){
            case "应收票据-支票":
                return "U";
            case "应收票据-商承":
                return "V";
            case "应收票据-银承":
                return "W";
            case "应收票据-云信":
                return "X";
            case "应收票据-其他票据":
                return "Y";
        }
        return "";
    }
}
