package com.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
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
public class InvoiceDateService extends BaseAction {
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public String execute(RequestInfo requestInfo) {
		logger.info("发票校验");
		try {
			//根据工作流id获取配置信息（账号，密码，地址）
			Map<String,String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
			//根据调用SAP函数获取zrfcid
			Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF019");
			//获取流程主表和明细表数据
			Map maintable = DataUtils.getMainDataByRequest(requestInfo);
			Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
			logger.info("maintable->{}",maintable);
			logger.info("detailtable->{}",detailtable);

			String isCheck = (String) maintable.get("isCheck");
			String isResult = (String) maintable.get("isResult");
			logger.info("isCheck-->{}",isCheck);
			if ("1".equals(isCheck)){
				return Action.SUCCESS;
			}
			String isCall = (String) maintable.get("iscall");
			if (!"0".equals(isCall)){
				return Action.SUCCESS;
			}

			//获取明细表2数据
			List<Map<String, String>> detail3 = detailtable.get("detailtable3");

			List<Map<String, String>> detail1 = detailtable.get("detailtable1");


			//获取当前流程对应表名
			int formId = Math.abs(requestInfo.getRequestManager().getFormid());

			JSONObject param = new JSONObject();
			JSONObject IT_OUT = new JSONObject();

			IT_OUT.put("BUDAT",maintable.get("qzrq"));
			IT_OUT.put("WAERS",maintable.get("WAERS"));
			IT_OUT.put("BUKRS",maintable.get("BUKRS"));
			IT_OUT.put("SGTXT",maintable.get("SGTXT"));
			IT_OUT.put("LIFNR",maintable.get("LIFNR"));

			param.put("IT_OUT",IT_OUT);

			JSONArray IT_ITEM = new JSONArray();
			if (detail3!=null){
				int i = 1;
				for (Map<String, String> map : detail3) {
					JSONObject json = new JSONObject();
					json.put("BELNR",map.get("EBELN"));
					json.put("WRBTRS",map.get("WRBTRS"));
					json.put("MJAHR",map.get("MJAHR"));
					IT_ITEM.add(json);
					i++;
				}
			}
			param.put("IT_ITEM",IT_ITEM);


			JSONArray IT_ITEMF = new JSONArray();
			if (detail1!=null){
				int i = 1;
				for (Map<String, String> map : detail1) {
					JSONObject json = new JSONObject();
					json.put("KUNNR",map.get("hpkhhc"));
					json.put("SGTXT",map.get("pjhm"));
					json.put("WRBTR",map.get("je"));
					json.put("RSTGR",map.get("RSTGR"));
					IT_ITEMF.add(json);
					i++;
				}
			}
			param.put("IT_ITEMF",IT_ITEMF);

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
			DataUtils.InsertCallSAP(param.toString(),reponse,CODE,accountconfig.get("url"),requestInfo.getRequestid());
			if ("S".equals(CODE)){
				String updateSql = "update formtable_main_277 set iscall = 1 where requestid = '"+requestInfo.getRequestid()+"' ";
				new RecordSet().execute(updateSql);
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
