package com.ecom.ShoppingCart.controller;

import com.ecom.ShoppingCart.model.Category;
import com.ecom.ShoppingCart.model.Product;
import com.ecom.ShoppingCart.model.UserDtls;
import com.ecom.ShoppingCart.repository.CategoryRepository;
import com.ecom.ShoppingCart.service.CartServiceImpl;
import com.ecom.ShoppingCart.service.CategoryService;
import com.ecom.ShoppingCart.service.ProductService;
import com.ecom.ShoppingCart.service.UserServiceImpl;
import com.ecom.ShoppingCart.util.CommonUtil;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class HomeController {
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductService productService;
    @Autowired
    private UserServiceImpl userService;
    @Autowired
    private CommonUtil commonUtil;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private CartServiceImpl cartService;

    @GetMapping("/")
    public String index(){
        return "index";
    }
    @GetMapping("/signin")
    public String login(){
        return "login";
    }
    @GetMapping("/register")
    public String register(){
        return "register";
    }

    @GetMapping("/products")
    public String products(Model m, @RequestParam(value = "category",defaultValue = "") String category)
    {
       // System.out.println("category="+category);
        List<Category> categories = categoryService.getAllActiveCategory();
        List<Product> products = productService.getAllActiveProducts(category);
        m.addAttribute("categories",categories);
        m.addAttribute("products",products);
        m.addAttribute("paramValue",category);
        return "product";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable int id,Model m){
        Product productById = productService.getProductById(id);
        m.addAttribute("product",productById);
        return "view_product";
    }
    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute UserDtls user, @RequestParam("img") MultipartFile file, HttpSession session) throws IOException {
        String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
        user.setProfileImage(imageName);
        UserDtls saveUser = userService.saveUser(user);
        if(!ObjectUtils.isEmpty(saveUser)){
            if(!file.isEmpty()){
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator + file.getOriginalFilename());
                // System.out.println(path);
                Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
            }
            session.setAttribute("succMsg","Saved Successfully");
        }else{
            session.setAttribute("errorMsg","something wrong on server");
        }
        return "redirect:/register";
    }
    @ModelAttribute
    public void getUserDetails(Principal p,Model m){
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
// forgot password logic
    @GetMapping("/forgot-password")
    public String showForgotPassword(){
        return "forgot_password.html";
    }
    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, HttpSession session, HttpServletRequest request) throws MessagingException, UnsupportedEncodingException {
        UserDtls userByEmail = userService.getUserByEmail(email);
        if(ObjectUtils.isEmpty(userByEmail)){
            session.setAttribute("errorMsg","invalid email");
        }else{
            String resetToken = UUID.randomUUID().toString();
            userService.updateUserResetToken(email,resetToken);
            //generate url :http:8080/reset
           String url= CommonUtil.generateUrl(request)+"/reset-password?token="+resetToken;

            Boolean sendMail = commonUtil.sendMail(url,email);
            if(sendMail){
                session.setAttribute("succMsg","Please check your email..Password Link sent");
            }else{
                session.setAttribute("errorMsg","Something wrong on server..Email not send");
            }
        }
        return "redirect:/forgot-password";
    }
    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam String token,HttpSession session,Model m){
        UserDtls userByToken = userService.getUserByToken(token);
        if(ObjectUtils.isEmpty(userByToken)){
            m.addAttribute("msg","Your Link is Invalid or expired");
            return "message";
        }
        m.addAttribute("token",token);
        return "reset_password";
    }
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String password, HttpSession session,Model m){
        UserDtls userByToken = userService.getUserByToken(token);
        if(userByToken==null){
            m.addAttribute("msg","Your Link is Invalid or expired !!");
            return "message";
        }else{
            userByToken.setPassword(passwordEncoder.encode(password));
            userByToken.setResetToken(null);
            userService.updateUser(userByToken);
            session.setAttribute("succMsg","password change successfully");
            m.addAttribute("msg","password change Successfully");
         return "message";
        }
    }
}
