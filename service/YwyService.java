package com.service;

import com.sap.db.comunication.protocol.LOB;
import com.utils.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.docx4j.wml.P;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

import java.util.List;
import java.util.Map;

public class YwyService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        try {
            Map maintable = DataUtils.getMainDataByRequest(requestInfo);
            Map<String, List<Map<String, String>>> detailtable = DataUtils.getDetailDataByRequest(requestInfo);
            logger.info("maintable->{}",maintable);
            logger.info("detailtable->{}",detailtable);
            int formId = Math.abs(requestInfo.getRequestManager().getFormid());
            List<Map<String, String>> detail1 = detailtable.get("detailtable1");

            String ywyid = "";
            String ywy = String.valueOf(maintable.get("ywy"));
            String selectSql = "select * from hrmresource where lastname = '"+ywy+"' ";
            logger.info(selectSql);
            RecordSet rs = new RecordSet();
            rs.execute(selectSql);
            while (rs.next()){
                ywyid = rs.getString("id");
            }

            if (StringUtils.isNotEmpty(ywyid)){
                String updateSql = "update formtable_main_"+formId+" set ywymc = '"+ywyid+"' where requestid = '"+requestInfo.getRequestid()+"' ";
                rs.execute(updateSql);
                logger.info(updateSql);
            }


            String checkSql = "select * from formtable_main_"+formId+" where requestid = '"+requestInfo.getRequestid()+"' ";
            logger.info(checkSql);

            rs.execute(checkSql);
            while (rs.next()){
                String hzje = rs.getString("hzje");
                //如果是负数
                if (hzje.endsWith("-")){
                    hzje = hzje.replaceAll("-","");
                    hzje = "-".concat(hzje);

                    String updateSql = "update formtable_main_"+formId+" set zrzje = '"+hzje+"' where requestid = "+requestInfo.getRequestid()+" ";
                    logger.info(updateSql);
                    new RecordSet().execute(updateSql);
                }else {
                    String updateSql = "update formtable_main_"+formId+" set zrzje = '"+hzje+"' where requestid = "+requestInfo.getRequestid()+" ";
                    logger.info(updateSql);
                    new RecordSet().execute(updateSql);
                }
            }



        }catch (Exception e){
            logger.error(e.toString());
        }

        return Action.SUCCESS;
    }


    public static void main(String[] args) {
        try {
            String hzje = "1336.01-";
            //如果是负数
            if (hzje.endsWith("-")){
                hzje = hzje.replaceAll("-","");
                hzje = "-".concat(hzje);


                System.out.println(hzje);
            }
        }catch (Exception e){
            System.out.println(e);
        }
    }
}
