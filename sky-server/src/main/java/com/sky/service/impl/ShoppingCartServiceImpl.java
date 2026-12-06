package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /*
    * 添加购物车
    * */
    @Override
    @Transactional
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO){
        //如果有购物车,就直接数量加1,没有,就插入一条数据
        //先查询购物车
        Long userId=BaseContext.getCurrentId();
        ShoppingCart shoppingCart=new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> list=shoppingCartMapper.getCart(shoppingCart);

        //有购物车,数量直接加1,没有,先构造一条数据,再插入数据
        if(list!=null&&list.size()>0){
            ShoppingCart list1=list.get(0);
            list1.setNumber(list1.getNumber()+1);
            shoppingCartMapper.updateCart(list1);
        }
        else{
            //先判断是菜品还是套餐
            if(shoppingCart.getDishId()!=null){
                Dish dish=dishMapper.getByDishId(shoppingCart.getDishId());
                shoppingCart.setImage(dish.getImage());
                shoppingCart.setName(dish.getName());
                shoppingCart.setAmount(dish.getPrice());
            }
            else{
                Setmeal setmeal=setmealMapper.getById(shoppingCart.getSetmealId());
                shoppingCart.setImage(setmeal.getImage());
                shoppingCart.setName(setmeal.getName());
                shoppingCart.setAmount(setmeal.getPrice());
            }
            shoppingCart.setNumber(1);
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.addCart(shoppingCart);
        }
    }

    /*
    *根据用户id查找用户购物车
    * */
    @Override
    public List<ShoppingCart> getCart(){
        Long userId=BaseContext.getCurrentId();
        ShoppingCart shoppingCart=new ShoppingCart();
        shoppingCart.setUserId(userId);
       List<ShoppingCart> list=shoppingCartMapper.getCart(shoppingCart);
        return list;
    }

    /*
    * 根据用户id删除购物车
    * */
    @Override
    public void deleteCart(){
        Long userId=BaseContext.getCurrentId();
       shoppingCartMapper.deleteCart(userId);
    }

}
