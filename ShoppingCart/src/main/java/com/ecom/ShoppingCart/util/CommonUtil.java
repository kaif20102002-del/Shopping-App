package com.ecom.ShoppingCart.util;

import com.ecom.ShoppingCart.model.ProductOrder;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
@Component
public class CommonUtil {
    @Autowired
    private  JavaMailSender mailSender;
    public   Boolean sendMail(String url,String reciepentEmail) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper= new MimeMessageHelper(message);
        helper.setFrom("kaif20102002@gmail.com","Shopping Cart");
        helper.setTo(reciepentEmail);
        String content="<p>Hello</P>"+"<p>you have to reset Password</p>"+"<p>Click the Link below to change your password</p>"
                +"<p><a href=\""+url +"\">Change my password</a><p/>";
        helper.setSubject("Password Reset");
        helper.setText(content,true);
        mailSender.send(message);
        return true;
    }

    public static String generateUrl(HttpServletRequest request) {
        String siteUrl = request.getRequestURL().toString();
         return siteUrl.replace(request.getServletPath(),"");

    }

    String msg=null;
    public Boolean sendMailForProductOrder(ProductOrder order,String status) throws Exception{
         msg="<p>Hello [[name]]</p>"
                +"<p>Thank You order <b>[[orderStatus]]</b>.</p>"
                +"<p><b>Product Details</b><p/>"
                +"<p>Name :[[productName]]<p/>"
                +"<p>Category :[[category]]<p/>"
                +"<p>Quantity :[[quantity]]<p/>"
                +"<p>Price :[[price]]<p/>"
                +"<p>Payment Type :[[payment type]]<p/>";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper= new MimeMessageHelper(message);
        helper.setFrom("kaif20102002@gmail.com","Shopping Cart");
        helper.setTo(order.getOrdersAddress().getEmail());

        msg=msg.replace("[[orderStatus]]",status);
        msg=msg.replace("[[name]]",order.getOrdersAddress().getFirstName());
        msg=msg.replace("[[productName]]",order.getProduct().getTitle());
        msg=msg.replace("[[category]]",order.getProduct().getCategory());
        msg=msg.replace("[[quantity]]",order.getQuantity().toString());
        msg=msg.replace("[[price]]",order.getPrice().toString());
        msg=msg.replace("[[payment type]]",order.getPaymentType());
        helper.setSubject("Product Order Status");
        helper.setText(msg,true);
        mailSender.send(message);
        return true;
    }
}
