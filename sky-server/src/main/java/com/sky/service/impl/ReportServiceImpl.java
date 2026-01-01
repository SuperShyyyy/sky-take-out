package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.TurnoverReportVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.LocalDataSourceJobStore;
import org.springframework.stereotype.Service;

import javax.servlet.Servlet;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {
    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private WorkspaceService workspaceService;
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        log.info("查询营业额数据：{}到{}", begin, end);
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add( begin);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add( begin);
        }
        List<Double> turnoverList = new ArrayList<>();
        for(LocalDate date : dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("begin", beginTime);
            map.put("end", endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            turnoverList.add(turnover == null ? 0.0 : turnover);
        }
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }
    @Override
    @ApiOperation("查询数据")
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        log.info("查询订单数据：{}到{}", begin, end);
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add( begin);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add( begin);
        }
        //订单数
        List<Integer> ordersCountList = new ArrayList<>();
        //有效订单数
        List<Integer> validOrderCountList = new ArrayList<>();
        for(LocalDate date: dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Integer orderCount = getOrderCount(beginTime, endTime, null);
            Integer validOrderCount = getOrderCount(beginTime, endTime, Orders.COMPLETED);
            ordersCountList.add(orderCount==0?0: orderCount);
            validOrderCountList.add(validOrderCount==0?0: validOrderCount);
        }
        //时间区间内的总订单数量
        Integer totalOrderCount = ordersCountList.stream().reduce(Integer::sum).orElse(0);
        //时间区间内的有效订单数量
        Integer validOrderCount = validOrderCountList.stream().reduce(Integer::sum).orElse(0);
        Double orderCompletionRate = 0.0;
        if(totalOrderCount != 0){
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }
        OrderReportVO vo = OrderReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(ordersCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
        return vo;
    }
    private Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status) {
        Map map = new HashMap();
        map.put("begin", begin);
        map.put("end", end);
        map.put("status", status);
        Integer count = orderMapper.countByMap(map);
        return count==null?0:count;
    }/*
    @Override
    public void exportBusinessData(HttpServletResponse response) throws IOException {
        log.info("导出数据");
        //查询数据库获取数据
        //查询最近30天的营业数据
        LocalDate beginData = LocalDate.now().minusDays(30);
        LocalDate endData = LocalDate.now().minusDays(1);
        BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(beginData,LocalTime.MIN),LocalDateTime.of(endData,LocalTime.MAX));
        if (businessData == null) {
            businessData = new BusinessDataVO();
        }
        //通过poi将数据写入到Excel中
        InputStream in =  this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
        if (in == null) {
            throw new RuntimeException("模板文件未找到");
        }
        XSSFWorkbook excel =  new XSSFWorkbook(in);
        //填充数据
        //填充标题
        XSSFSheet sheet = excel.getSheetAt(0);
        sheet.getRow(1)
                .getCell(1)
                .setCellValue("时间:"+beginData+"-"+endData);
        //填充第四行
        //   营业额 订单完成率 新增用户
        XSSFRow row4 = sheet.getRow(3);
        row4.getCell(2).setCellValue(businessData.getTurnover());
        row4.getCell(4).setCellValue(businessData.getOrderCompletionRate());
        row4.getCell(6).setCellValue(businessData.getNewUsers());
        //填充第五行
        XSSFRow row5 = sheet.getRow(4);
        row5.getCell(2).setCellValue(businessData.getValidOrderCount());
        row5.getCell(4).setCellValue(businessData.getUnitPrice());

        //循环遍历填充数据
        for(int i = 0 ; i < 30 ;i++){
            LocalDate date = beginData.plusDays(i);
            BusinessDataVO businessDataVO = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
            XSSFRow row = sheet.getRow(7+i);
            row.getCell(1).setCellValue(date.toString());
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(3).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(5).setCellValue(businessDataVO.getUnitPrice());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
        }
        //将Excel文件下载到浏览器
        ServletOutputStream out = response.getOutputStream();
        excel.write(out);
        out.close();
        excel.close();
    }*/

    @Override
    public void exportBusinessData(HttpServletResponse response) throws IOException {
        log.info("导出运营数据");

        LocalDate beginDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now().minusDays(1);

        BusinessDataVO businessData =
                workspaceService.getBusinessData(
                        LocalDateTime.of(beginDate, LocalTime.MIN),
                        LocalDateTime.of(endDate, LocalTime.MAX)
                );

        if (businessData == null) {
            businessData = new BusinessDataVO();
        }

        try (
                InputStream in = this.getClass().getClassLoader()
                        .getResourceAsStream("template/运营数据报表模板.xlsx");
                XSSFWorkbook excel = new XSSFWorkbook(
                        Objects.requireNonNull(in, "模板文件未找到: template/运营数据报表模板.xlsx")
                );
                ServletOutputStream out = response.getOutputStream()
        ) {

            XSSFSheet sheet = excel.getSheetAt(0);

            // 标题
            sheet.getRow(1)
                    .getCell(1)
                    .setCellValue("时间: " + beginDate + " - " + endDate);

            // 总览（第4、5行）
            XSSFRow row4 = sheet.getRow(3);
            row4.getCell(2).setCellValue(businessData.getTurnover());
            row4.getCell(4).setCellValue(businessData.getOrderCompletionRate());
            row4.getCell(6).setCellValue(businessData.getNewUsers());

            XSSFRow row5 = sheet.getRow(4);
            row5.getCell(2).setCellValue(businessData.getValidOrderCount());
            row5.getCell(4).setCellValue(businessData.getUnitPrice());

            // 详细数据
            for (int i = 0; i < 30; i++) {
                LocalDate date = beginDate.plusDays(i);

                BusinessDataVO vo =
                        workspaceService.getBusinessData(
                                LocalDateTime.of(date, LocalTime.MIN),
                                LocalDateTime.of(date, LocalTime.MAX)
                        );

                if (vo == null) vo = new BusinessDataVO();

                XSSFRow row = sheet.getRow(7 + i);

                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(vo.getTurnover());
                row.getCell(3).setCellValue(vo.getValidOrderCount());
                row.getCell(4).setCellValue(vo.getOrderCompletionRate());
                row.getCell(5).setCellValue(vo.getUnitPrice());
                row.getCell(6).setCellValue(vo.getNewUsers());
            }

            excel.write(out);
        }
    }
}
