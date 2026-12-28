package com.appsbj.starter.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 密码验证规则配置
 * 用于系统配置中存储密码规则的JSON格式
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class PasswordRuleConfig {
    
    /**
     * 最小长度
     */
    @JsonProperty("minLength")
    private Integer minLength = 6;
    
    /**
     * 最大长度
     */
    @JsonProperty("maxLength")
    private Integer maxLength = 50;
    
    /**
     * 是否必须包含数字
     */
    @JsonProperty("requireDigit")
    private Boolean requireDigit = false;
    
    /**
     * 是否必须包含小写字母
     */
    @JsonProperty("requireLowercase")
    private Boolean requireLowercase = false;
    
    /**
     * 是否必须包含大写字母
     */
    @JsonProperty("requireUppercase")
    private Boolean requireUppercase = false;
    
    /**
     * 是否必须包含特殊字符
     */
    @JsonProperty("requireSpecialChar")
    private Boolean requireSpecialChar = false;
    
    /**
     * 密码提示信息（用于在设置密码页面显示）
     */
    @JsonProperty("hint")
    private String hint = "密码长度至少6位";
    
    /**
     * 验证失败时的提示信息
     */
    @JsonProperty("validationMessage")
    private String validationMessage = "密码不符合要求";
    
    public PasswordRuleConfig() {
    }
    
    public Integer getMinLength() {
        return minLength;
    }
    
    public void setMinLength(Integer minLength) {
        this.minLength = minLength;
    }
    
    public Integer getMaxLength() {
        return maxLength;
    }
    
    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }
    
    public Boolean getRequireDigit() {
        return requireDigit != null ? requireDigit : false;
    }
    
    public void setRequireDigit(Boolean requireDigit) {
        this.requireDigit = requireDigit;
    }
    
    public Boolean getRequireLowercase() {
        return requireLowercase != null ? requireLowercase : false;
    }
    
    public void setRequireLowercase(Boolean requireLowercase) {
        this.requireLowercase = requireLowercase;
    }
    
    public Boolean getRequireUppercase() {
        return requireUppercase != null ? requireUppercase : false;
    }
    
    public void setRequireUppercase(Boolean requireUppercase) {
        this.requireUppercase = requireUppercase;
    }
    
    public Boolean getRequireSpecialChar() {
        return requireSpecialChar != null ? requireSpecialChar : false;
    }
    
    public void setRequireSpecialChar(Boolean requireSpecialChar) {
        this.requireSpecialChar = requireSpecialChar;
    }
    
    public String getHint() {
        return hint != null ? hint : "密码长度至少6位";
    }
    
    public void setHint(String hint) {
        this.hint = hint;
    }
    
    public String getValidationMessage() {
        return validationMessage != null ? validationMessage : "密码不符合要求";
    }
    
    public void setValidationMessage(String validationMessage) {
        this.validationMessage = validationMessage;
    }
    
    /**
     * 生成密码提示信息（根据规则自动生成）
     */
    public String generateHint() {
        StringBuilder sb = new StringBuilder();
        sb.append("密码长度").append(minLength).append("-").append(maxLength).append("位");
        
        java.util.List<String> requirements = new java.util.ArrayList<>();
        if (getRequireDigit()) {
            requirements.add("数字");
        }
        if (getRequireLowercase()) {
            requirements.add("小写字母");
        }
        if (getRequireUppercase()) {
            requirements.add("大写字母");
        }
        if (getRequireSpecialChar()) {
            requirements.add("特殊字符");
        }
        
        if (!requirements.isEmpty()) {
            sb.append("，必须包含：").append(String.join("、", requirements));
        }
        
        return sb.toString();
    }
}
