package com.loan.web;

import com.alibaba.fastjson.JSONObject;
import com.api.BaseAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.Map;

/**
 * 标题设置action
 * */
@Path("/workflow/loan")
public class LoanAction extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());


    /**
     * 标题设置
     * */
    @GET
    @Path("/PushLoan")
    @Produces(MediaType.TEXT_PLAIN)
    public String getCondition(@Context HttpServletRequest request, @Context HttpServletResponse response){
        Map<String,Object> apidatas = new HashMap<String,Object>();
        logger.info("发起销售单");
        try{
            apidatas.put("api_status", true);
            apidatas.put("api_errormsg", "success");
        }catch(Exception e){
            //异常处理
            logger.info(e.getMessage());
            e.printStackTrace();
            apidatas.put("api_status", false);
            apidatas.put("api_errormsg", "catch exception : " + e.getMessage());
        }
        //数据转换
        return JSONObject.toJSONString(apidatas);
    }
}