package com.hc.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.soa.workflow.request.Cell;
import weaver.soa.workflow.request.DetailTable;
import weaver.soa.workflow.request.Property;
import weaver.soa.workflow.request.RequestInfo;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * description
 *
 * @author 09076715 2023/09/18 15:06
 */
public class commonutil {
	private static Logger logger = LoggerFactory.getLogger(commonutil.class);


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



}
