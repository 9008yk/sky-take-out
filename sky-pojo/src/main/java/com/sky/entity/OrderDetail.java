package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单明细
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //名称,y
    private String name;

    //订单id
    private Long orderId;

    //菜品id,y
    private Long dishId;

    //套餐id,y
    private Long setmealId;

    //口味,y
    private String dishFlavor;

    //数量,y
    private Integer number;

    //金额,y
    private BigDecimal amount;

    //图片,y
    private String image;
}
//多了一个用户id,创建时间,少了订单id
