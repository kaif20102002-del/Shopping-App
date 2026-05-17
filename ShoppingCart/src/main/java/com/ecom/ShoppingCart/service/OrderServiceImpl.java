package com.ecom.ShoppingCart.service;
import com.ecom.ShoppingCart.model.Cart;
import com.ecom.ShoppingCart.model.OrderRequest;
import com.ecom.ShoppingCart.model.OrdersAddress;
import com.ecom.ShoppingCart.model.ProductOrder;
import com.ecom.ShoppingCart.repository.CartRepository;
import com.ecom.ShoppingCart.repository.ProductOrderRepository;
import com.ecom.ShoppingCart.util.CommonUtil;
import com.ecom.ShoppingCart.util.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderServiceImpl {
    @Autowired
    private ProductOrderRepository orderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CommonUtil commonUtil;
    public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception{
        List<Cart> carts = cartRepository.findByUserId(userid);
        for(Cart cart:carts){
            ProductOrder order= new ProductOrder();
            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());
            order.setProduct(cart.getProduct());
            order.setPrice(cart.getProduct().getDiscountPrice());
            order.setQuantity(cart.getQuantity());
            order.setUser(cart.getUser());
            order.setStatus(OrderStatus.IN_PROGRESS.getName());
            order.setPaymentType(orderRequest.getPaymentType());

            OrdersAddress address=new OrdersAddress();
            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());
            order.setOrdersAddress(address);
            ProductOrder saveOrder = orderRepository.save(order);
            commonUtil.sendMailForProductOrder(saveOrder,"success");
        }
       // return null;
    }
    public List<ProductOrder> getOrdersByUser(Integer userId){
        List<ProductOrder> orders=orderRepository.findByUserId(userId);
        return orders;
    }
    public ProductOrder updateOrderStatus(Integer id,String status){
        Optional<ProductOrder> findById = orderRepository.findById(id);
        if(findById.isPresent()){
            ProductOrder productOrder = findById.get();
            productOrder.setStatus(status);
            ProductOrder updateOrder = orderRepository.save(productOrder);
            return updateOrder;
        }
        return null;
    }
    public List<ProductOrder> getAllOrders(){
        return orderRepository.findAll();
    }
}
