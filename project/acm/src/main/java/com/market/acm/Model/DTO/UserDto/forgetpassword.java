package com.market.acm.Model.DTO.UserDto;

public class forgetpassword {
    private String email;

    private String birthday ;

    private String newPassword ;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    @Override
    public String toString() {
        return "ForGetPassword{" +
                "email='" + email + '\'' +
                ", birthday='" + birthday + '\'' +
                ", newPassword='" + newPassword + '\'' +
                '}';
    }
}
