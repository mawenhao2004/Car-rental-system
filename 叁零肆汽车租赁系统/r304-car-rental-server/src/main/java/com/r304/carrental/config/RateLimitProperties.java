package com.r304.carrental.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "r304.rate-limit")
public class RateLimitProperties {

    private boolean enabled = true;
    private Auth auth = new Auth();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Auth getAuth() {
        return auth;
    }

    public void setAuth(Auth auth) {
        this.auth = auth;
    }

    public static class Auth {
        private int loginPerIpPerMinute = 20;
        private int loginPerPhonePerMinute = 10;
        private int smsPerIpPerMinute = 10;
        private int smsPerPhonePerHour = 6;
        private int registerPerIpPerMinute = 10;
        private int resetPerIpPerMinute = 10;
        private int phoneExistsPerIpPerMinute = 40;

        public int getLoginPerIpPerMinute() {
            return loginPerIpPerMinute;
        }

        public void setLoginPerIpPerMinute(int loginPerIpPerMinute) {
            this.loginPerIpPerMinute = loginPerIpPerMinute;
        }

        public int getLoginPerPhonePerMinute() {
            return loginPerPhonePerMinute;
        }

        public void setLoginPerPhonePerMinute(int loginPerPhonePerMinute) {
            this.loginPerPhonePerMinute = loginPerPhonePerMinute;
        }

        public int getSmsPerIpPerMinute() {
            return smsPerIpPerMinute;
        }

        public void setSmsPerIpPerMinute(int smsPerIpPerMinute) {
            this.smsPerIpPerMinute = smsPerIpPerMinute;
        }

        public int getSmsPerPhonePerHour() {
            return smsPerPhonePerHour;
        }

        public void setSmsPerPhonePerHour(int smsPerPhonePerHour) {
            this.smsPerPhonePerHour = smsPerPhonePerHour;
        }

        public int getRegisterPerIpPerMinute() {
            return registerPerIpPerMinute;
        }

        public void setRegisterPerIpPerMinute(int registerPerIpPerMinute) {
            this.registerPerIpPerMinute = registerPerIpPerMinute;
        }

        public int getResetPerIpPerMinute() {
            return resetPerIpPerMinute;
        }

        public void setResetPerIpPerMinute(int resetPerIpPerMinute) {
            this.resetPerIpPerMinute = resetPerIpPerMinute;
        }

        public int getPhoneExistsPerIpPerMinute() {
            return phoneExistsPerIpPerMinute;
        }

        public void setPhoneExistsPerIpPerMinute(int phoneExistsPerIpPerMinute) {
            this.phoneExistsPerIpPerMinute = phoneExistsPerIpPerMinute;
        }
    }
}
