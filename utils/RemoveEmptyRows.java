package com.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class RemoveEmptyRows {

    public static void main(String[] args) {
        String filePath = "G:/BOM - 副本.xlsx";
        try {
            FileInputStream fileInputStream = new FileInputStream(new File(filePath));
            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表

            removeEmptyRows(sheet);

            fileInputStream.close();

            // 将修改后的工作簿写回文件
            FileOutputStream fileOutputStream = new FileOutputStream(new File(filePath));
            workbook.write(fileOutputStream);
            fileOutputStream.close();

            workbook.close();
            System.out.println("Empty rows removed successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void excute(String filePath){
        try {
            FileInputStream fileInputStream = new FileInputStream(new File(filePath));
            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表

            removeEmptyRows(sheet);

            fileInputStream.close();

            // 将修改后的工作簿写回文件
            FileOutputStream fileOutputStream = new FileOutputStream(new File(filePath));
            workbook.write(fileOutputStream);
            fileOutputStream.close();

            workbook.close();
            System.out.println("Empty rows removed successfully.");
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    private static void removeEmptyRows(Sheet sheet) {
        int lastRowNum = sheet.getLastRowNum();

        for (int rowNum = lastRowNum; rowNum >= 0; rowNum--) {
            Row row = sheet.getRow(rowNum);
            if (row == null || isRowEmpty(row)) {
                sheet.removeRow(row);
            }
        }
    }

    private static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    private static void removeEmptyColumns(XSSFSheet sheet) {
        int lastColumn = sheet.getRow(0).getLastCellNum();

        for (int colIndex = lastColumn - 1; colIndex >= 0; colIndex--) {
            boolean isColumnEmpty = true;
            for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row != null) {
                    Cell cell = row.getCell(colIndex);
                    if (cell != null && cell.getCellType() != CellType.BLANK) {
                        isColumnEmpty = false;
                        break;
                    }
                }
            }
            if (isColumnEmpty) {
                for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row != null) {
                        row.removeCell(row.getCell(colIndex));
                    }
                }
            }
        }
    }
}
