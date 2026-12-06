package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {
    /*
    * 查询购物车
    * 在添加购物车时,先根据用户id和菜品id(或者套餐id)查询购物车
    * 其他情况就直接根据用户id查询购物车
    * */
    List<ShoppingCart> getCart(ShoppingCart shoppingCart);

    /*
    * 更新购物车
    * */
    @Update("update shopping_cart set number=#{number} where id=#{id}")
    void updateCart(ShoppingCart shoppingCart);

    /*
    * 添加购物车
    * */
    @Insert("insert into shopping_cart (name,image,user_id,dish_id,setmeal_id,dish_flavor,number,amount,create_time) value (#{name},#{image},#{userId},#{dishId},#{setmealId},#{dishFlavor},#{number},#{amount},#{createTime})")
    void addCart(ShoppingCart shoppingCart);

    /*
    * 根据用户id删除购物车
    * */
    @Delete("delete from shopping_cart where user_id=#{userId}")
    void deleteCart(Long userId);

    /*
    * 根据用户id清空购物车
    * */
    @Delete("delete from shopping_cart where user_id=#{userId}")
    void clearCart(Long userId);
}
