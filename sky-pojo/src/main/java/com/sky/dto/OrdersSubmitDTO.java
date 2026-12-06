package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrdersSubmitDTO implements Serializable {
    //地址簿id,oy
    private Long addressBookId;
    //付款方式,oy
    private int payMethod;
    //备注,oy
    private String remark;
    //预计送达时间,oy
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime estimatedDeliveryTime;
    //配送状态  1立即送出  0选择具体时间,oy
    private Integer deliveryStatus;
    //餐具数量,oy
    private Integer tablewareNumber;
    //餐具数量状态  1按餐量提供  0选择具体数量,oy
    private Integer tablewareStatus;
    //打包费,oy
    private Integer packAmount;
    //总金额
    private BigDecimal amount;
}
