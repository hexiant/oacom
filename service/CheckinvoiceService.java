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

public class CheckinvoiceService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        logger.info("采购发票验证传SAP");
        try {
            //根据工作流id获取配置信息（账号，密码，地址）
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            //根据调用SAP函数获取zrfcid
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF013");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);

            //获取明细表2数据
            List<Map<String, String>> detail2 = detailtable.get("detailtable2");

            //调用getParam方法获取传入SAP参数
            JSONObject param = getParam(maintable,detail2);
            //获取当前流程对应表名
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());

            //打印入参
            logger.info("传入参数-->{}",param.toString());
            //调用SAP接口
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
            String MSG = reponseobj.getJSONObject("ES_RET").getString("KEY1");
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
            logger.error(e.toString());
        }
        return super.execute(requestInfo);
    }

    public JSONObject getParam (Map main,List<Map<String, String>> detail2){
        //组装入参
        JSONObject param = DataUtils.getparam();
        //组装IS_INPUT
        JSONObject IS_INPUT = new JSONObject();
        //从主表取值
        IS_INPUT.put("BLDAT",main.get("BLDAT"));
        IS_INPUT.put("BUDAT",main.get("BUDAT"));
        IS_INPUT.put("RMWWR",main.get("RMWWR"));
        IS_INPUT.put("WAERS",main.get("WAERS"));
        IS_INPUT.put("BUKRS",main.get("BUKRS"));
        IS_INPUT.put("SGTXT",main.get("SGTXT"));
        IS_INPUT.put("WMWST",main.get("WMWST"));
        param.put("IS_INPUT",IS_INPUT);

        //组装IT_INPUT
        JSONArray IT_INPUT = new JSONArray();
        //循环明细2数据放入IT_INPUT
        for (Map<String, String> de2 : detail2) {
            JSONObject item = new JSONObject();
            de2.forEach((k,v)->{
                item.put(k,v);
            });

            IT_INPUT.add(item);
        }

        param.put("IT_INPUT",IT_INPUT);


        return param;

    }
}
