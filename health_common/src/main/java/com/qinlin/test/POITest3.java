package com.qinlin.test;

import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

public class POITest3 {
    public static void main(String[] args) throws IOException{
        //在内存中创建一个Excel文件
        XSSFWorkbook workbook = new XSSFWorkbook();
        //创建一个工作表
        XSSFSheet sheet = workbook.createSheet("用户信息");
        //创建一行
        XSSFRow row = sheet.createRow(0);
        //创建单元格并设置单元格内容
        row.createCell(0).setCellValue("编号");
        row.createCell(1).setCellValue("姓名");
        row.createCell(2).setCellValue("年龄");

        XSSFRow row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue("小明");
        row1.createCell(1).setCellValue("10");
        XSSFRow row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("小王");
        row2.createCell(1).setCellValue("20");
        //创建一个文件输出流
        FileOutputStream Out = new FileOutputStream("D:\\hello.xlsx");
        workbook.write(Out);
        Out.flush();
        Out.close();
        workbook.close();
    }
}
