//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.utils;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import java.text.SimpleDateFormat;
import java.util.*;

import com.icbc.api.internal.apache.http.impl.cookie.S;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.soa.workflow.request.Cell;
import weaver.soa.workflow.request.DetailTable;
import weaver.soa.workflow.request.MainTableInfo;
import weaver.soa.workflow.request.Property;
import weaver.soa.workflow.request.RequestInfo;
import weaver.soa.workflow.request.RequestService;
import weaver.soa.workflow.request.Row;
import weaver.workflow.request.RequestManager;

public class DataUtils {
    private static Logger logger = LoggerFactory.getLogger(DataUtils.class);

    public DataUtils() {
    }

    public static String ReturnBody(String code, String message, String requestId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("CODE", code);
        jsonObject.put("MESSAGE", message);
        jsonObject.put("OAID", requestId);
        return jsonObject.toString();
    }

    public static String ReturnRequest(String status, String reason) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("flag", status);
        jsonObject.put("msg", reason);
        return jsonObject.toString();
    }

    public static String ReturnRequestStatus(String status, String message, String requestStatus) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("flag", status);
        jsonObject.put("msg", message);
        jsonObject.put("requestStatus", requestStatus);
        return jsonObject.toString();
    }

    public static String checknullString(String check) {
        if (StringUtils.equals("null", check)) {
            return "";
        } else {
            return StringUtils.isNotEmpty(check) ? check : "";
        }
    }

    public static Property getProperty(String name, String value) {
        Property property = new Property();
        property.setName(name);
        property.setValue(value);
        return property;
    }

    public static void addDetailData(List<DetailTable> detailTables, String s, String detailId) throws Exception {
        logger.info("明细表列表--->{},{}", s, detailId);
        if (!StringUtils.isEmpty(s)) {
            DetailTable detailTable = new DetailTable();
            detailTable.setId(detailId);
            JSONArray datas = JSONArray.parseArray(s);
            Row[] r = new Row[datas.size()];

            for(int i = 0; i < datas.size(); ++i) {
                r[i] = new Row();
                r[i].setId(String.valueOf(i));
                JSONObject row = JSON.parseObject(datas.get(i).toString());
                List<Cell> cells = Lists.newArrayList();
                Iterator var9 = row.entrySet().iterator();

                while(var9.hasNext()) {
                    Map.Entry rowData = (Map.Entry)var9.next();
                    Cell c;
                    if (String.valueOf(rowData.getKey()).trim().endsWith("File")) {
                        c = new Cell();
                        c.setName(String.valueOf(rowData.getKey()));
                        String key = row.getString(rowData.getKey() + "Type");
                        c.setType("http:" + key);
                        c.setValue(String.valueOf(rowData.getValue()));
                        cells.add(c);
                        logger.info("file-->{},type--->{}", rowData.getValue(), key);
                    } else {
                        c = new Cell();
                        c.setName(String.valueOf(rowData.getKey()));
                        c.setValue(String.valueOf(rowData.getValue()));
                        cells.add(c);
                    }
                }

                r[i].setCell((Cell[])((Cell[])((Cell[])((Cell[])cells.toArray(new Cell[0])))));
            }

            detailTable.setRow(r);
            detailTables.add(detailTable);
        }

    }

    public static JSONObject getDetailData(JSONObject maintable, DetailTable[] detailTables) {
        JSONObject formData = new JSONObject();
        formData.put("maindata", maintable);
        int i = 0;

        while(i < detailTables.length) {
            JSONArray jsonArray = new JSONArray();

            for(int j = 0; j < detailTables[i].getRowCount(); ++j) {
                Cell[] cells = detailTables[i].getRow(j).getCell();
                JSONObject jsonObject = new JSONObject();
                Cell[] var8 = cells;
                int var9 = cells.length;

                for(int var10 = 0; var10 < var9; ++var10) {
                    Cell c = var8[var10];
                    jsonObject.put(c.getName(), c.getValue());
                }

                jsonArray.add(jsonObject);
            }

            switch (detailTables[i].getId()) {
                case "1":
                    formData.put("maindataChange", jsonArray);
                case "2":
                    formData.put("detail1", jsonArray);
                case "3":
                    formData.put("detail2", jsonArray);
                case "4":
                    formData.put("detail2Change", jsonArray);
                case "5":
                    formData.put("detail3", jsonArray);
                case "6":
                    formData.put("detail3Change", jsonArray);
                case "7":
                    formData.put("detail4", jsonArray);
                case "8":
                    formData.put("detail4Change", jsonArray);
                default:
                    ++i;
            }
        }

        return formData;
    }

    public static String getDescription(String code, String name) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String sql = "SELECT * FROM uf_middle WHERE code = '" + code + "' ";
        RecordSet rs = new RecordSet();
        rs.execute(sql);
        return rs.next() ? rs.getString("workflowname") + "-" + name + "-" + sdf.format(new Date()) : " ";
    }

    public static Map getMainDataByRequest(RequestInfo requestInfo){
        Property[] pro = requestInfo.getMainTableInfo().getProperty();
        Map maintable = new HashMap();
        String sql2;
        for(int i = 0; i < pro.length; ++i) {
            String name = pro[i].getName();
            sql2 = pro[i].getValue();
            maintable.put(name, sql2);
        }
        return maintable;
    }

    public static Map getDetailDataByRequest(RequestInfo requestInfo){
        DetailTable[] detailTable = requestInfo.getDetailTableInfo().getDetailTable();
        Map<String, List<Map<String, String>>> detailtable = new HashMap(detailTable.length);
        //Map<String, Map<String, String>> detailtable = new HashMap(detailTable.length);
        logger.info("明细表长度-->{}",detailTable.length);
        for(int j = 0; j < detailTable.length; ++j) {
            if (detailTable[j].getRowCount() != 0) {
                List<Map<String, String>> detailData = new LinkedList<>();
                //Map<String, String> detaildata = new HashMap(detailTable[j].getRowCount());

                int count = 0;
                while(count < detailTable[j].getRowCount()) {
                    Cell[] cells = detailTable[j].getRow(count).getCell();

                    Cell[] var11 = cells;
                    int var12 = cells.length;

                    Map<String,String> detailrows = new HashMap<>();
                    for(int var13 = 0; var13 < var12; ++var13) {
                        Cell c = var11[var13];
                        logger.info("cell size-->{},{}", c.getName(), c.getValue());
                        detailrows.put(c.getName(), c.getValue());
                    }
                    detailData.add(detailrows);

                    ++count;
                }

                detailtable.put("detailtable" + (j + 1), detailData);
            }
            logger.info(detailtable.toString());
        }
        return detailtable;
    }

    public static void Update(int formId,String CODE,String MSG,String requestId){
        String updateSql = "";
        if ("S".equals(CODE)){
            updateSql = "update formtable_main_"+formId+" set issap = 0,fhxx = '"+MSG+"' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }else {
            updateSql = "update formtable_main_"+formId+" set issap = 1,fhxx = '"+MSG+"' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }

    public static void UpdateInvoice(int formId,String CODE,String MSG,String requestId){
        String updateSql = "";
        if ("S".equals(CODE)){
            updateSql = "update formtable_main_"+formId+" set isResult = 0,message = '"+MSG+"' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }else {
            updateSql = "update formtable_main_"+formId+" set isResult = 1,message = '"+MSG+"' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }

    public static void UpdateByCount(int formId,String requestId,int count){
        String updateSql = "";
        if (count == 0){
            updateSql = "update formtable_main_"+formId+" set issap = 0,fhxx = '创建成功' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }else {
            updateSql = "update formtable_main_"+formId+" set issap = 1,fhxx = '"+count+"条数据创建失败' where requestid = '"+requestId+"' ";
            logger.info("更新语句："+updateSql);
        }

        new RecordSet().execute(updateSql);
    }

    public static JSONObject getparam(){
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
        return param;
    }

    public static void InsertCallSAP(String request,String reponse,String CODE,String url,String workflowid)throws Exception{
        String sfcg = "S".equals(CODE)? "0":"1";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String InsertSql = "insert into uf_saplog (url,sfcg,request,reponse,time,bz) values " +
                "('"+url+"','"+sfcg+"','"+request+"','"+reponse+"','"+sdf.format(new Date())+"','"+workflowid+"')";
        logger.info(InsertSql);
        new RecordSet().execute(InsertSql);
    }
}
