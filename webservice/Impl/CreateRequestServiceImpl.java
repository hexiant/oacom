//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.webservice.Impl;

import com.alibaba.fastjson.JSONObject;
import com.webservice.CreateRequestService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.soa.workflow.request.*;
import com.utils.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class CreateRequestServiceImpl implements CreateRequestService {
    private final Logger logger = LoggerFactory.getLogger(CreateRequestServiceImpl.class);

    @Override
    public String getData(String jsonStr) {
        try {
            logger.info("接口参数-->{}",jsonStr);
            SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            logger.info("接口开始时间："+sdf.format(System.currentTimeMillis()));
            JSONObject obj = JSONObject.parseObject(jsonStr);
            String code = obj.getString("workFlowId");
            String workCode = obj.getString("workCode");
            if(StringUtils.isEmpty(code) || StringUtils.isEmpty(workCode)){
                return DataUtils.ReturnRequest("F", "workFlowId和workCode不能为空");
            }

            JSONObject jsonData = obj.getJSONObject("formData");
            this.logger.info("CreateRequestOpenService-->外部系统发起OA流程 流程CODE->" + code + "申请人工号->" + workCode + "传入参数->" + jsonData);
            String requestid = this.CreateRequestInfo(code, workCode, jsonData);
            this.logger.info("创建流程结果-->{}", requestid);
            logger.info("接口结束时间："+sdf.format(System.currentTimeMillis()));
            if (Integer.parseInt(requestid)<0){
                return DataUtils.ReturnRequest("F", "创建失败");
            }
            return DataUtils.ReturnRequest("S",requestid);
        } catch (ClassCastException | NullPointerException e) {
            this.logger.error(e.toString());
            return DataUtils.ReturnRequest("F", "参数格式有误");
        } catch (Exception e) {
            this.logger.error(e.getMessage());
            return DataUtils.ReturnRequest("F", e.toString());
        }
    }

    public String CreateRequestInfo(String code, String workCode, JSONObject jsonData) throws Exception {
        //获取流程数据长度
        int size = jsonData.size() - 1;
        RequestInfo ri = new RequestInfo();
        RecordSet rs = new RecordSet();
        RecordSet configRs = new RecordSet();
        SimpleDateFormat sdf1= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String workFlowId = "";
        //获取中间表表位置配置
        String formConfigSql = "select * from uf_middle where code = '"+code+"' ";
        logger.info(formConfigSql);
        configRs.execute(formConfigSql);
        //将配置信息放进map里
        Map<String,String> formConfig = new HashMap<>();
        if (configRs.getCounts()==0){
            throw new Exception("不存在对应流程的配置表信息，请联系OA管理员");
        }
        while (configRs.next()){
            if (StringUtils.isEmpty(configRs.getString("formconfig"))){
                throw new Exception("不存在对应流程的配置表信息，请联系OA管理员");
            }
            String[] config = configRs.getString("formconfig").split(",");
            //循环每个key对应表的位置
            for (String s : config) {
                String[] form = s.split("-");
                if (form.length<2 || StringUtils.isEmpty(s)){
                    throw new Exception("流程的配置表信息有误，请联系OA管理员");
                }
                String formField = form[0];
                String formLocation = form[1];

                logger.info("formField-->{},formLocation-->{}",formField,formLocation);
                formConfig.put(formField,formLocation);
            }
            workFlowId = configRs.getString("workflowid");
        }

        //获取流程发起人信息
        logger.info("数据库1操作开始时间："+sdf1.format(System.currentTimeMillis()));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        this.logger.info("size-->{}", size);
        String sql = "SELECT ID,LASTNAME,SUBCOMPANYID1,JOBTITLE,DEPARTMENTID FROM HRMRESOURCE h WHERE h.workcode ='" + workCode + "' AND ROWNUM < 2 ";
        logger.info("sql-->{}",sql);
        rs.execute(sql);
        jsonData.getJSONObject("maindata").put("workCode", workCode);
        if (rs.getCounts()==0){
            throw new Exception("申请人工号不存在");
        }
        while(rs.next()) {
            ri.setCreatorid(rs.getString("ID"));
            logger.info(rs.getString("ID"));
            ri.setDescription(DataUtils.getDescription(code, rs.getString("LASTNAME")));
            ri.setWorkflowid(workFlowId);
            logger.info(workFlowId);
            ri.setRemindtype("0");
            ri.setRequestlevel("1");
            ri.setIsNextFlow("1");
            jsonData.getJSONObject("maindata").put("workName", rs.getString("ID"));
            jsonData.getJSONObject("maindata").put("workCompany", DataUtils.checknullString(rs.getString("SUBCOMPANYID1")));
            jsonData.getJSONObject("maindata").put("workDepartment", DataUtils.checknullString(rs.getString("DEPARTMENTID")));
            jsonData.getJSONObject("maindata").put("applyDate", sdf.format(new Date()));
        }
        logger.info("数据库1操作结束时间："+sdf1.format(System.currentTimeMillis()));
        this.logger.info("half success");



        //处理流程主表数据
        logger.info("流程主操作开始时间："+sdf1.format(System.currentTimeMillis()));
        logger.info(jsonData.toJSONString());
        MainTableInfo mainInfo = new MainTableInfo();
        JSONObject maindata = jsonData.getJSONObject("maindata");
        maindata.forEach((key, value) -> {
            if (String.valueOf(key).endsWith("File")) {
                this.logger.info("key--->{},{}", key, value);
                Property property = new Property();
                property.setName((String) key);
                String type = "http:" + jsonData.getJSONObject("maindata").getString(key + "Type");
                this.logger.info(type);
                property.setType(type);
                property.setValue(String.valueOf(value));
                mainInfo.addProperty(property);
            } else {
                logger.info("key->{},value->{}",key,value);
                mainInfo.addProperty(DataUtils.getProperty((String) key, String.valueOf(value)));
            }

        });
        logger.info("流程主操作结束时间："+sdf1.format(System.currentTimeMillis()));
        ri.setMainTableInfo(mainInfo);

        //判断是否处理明细表数据
        if (size == 0) {
            return (new RequestService()).createRequest(ri);
        } else {
            logger.info("流程明细表操作开始时间："+sdf1.format(System.currentTimeMillis()));
            DetailTableInfo detailInfo = new DetailTableInfo();
            List<DetailTable> list = new ArrayList<>();

            logger.info(jsonData.toJSONString());
            jsonData.forEach((k,v)->{
                try {
                    logger.info("value-->{}",v);
                    //排除maindata
                    if ("maindata".equals(k) || v == null){
                        return;
                    }

                    DataUtils.addDetailData(list, String.valueOf(v), formConfig.get(k));
                }catch (Exception e){
                    logger.info(e.toString());
                }
            });

            DetailTable[] dt = new DetailTable[size];
            for(int j = 0; j < list.size(); ++j) {
                dt[j] = list.get(j);
            }
            logger.info("流程明细表操作结束时间："+sdf1.format(System.currentTimeMillis()));
            detailInfo.setDetailTable(dt);
            ri.setDetailTableInfo(detailInfo);
            return (new RequestService()).createRequest(ri);

//            //处理明细表数据
//            logger.info("流程明细表操作开始时间："+sdf1.format(System.currentTimeMillis()));
//            DetailTableInfo detailInfo = new DetailTableInfo();
//            List<DetailTable> list = new ArrayList<>();
//            DataUtils.addDetailData(list, jsonData.getString("maindataChange"), "1");
//            for(int i = 1; i <= size; ++i) {
//                DataUtils.addDetailData(list, jsonData.getString("detail" + i), String.valueOf(i + i));
//                DataUtils.addDetailData(list, jsonData.getString("detail" + i + "Change"), String.valueOf(i + i + 1));
//            }
//            DetailTable[] dt = list.toArray(new DetailTable[size]);
//            for(int j = 0; j < list.size(); ++j) {
//                dt[j] = list.get(j);
//            }
//            logger.info("流程明细表操作结束时间："+sdf1.format(System.currentTimeMillis()));
//            detailInfo.setDetailTable(dt);
//            ri.setDetailTableInfo(detailInfo);
//            return (new RequestService()).createRequest(ri);
        }
    }



}
