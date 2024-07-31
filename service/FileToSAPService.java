package com.service;

import cn.hutool.http.HttpRequest;
import com.Scheduled.MaterialSyn;
import com.Scheduled.SupplierSyn;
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

public class FileToSAPService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        String result = Action.FAILURE_AND_CONTINUE;
        FileUtils fileUtils = new FileUtils();
        logger.info("文件方式同步SAP公共类");
        try {
            Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            String workflowid = requestInfo.getWorkflowid();
            Map<String,String> funname = DataUtil.getfunname(workflowid);
            logger.info(funname.get("sapname"));
            Map<String,String> apiCode = DataUtil.getAPICode(funname.get("sapname"));
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());


            JSONObject param = DataUtils.getparam();
            String file = fileUtils.getFileBase64(maintable);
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

            if ("S".equals(CODE)){
                String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
                DataUtils.Update(formId,CODE,MSG,requestInfo.getRequestid());
                if ("226".equals(workflowid) || "227".equals(workflowid)){
                    SupplierSyn syn = new SupplierSyn();
                    syn.execute();
                }
                return Action.SUCCESS;
            }else {
                String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
                DataUtils.Update(formId,CODE,MSG,requestInfo.getRequestid());
                requestInfo.getRequestManager().setMessagecontent(MSG);
                return Action.FAILURE_AND_CONTINUE;
            }

        }catch (Exception e){
            logger.error(e.toString());
        }
        return result;
    }
}
