package com.service;

import cn.hutool.http.HttpRequest;
import com.Scheduled.MaterialSyn;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import com.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class CreateMaterialService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        FileUtils fileUtils = new FileUtils();
        logger.info("物料主数据传入SAP");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF005");
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);

            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            String file = fileUtils.getFileBase64(maintable);
            //拼接请求参数
            JSONObject param = new JSONObject();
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
            param.put("IS_XML_XSTRING",file);
            param.put("IV_TYPE","");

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
            if ("S".equals(CODE)){
                DataUtils.Update(formId,CODE,MSG,requestInfo.getRequestid());
                DataUtil.updateMaterialSyn();
                return Action.SUCCESS;
            }else {
                StringBuilder ErrorMsg= new StringBuilder();
                if (reponseobj.containsKey("ET_RETURN") && reponseobj.getJSONArray("ET_RETURN") != null){
                    JSONArray ET_RETURN = reponseobj.getJSONArray("ET_RETURN");

                    ET_RETURN.forEach(v -> {
                        JSONObject item = (JSONObject) v;
                        ErrorMsg.append(((JSONObject) v).getString("MESSAGE")).append(";");
                    });
                }
                DataUtils.Update(formId,CODE,ErrorMsg.toString(),requestInfo.getRequestid());
                requestInfo.getRequestManager().setMessagecontent(MSG);
                return Action.FAILURE_AND_CONTINUE;
            }

        }catch (Exception e){
            logger.info(e.toString());
        }

        return result;
    }
}
