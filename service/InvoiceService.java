package com.service;

import cn.hutool.core.collection.CollectionUtil;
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

/**
 * description
 *
 * @author 09076715 2023/12/22 17:18
 */
public class InvoiceService extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public String execute(RequestInfo requestInfo) {
		logger.info("发票校验");
		try {
			//根据工作流id获取配置信息（账号，密码，地址）
			Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
			//根据调用SAP函数获取zrfcid
			Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF037");
			//获取流程主表和明细表数据
			Map maintable = DataUtils.getMainDataByRequest(requestInfo);
			Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
			logger.info("maintable->{}",maintable);
			logger.info("detailtable->{}",detailtable);

			String isCheck = (String) maintable.get("isCheck");
			String isResult = (String) maintable.get("isResult");
			logger.info("isCheck-->{}",isCheck);
			if ("1".equals(isCheck) || "0".equals(isResult)){
				return Action.SUCCESS;
			}

			//获取明细表2数据
			List<Map<String, String>> detail3 = detailtable.get("detailtable3");


			//获取当前流程对应表名
			int formId = Math.abs(requestInfo.getRequestManager().getFormid());

			JSONObject param = new JSONObject();
			JSONObject IS_INPUT = new JSONObject();
			IS_INPUT.put("BLDAT",maintable.get("gzrq"));
			IS_INPUT.put("BUDAT",maintable.get("gzrq"));
			IS_INPUT.put("RMWWR",maintable.get("RMWWR"));
			IS_INPUT.put("WAERS",maintable.get("WAERS"));
			IS_INPUT.put("BUKRS",maintable.get("BUKRS"));
			IS_INPUT.put("SGTXT",maintable.get("SGTXT"));
			IS_INPUT.put("WMWST",maintable.get("WMWST"));
			param.put("IS_INPUT",IS_INPUT);

			JSONArray IT_INPUT = new JSONArray();
			if (detail3!=null){
				int i = 1;
				for (Map<String, String> map : detail3) {
					JSONObject json = new JSONObject();
					json.put("RBLGP",String.valueOf(i));
					json.put("EBELN",map.get("EBELN").replace("<br>","").replace("&nbsp;",""));
					json.put("EBELP",map.get("EBELP"));
					json.put("WRBTRS",map.get("WRBTRS"));
					json.put("MENGE",map.get("MENGE"));
					json.put("BSTME",map.get("BSTME"));
					json.put("MBLNR",map.get("MBLNR"));
					json.put("MJAHR",map.get("MJAHR"));
					json.put("ZEILE",map.get("ZEILE"));
					IT_INPUT.add(json);
					i++;
				}
			}
			param.put("IT_INPUT",IT_INPUT);


			//打印入参
			logger.info("传入参数-->{}", param);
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
			String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
			DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),requestInfo.getWorkflowid());
			if ("S".equals(CODE)){
				DataUtils.UpdateInvoice(formId,CODE,MSG,requestInfo.getRequestid());
				return Action.SUCCESS;
			}else {
				DataUtils.UpdateInvoice(formId,CODE,MSG,requestInfo.getRequestid());
				requestInfo.getRequestManager().setMessagecontent(MSG);
				return Action.FAILURE_AND_CONTINUE;
			}
		}catch (Exception e){
			logger.error(e.toString());
		}
		return super.execute(requestInfo);
	}
}
