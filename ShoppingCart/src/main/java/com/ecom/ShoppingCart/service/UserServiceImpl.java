package com.ecom.ShoppingCart.service;

import com.ecom.ShoppingCart.model.UserDtls;
import com.ecom.ShoppingCart.repository.UserRepository;
import com.ecom.ShoppingCart.util.AppConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDtls saveUser(UserDtls user){

        user.setRole("ROLE_USER");
        user.setIsEnable(true);
        user.setAccountNonLocked(true);
        user.setFailedAttempt(0);
        user.setLockTime(null);
        String encodePassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodePassword);
        UserDtls saveUser = userRepository.save(user);
        return saveUser;
    }
    public UserDtls getUserByEmail(String email){
        return userRepository.findByEmail(email);
    }
    public List<UserDtls> getUsers(String role){
        return userRepository.findByRole(role);
    }

    public Boolean updateAccountStatus(Integer id, Boolean status) {
        Optional<UserDtls> findByuser = userRepository.findById(id);
        if(findByuser.isPresent()){
            UserDtls userDtls = findByuser.get();
            userDtls.setIsEnable(status);
            userRepository.save(userDtls);
            return true;
        }
        return false;
    }
    public void increaseFailedAttempt(UserDtls user){
      int attempt = user.getFailedAttempt() + 1;
      user.setFailedAttempt(attempt);
      userRepository.save(user);
    }
    public void userAccountLocked(UserDtls user){
        user.setAccountNonLocked(false);
        user.setLockTime(new Date());
        userRepository.save(user);
    }
    public boolean unlockAccountTimeExpired(UserDtls user){
        long lockTime = user.getLockTime().getTime();
        long unlockTime= lockTime+ AppConstant.UNLOCK_DURATION_TIME;
        long currentTime = System.currentTimeMillis();
        if(unlockTime<currentTime){
            user.setAccountNonLocked(true);
            user.setFailedAttempt(0);
            user.setLockTime(null);
            userRepository.save(user);
            return true;
        }

        return false;
    }
    public void resetAttempt(int userId){

    }

    public void updateUserResetToken(String email, String resetToken) {
        UserDtls findByEmail = userRepository.findByEmail(email);
        findByEmail.setResetToken(resetToken);
        userRepository.save(findByEmail);
    }
    public UserDtls getUserByToken(String token){
       return userRepository.findByResetToken(token);
    }
    public UserDtls updateUser(UserDtls user){
         return userRepository.save(user);
    }
    public UserDtls updateUserProfile(UserDtls user, MultipartFile img){
        UserDtls dbUser = userRepository.findById(user.getId()).get();
        if(!img.isEmpty()){
            dbUser.setProfileImage(img.getOriginalFilename());
        }
        if(!ObjectUtils.isEmpty(dbUser)){
            dbUser.setName(user.getName());
            dbUser.setMobileNumber(user.getMobileNumber());
            dbUser.setAddress(user.getAddress());
            dbUser.setCity(user.getCity());
            dbUser.setState(user.getState());
            dbUser.setPincode(user.getPincode());
           dbUser= userRepository.save(dbUser);
        }
        try{
        if(!img.isEmpty()){
            File saveFile = new ClassPathResource("static/img").getFile();
            Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator + img.getOriginalFilename());
            // System.out.println(path);
            Files.copy(img.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
        }} catch (Exception e) {
            e.printStackTrace();
        }
        return dbUser;
    }
}
