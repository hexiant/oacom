package com.service;

import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class SAPHandleService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        logger.info("处理SAP人员信息");
        try {
            //获取流程主表和明细表数据
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());

            String name = (String) maintable.get("name");
            String CheckSql = "select * from hrmresource where lastname = '"+name+"' ";
            logger.info(CheckSql);
            RecordSet rs = new RecordSet();
            rs.execute(CheckSql);

            while (rs.next()){
                String updateSql = "update formtable_main_"+formId+" set tdr = '"+rs.getString("id")+"'  where requestid = '"+requestInfo.getRequestid()+"' ";
                logger.info(updateSql);
            }

        }catch (Exception e){
            logger.error(e.toString());
        }
        return Action.SUCCESS;
    }
}
