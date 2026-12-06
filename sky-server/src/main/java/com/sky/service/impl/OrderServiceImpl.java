package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.websocket.WebSocketServer;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrdersMapper ordersMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private WebSocketServer webSocketServer;


    /*
    * 用户下订单
    * */
    @Override
    @Transactional
    public OrderSubmitVO addOrder(OrdersSubmitDTO ordersSubmitDTO){
        //如果地址为空,不能提交订单,异常
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if(addressBook==null){
            throw new OrderBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        //如果订单为空,不能提交订单,异常
        Long userId= BaseContext.getCurrentId();
        ShoppingCart shoppingCart=new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list=shoppingCartMapper.getCart(shoppingCart);
        if(list==null){
            throw new OrderBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //向订单表里插入一条数据
        Orders orders=new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO,orders);
        orders.setAddress(addressBook.getDetail());
//        orders.setCancelReason();
//        orders.setCancelTime();
//        orders.setCheckoutTime();
        orders.setConsignee(addressBook.getConsignee());
//        orders.setDeliveryTime();
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setPhone(addressBook.getPhone());
//        orders.setRejectionReason();
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setUserId(userId);
        ordersMapper.insert(orders);

        //向订单详情表里面插入n条数据,
        //我们现在实行批量插入,如果对于订单详情表一个一个的插入,那么用户下单一次如果买的东西比较多,那么此次操作将会非常慢
        List<OrderDetail> orderDetailList=new ArrayList<>();
        for(ShoppingCart cart:list){
        OrderDetail orderDetail=new OrderDetail();
        BeanUtils.copyProperties(cart,orderDetail);
        orderDetail.setOrderId(orders.getId());
        orderDetailList.add(orderDetail);
        }
       orderDetailMapper.insertBatch(orderDetailList);

        //清空当前购物车数据
        shoppingCartMapper.clearCart(userId);

        //封装OrderSubmitVo
        OrderSubmitVO orderSubmitVo=new OrderSubmitVO();
        orderSubmitVo.setId(orders.getId());
        orderSubmitVo.setOrderAmount(ordersSubmitDTO.getAmount());
        orderSubmitVo.setOrderNumber(orders.getNumber());
        orderSubmitVo.setOrderTime(orders.getOrderTime());

        return orderSubmitVo;
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);

        //调用微信支付接口，生成预支付交易单
        JSONObject jsonObject = weChatPayUtil.pay(
                ordersPaymentDTO.getOrderNumber(), //商户订单号
                new BigDecimal(0.01), //支付金额，单位 元
                "苍穹外卖订单", //商品描述
                user.getOpenid() //微信用户的openid
        );

        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }

        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = ordersMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        ordersMapper.update(orders);

        Map map=new HashMap();
        map.put("type",1);//1为来单提醒,2为催单
        map.put("orderId",ordersDB.getId());
        map.put("content","订单号"+outTradeNo);

        String json= JSON.toJSONString(map);
        webSocketServer.sendToAllClient(json);

    }

    /*
    * 用户催单
    * */
    @Override
    public void reminder(Long id){
        Orders orders=ordersMapper.getById(id);
        if(orders==null){
            throw new OrderBusinessException((MessageConstant.ORDER_STATUS_ERROR));
        }
        Map map=new HashMap();
        map.put("type",2);//1为来单提醒,2为催单
        map.put("orderId",id);
        map.put("content","订单号"+ orders.getNumber());

        String json= JSON.toJSONString(map);
        webSocketServer.sendToAllClient(json);

    }

}
