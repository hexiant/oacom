package com.api;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.utils.DataUtil;
import com.utils.DataUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import java.util.Map;

@Path("/SAP/v1")
public class CheckService {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @GET
    @Path("/checkData")
    @Produces(MediaType.TEXT_PLAIN)
    public String test(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            String gysdm = request.getParameter("gysdm");
            String gsdm = request.getParameter("gsdm");
            logger.info("gysdm:"+gysdm);
            logger.info("gsdm:"+gsdm);

            Map<String,String> accountconfig = DataUtil.getAccount("248");
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF028");

            JSONObject param = DataUtils.getparam();
            param.put("IV_LIFNR",gysdm);
            param.put("IV_BUKRS",gsdm);

            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseJson = JSONObject.parseObject(reponse);
            if (reponseJson.containsKey("ET_OUT") && reponseJson.getJSONArray("ET_OUT") != null){
                JSONArray ET = reponseJson.getJSONArray("ET_OUT");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","200");
                jsonObject.put("message","");
                jsonObject.put("data",ET);
                return jsonObject.toString();
            }else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","500");
                jsonObject.put("message","无数据");
                jsonObject.put("data","");
                return jsonObject.toString();
            }
        }catch (Exception e){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("status","500");
            jsonObject.put("message",e.toString());
            jsonObject.put("data","");
            return jsonObject.toString();
        }
    }

    @GET
    @Path("/getCustomer")
    @Produces(MediaType.TEXT_PLAIN)
    public String getCustomer(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            String VBELN = request.getParameter("VBELN");
            String KUNNR = request.getParameter("KUNNR");
            logger.info("VBELN:"+VBELN);
            logger.info("KUNNR:"+KUNNR);

            Map<String,String> accountconfig = DataUtil.getAccount("");
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF030");

            JSONObject param = DataUtils.getparam();
            param.put("IV_VBELN",VBELN);
            param.put("IV_KUNNR",KUNNR);

            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseJson = JSONObject.parseObject(reponse);
            if (reponseJson.containsKey("ET_OUT") && reponseJson.getJSONArray("ET_OUT") != null){
                JSONArray ET = reponseJson.getJSONArray("ET_OUT");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","200");
                jsonObject.put("message","");
                jsonObject.put("data",ET);
                return jsonObject.toString();
            }else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","500");
                jsonObject.put("message","无数据");
                jsonObject.put("data","");
                return jsonObject.toString();
            }
        }catch (Exception e){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("status","500");
            jsonObject.put("message",e.toString());
            jsonObject.put("data","");
            return jsonObject.toString();
        }
    }

    @GET
    @Path("/getCustomer")
    @Produces(MediaType.TEXT_PLAIN)
    public String getMaterial(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            String VBELN = request.getParameter("VBELN");
            String KUNNR = request.getParameter("KUNNR");
            logger.info("VBELN:"+VBELN);
            logger.info("KUNNR:"+KUNNR);

            Map<String,String> accountconfig = DataUtil.getAccount("");
            Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF030");

            JSONObject param = DataUtils.getparam();
            param.put("IV_VBELN",VBELN);
            param.put("IV_KUNNR",KUNNR);

            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid",apiCode.get("code"))
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseJson = JSONObject.parseObject(reponse);
            if (reponseJson.containsKey("ET_OUT") && reponseJson.getJSONArray("ET_OUT") != null){
                JSONArray ET = reponseJson.getJSONArray("ET_OUT");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","200");
                jsonObject.put("message","");
                jsonObject.put("data",ET);
                return jsonObject.toString();
            }else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","500");
                jsonObject.put("message","无数据");
                jsonObject.put("data","");
                return jsonObject.toString();
            }
        }catch (Exception e){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("status","500");
            jsonObject.put("message",e.toString());
            jsonObject.put("data","");
            return jsonObject.toString();
        }
    }

    @GET
    @Path("/checkInvoice")
    @Produces(MediaType.TEXT_PLAIN)
    public String checkInvoice(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            logger.info("getContextPath:",request.getContextPath());
            logger.info("getPathInfo:",request.getPathInfo());
            logger.info("getQueryString:",request.getQueryString());
            String gysdm = request.getParameter("gysdm");
            String gsdm = request.getParameter("gsdm");
            String SDATE = request.getParameter("SDATE");
            String EDATE = request.getParameter("EDATE");
            logger.info("gsdm:"+gsdm);
            logger.info("gysdm:"+gysdm);
            logger.info("SDATE:"+SDATE);
            logger.info("EDATE:"+EDATE);

            Map<String,String> accountconfig = DataUtil.getAccount("248");
            //Map<String,String> apiCode = DataUtil.getAPICode("ZFG_OA_IF037");

            JSONObject param = new JSONObject();
            JSONObject IS_INPUT = new JSONObject();
            IS_INPUT.put("BUKRS",gsdm);
            IS_INPUT.put("LIFNR",gysdm);
            IS_INPUT.put("SDATE",SDATE);
            IS_INPUT.put("EDATE",EDATE);
            JSONArray ET_OUT = new JSONArray();
            param.put("IS_INPUT",IS_INPUT);
            param.put("ET_OUT",ET_OUT);



            logger.info("传入参数-->{}",param);
            String reponse = HttpRequest.post(accountconfig.get("url"))
                    .basicAuth(accountconfig.get("username"),accountconfig.get("password"))
                    .header("sndprn","OA")
                    .header("zrfcid","OA038")
                    .body(param.toString())
                    .execute()
                    .body();
            logger.info("返回结果："+reponse);

            JSONObject reponseJson = JSONObject.parseObject(reponse);
            if (reponseJson.containsKey("ET_OUT") && reponseJson.getJSONArray("ET_OUT") != null){
                JSONArray ET = reponseJson.getJSONArray("ET_OUT");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","200");
                jsonObject.put("message","");
                jsonObject.put("data",ET);
                return jsonObject.toString();
            }else {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status","500");
                jsonObject.put("message","无数据");
                jsonObject.put("data","");
                return jsonObject.toString();
            }
        }catch (Exception e){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("status","500");
            jsonObject.put("message",e.toString());
            jsonObject.put("data","");
            return jsonObject.toString();
        }
    }
}
