package com.api;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

@Path("/workflow/v1")
public class Service_Test {
    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String test(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.append("status","200");
        jsonObject.append("message","");
        return jsonObject.toString();
    }
}
