package com.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.icbc.api.internal.apache.http.impl.cookie.S;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class VoucherService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public VoucherService() {
    }

    public String execute(RequestInfo requestInfo) {
        String result = "0";
        this.logger.info("会计凭证传入SAP");

        try {
            Map<String, String> accountconfig = DataUtil.getAccount(requestInfo.getWorkflowid());
            Map<String, String> apiCode = DataUtil.getAPICode("ZFG_OA_IF001");
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            this.logger.info("maintable->{}", maintable);
            this.logger.info("detailtable->{}", detailtable);
            String workFlowId = requestInfo.getWorkflowid();
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            List<Map<String, String>> detail1 = (List)detailtable.get("detailtable1");
            JSONObject param = this.getParam(workFlowId, maintable, requestInfo.getRequestid(), detail1);
            this.logger.info("传入参数-->{}", param.toString());
            String reponse = ((HttpRequest)((HttpRequest)HttpRequest.post((String)accountconfig.get("url")).basicAuth((String)accountconfig.get("username"), (String)accountconfig.get("password")).header("sndprn", "OA")).header("zrfcid", (String)apiCode.get("code"))).body(param.toString()).execute().body();
            this.logger.info("返回结果：" + reponse);
            JSONObject reponseobj = JSONObject.parseObject(reponse);
            String CODE = reponseobj.getJSONObject("ES_RET").getString("CODE");
            String MSG = reponseobj.getJSONObject("ES_RET").getString("MSG");
            DataUtils.InsertCallSAP(param.toString(), reponse, CODE, (String)accountconfig.get("url"), requestInfo.getWorkflowid());
            if ("S".equals(CODE)) {
                DataUtils.Update(formId, CODE, MSG, requestInfo.getRequestid());
                return "1";
            } else {
                DataUtils.Update(formId, CODE, MSG, requestInfo.getRequestid());
                requestInfo.getRequestManager().setMessagecontent(MSG);
                return "0";
            }
        } catch (Exception var15) {
            this.logger.error(var15.toString());
            return result;
        }
    }

    public JSONObject getParam(String workFlowId, Map main, String requestId, List<Map<String, String>> detail1) {
        JSONObject param = new JSONObject();
        JSONObject REQ = new JSONObject();
        REQ.put("REQKEYID", "");
        REQ.put("BUSINESSID", "");
        REQ.put("MESSAGEID", "");
        REQ.put("SNDPRN", "");
        REQ.put("RCVPRN", "");
        REQ.put("REQUSER", "");
        REQ.put("NOTE1", "");
        REQ.put("NOTE2", "");
        REQ.put("NOTE3", "");
        param.put("IS_REQ", REQ);
        JSONArray OUT;
        JSONObject item;
        if ("209".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("LIFNR", "");
            item.put("KUNNR", main.get("gysbm"));
            item.put("WRBTR", main.get("je"));
            item.put("YHKM", main.get("yhkm"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "M02");
        } else if ("203".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("KUNNR", main.get("khbh"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "M06");
        } else if ("205".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("KUNNR", main.get("khbh"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "M16");
        } else if ("206".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("LIFNR", main.get("gysbm"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "P04");
        } else if ("202".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("YHKM", main.get("yhkm"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "S06");
        } else if ("210".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("LIFNR", main.get("gysbm"));
            item.put("WRBTR", main.get("je1"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "P10");
        } else if ("85".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("YHKM", main.get("yhkm"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            item.put("KOSTL", main.get("cbzx"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "Y15");
        } else if ("214".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("YHKM", main.get("yhkm"));
            item.put("WRBTR", main.get("je"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("BZ", main.get("bm"));
            item.put("BSART", main.get("cglx"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "G13");
        } else if ("207".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("gsdm"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("YHKM", main.get("yhkm"));
            item.put("WRBTR", main.get("jkje"));
            item.put("WAERS", "CNY");
            item.put("BKTXT", main.get("wb"));
            item.put("SGTXT", main.get("wb"));
            item.put("KUNNR", main.get("sapygbh"));
            item.put("BZ", main.get("bm"));
            if (main.get("jklx") != null && main.get("jklx").equals("0")) {
                item.put("RSTGR", "107");
            } else {
                item.put("RSTGR", "109");
            }

            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "C01");
        } else if ("208".equals(workFlowId)) {
            OUT = new JSONArray();
            Iterator var15 = detail1.iterator();

            while(var15.hasNext()) {
                Map<String, String> s = (Map)var15.next();
                JSONObject item2 = new JSONObject();
                item2.put("BUKRS", main.get("gsdm"));
                item2.put("BUDAT", main.get("gzrq"));
                item2.put("zwrbtr", main.get("je"));
                item2.put("WAERS", "CNY");
                item2.put("BKTXT", main.get("wb"));
                item2.put("RSTGR", main.get("yydm"));
                item2.put("ZKKJE", main.get("yjk"));
                item2.put("zyhkm", main.get("yhkm"));
                item2.put("KUNNR", main.get("jkr1"));
                item2.put("yhkm", s.get("bxmx2"));
                item2.put("BZ", main.get("bm"));
                item2.put("KOSTL", s.get("cbzx"));
                item2.put("wrbtr", s.get("je"));
                item2.put("POSID", s.get("sapxmbh"));
                item2.put("SGTXT", s.get("wb"));
                item2.put("ZSQR", this.getHRName(String.valueOf(main.get("sqr"))));
                OUT.add(item2);
            }

            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "C02");
        } else if ("231".equals(workFlowId) || "270".equals(workFlowId)) {
            OUT = new JSONArray();
            item = new JSONObject();
            item.put("BUKRS", main.get("BUKRS"));
            item.put("LIFNR", main.get("LIFNR"));
            item.put("YHKM", main.get("HKONT"));
            item.put("WRBTR", main.get("WEBTR"));
            item.put("WAERS", main.get("WAERS"));
            item.put("BUDAT", main.get("gzrq"));
            item.put("BKTXT", main.get("bz"));
            item.put("UMSKZ", main.get("tbzzbs"));
            OUT.add(item);
            param.put("IT_OUT", OUT);
            param.put("IV_TYPE", "C25");
            JSONArray IT_ITEMF = new JSONArray();
            if (detail1 != null) {
                Iterator var14 = detail1.iterator();

                while(var14.hasNext()) {
                    Map<String, String> map = (Map)var14.next();
                    JSONObject items = new JSONObject();
                    items.put("KUNNR", map.get("fkkm1"));
                    items.put("UMSKZ", map.get("pjlx"));
                    items.put("SGTXT", map.get("xmwb"));
                    items.put("WRBTR", map.get("je"));
                    items.put("RSTGR", map.get("yydm"));
                    IT_ITEMF.add(items);
                }
            }

            param.put("IT_ITEMF", IT_ITEMF);
        }

        return param;
    }

    public String getHRName(String id) {
        String sql = "select * from hrmresource where id = " + id + " ";
        RecordSet rs = new RecordSet();
        rs.execute(sql);

        String name;
        for(name = ""; rs.next(); name = rs.getString("lastname")) {
        }

        return name;
    }

    public static void main(String[] args) {
        String param = "{\"IV_TYPE\":\"M02\",\"IS_REQ\":{\"NOTE2\":\"\",\"MESSAGEID\":\"\",\"NOTE3\":\"\",\"RCVPRN\":\"\",\"REQUSER\":\"\",\"REQKEYID\":\"\",\"BUSINESSID\":\"\",\"SNDPRN\":\"\",\"NOTE1\":\"\"},\"IT_OUT\":[{\"BUKRS\":\"1000\",\"BKTXT\":\"2121\",\"WAERS\":\"CNY\",\"WRBTR\":\"2121\",\"YHKM\":\"0010010001\",\"LIFNR\":\"10001\",\"BUDAT\":\"2023-10-03\",\"SGTXT\":\"2121\"}]}";
        String reponse = ((HttpRequest)((HttpRequest)HttpRequest.post("http://192.168.8.12:8002/sap/zrestsrv/zrestful").basicAuth("sapoa", "init01").header("sndprn", "OA")).header("zrfcid", "OA003")).body(param.toString()).execute().body();
        System.out.println(reponse);
    }
}
