package com.service;

import cn.hutool.http.HttpRequest;
import com.icbc.api.internal.apache.http.impl.cookie.S;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.interfaces.workflow.action.Action;
import weaver.interfaces.workflow.action.BaseAction;
import weaver.soa.workflow.request.RequestInfo;

public class LoanService extends BaseAction {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public String execute(RequestInfo requestInfo) {
        logger.info("测试代码发起");
        try {
            String result = HttpRequest.post("http://192.168.8.12:8002/sap/zabap001")
                    .body("").execute().body();
            logger.info("返回结果："+result);
        }catch (Exception e){
            logger.info(e.getMessage());
        }
        return Action.FAILURE_AND_CONTINUE;
    }

}
