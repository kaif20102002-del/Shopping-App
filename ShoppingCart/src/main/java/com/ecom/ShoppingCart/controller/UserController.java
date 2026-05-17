package com.ecom.ShoppingCart.controller;

import com.ecom.ShoppingCart.model.*;
import com.ecom.ShoppingCart.service.CartServiceImpl;
import com.ecom.ShoppingCart.service.CategoryService;
import com.ecom.ShoppingCart.service.OrderServiceImpl;
import com.ecom.ShoppingCart.service.UserServiceImpl;
import com.ecom.ShoppingCart.util.CommonUtil;
import com.ecom.ShoppingCart.util.OrderStatus;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserServiceImpl userService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CartServiceImpl cartService;
    @Autowired
    private OrderServiceImpl orderService;
    @Autowired
    private CommonUtil commonUtil;

    @GetMapping("/")
    public String home(){
        return "user/home";
    }
    @ModelAttribute
    public void getUserDetails(Principal p, Model m){
        if(p!=null){
            String email = p.getName();
            UserDtls userDtls = userService.getUserByEmail(email);
            m.addAttribute("user",userDtls);
            Integer countCart = cartService.getCountCart(userDtls.getId());
            m.addAttribute("countcart",countCart);
        }
        List<Category> allActiveCategory = categoryService.getAllActiveCategory();
        m.addAttribute("categorys",allActiveCategory);
    }
    @GetMapping("/addCart")
    public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, HttpSession session){
        Cart saveCart = cartService.saveCart(pid, uid);
        if(ObjectUtils.isEmpty(saveCart)){
            session.setAttribute("errorMsg","Product add to cart Failed");
        }else{
            session.setAttribute("succMsg","Product addded to Cart");
        }
        return "redirect:/product/"+pid;
    }
    @GetMapping("/cart")
    public String loadCartPage(Principal p,Model m){

        UserDtls user=getLoggedInUserDetails(p);
        List<Cart> carts = cartService.getCartByUser(user.getId());
        m.addAttribute("carts",carts);
        if(carts.size()>0) {
            Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
            m.addAttribute("totalOrderPrice", totalOrderPrice);
        }
        return "/user/cart";
    }

    private UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        UserDtls userDtls = userService.getUserByEmail(email);
        return userDtls;
    }
    @GetMapping("/cartQuantityUpdate")
    public String updateCartQuantity(@RequestParam String sy,@RequestParam Integer cid){
        cartService.updateQuantity(sy,cid);
        return "redirect:/user/cart";
    }
    @GetMapping("/orders")
    public String orderPage(Model m,Principal p){
        UserDtls user=getLoggedInUserDetails(p);
        List<Cart> carts = cartService.getCartByUser(user.getId());
        m.addAttribute("carts",carts);
        if(carts.size()>0) {
            Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
            Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice()+25+7;
            m.addAttribute("orderPrice",orderPrice);
            m.addAttribute("totalOrderPrice", totalOrderPrice);
        }
        return "/user/order";
    }
    @PostMapping("/save-order")
        public String saveOrder(@ModelAttribute OrderRequest request,Principal p)throws Exception{
       // System.out.println(request);
        UserDtls user = getLoggedInUserDetails(p);
        orderService.saveOrder(user.getId(),request);
        return "redirect:/user/success";
    }
    @GetMapping("/success")
    public String loadSuccess(){
    return "/user/success";
    }
    @GetMapping("/user-orders")
    public String myOrder(Model m,Principal p){
        UserDtls loginUser = getLoggedInUserDetails(p);
        List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());
        m.addAttribute("orders",orders);
        return "/user/my_orders";
    }
    @GetMapping("/update-status")
    public String updateOrderStatus(@RequestParam Integer id,@RequestParam Integer st,HttpSession session){
        OrderStatus[] values = OrderStatus.values();
        String status=null;
        for(OrderStatus orderSt: values){
            if(orderSt.getId().equals(st)){
               status= orderSt.getName();
            }
        }
        ProductOrder updateOrder = orderService.updateOrderStatus(id, status);
        try {
            commonUtil.sendMailForProductOrder(updateOrder, status);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(!ObjectUtils.isEmpty(updateOrder)){
            session.setAttribute("succMsg","Status Updated");
        }else{
            session.setAttribute("errorMsg","Status not updated");
        }
        return "redirect:/user/user-orders";
    }
    @GetMapping("/profile")
    public String profile(){
        return "/user/profile";
    }
    @PostMapping("/update-Profile")
    public String updateProfile(@ModelAttribute UserDtls user, @RequestParam MultipartFile img,HttpSession session){
        UserDtls updateUserProfile = userService.updateUserProfile(user, img);
        if(ObjectUtils.isEmpty(updateUserProfile)){
            session.setAttribute("errorMsg","profile not updated");
        }else{
            session.setAttribute("succMsg","profile Updated");
        }
        return "redirect:/user/profile";
    }
}
