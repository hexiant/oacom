package com.loan.service.impl;

import com.loan.service.LoanService;
import weaver.general.BaseBean;
import weaver.hrm.HrmUserVarify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoanServiceImpl extends BaseBean {
    private HttpServletRequest request;
    private HttpServletResponse response;

    private void init(HttpServletRequest var1, HttpServletResponse var2) {
        this.request = var1;
        this.response = var2;


    }

    public LoanServiceImpl(HttpServletRequest var1, HttpServletResponse var2) {
        this.init(var1, var2);
    }

}
