package com.hc.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库请求类转实体类
 *
 * @author 09076715 2023/09/18 15:46
 */
public class ConvertBean<T>{
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<T> convertEntity(RecordSet rs,Class<T> cls){
		List<T> list = new ArrayList<>();
		try {
			while (rs.next()){
				for (int i = 0; i < rs.getColCounts(); i++) {
					String columnName = rs.getColumnName(i);
					T temp = cls.newInstance();
					Field[] fields = cls.getDeclaredFields();
					for (Field field : fields) {
						field.setAccessible(true);
						field.set(temp,rs.getString(columnName));
					}
					list.add(temp);
				}
			}
			return list;
		}catch (Exception e){

		}
		return list;
	}
}
