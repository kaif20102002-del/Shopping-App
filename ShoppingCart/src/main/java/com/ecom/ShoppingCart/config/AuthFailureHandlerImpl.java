package com.ecom.ShoppingCart.config;

import com.ecom.ShoppingCart.model.UserDtls;
import com.ecom.ShoppingCart.repository.UserRepository;
import com.ecom.ShoppingCart.service.UserServiceImpl;
import com.ecom.ShoppingCart.util.AppConstant;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserServiceImpl userService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String email = request.getParameter("username");
        UserDtls userDtls = userRepository.findByEmail(email);
        if(userDtls!=null) {
            if (userDtls.getIsEnable()) {
                if (userDtls.getAccountNonLocked()) {
                    if (userDtls.getFailedAttempt() < AppConstant.ATTEMPT_TIME) {
                        userService.increaseFailedAttempt(userDtls);
                    } else {
                        userService.userAccountLocked(userDtls);
                        exception = new LockedException("You account is locked !! failed attempt 3");
                    }
                } else {
                    if (userService.unlockAccountTimeExpired(userDtls)) {
                        exception = new LockedException("Your Account is unlocked !! please try to login");
                    } else {
                        exception = new LockedException("your account is locked !! please try after sometime");
                    }
                }
            } else {
                exception = new LockedException("your account is Inactive");
            }
        }else{
            exception = new LockedException("Email and Password is Invalid");
        }
        super.setDefaultFailureUrl("/signin?error");
        super.onAuthenticationFailure(request, response, exception);
    }
}
