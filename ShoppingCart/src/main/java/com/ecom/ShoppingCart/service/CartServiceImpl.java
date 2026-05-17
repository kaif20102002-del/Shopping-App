package com.ecom.ShoppingCart.service;

import com.ecom.ShoppingCart.model.Cart;
import com.ecom.ShoppingCart.model.Product;
import com.ecom.ShoppingCart.model.UserDtls;
import com.ecom.ShoppingCart.repository.CartRepository;
import com.ecom.ShoppingCart.repository.ProductRepository;
import com.ecom.ShoppingCart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl {
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    public Cart saveCart(Integer productId, Integer userId){
        UserDtls userDtls = userRepository.findById(userId).get();
        Product product = productRepository.findById(productId).get();
        Cart cartStatus = cartRepository.findByProductIdAndUserId(productId, userId);
        Cart cart=null;
        if(ObjectUtils.isEmpty(cartStatus)){
            cart=new Cart();
            cart.setProduct(product);
            cart.setUser(userDtls);
            cart.setQuantity(1);
            cart.setTotalPrice(1*product.getDiscountPrice());
        }else{
            cart=cartStatus;
            cart.setQuantity(cart.getQuantity()+1);
            cart.setTotalPrice(cart.getQuantity()*cart.getProduct().getDiscountPrice());
        }
        Cart saveCart = cartRepository.save(cart);
        return saveCart;
    }
    public List<Cart> getCartByUser(Integer userId){
        List<Cart> carts = cartRepository.findByUserId(userId);
        Double totalOrderprice=0.0;
        List<Cart> updateCarts= new ArrayList<>();
        for(Cart c:carts){
          Double totalprice=(c.getProduct().getDiscountPrice()*c.getQuantity());
            c.setTotalPrice(totalprice);
            totalOrderprice=totalOrderprice+totalprice;
            c.setTotalOrderPrice(totalOrderprice);
            updateCarts.add(c);
        }

        return updateCarts;
    }
    public Integer getCountCart(Integer userId){
        Integer countByUserId = cartRepository.countByUserId(userId);
        return countByUserId;
    }
    public void updateQuantity(String sy, Integer cid){
        Cart cart = cartRepository.findById(cid).get();
        int updateQuantity;
        if(sy.equalsIgnoreCase("dec")){
            updateQuantity=cart.getQuantity()-1;
            if(updateQuantity<=0){
                cartRepository.delete(cart);
            }else{
                cart.setQuantity(updateQuantity);
                cartRepository.save(cart);
            }
        }
        else {
            updateQuantity = cart.getQuantity() + 1;
            cart.setQuantity(updateQuantity);
            cartRepository.save(cart);
        }
    }
}
