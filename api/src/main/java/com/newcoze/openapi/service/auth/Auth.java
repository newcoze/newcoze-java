package com.newcoze.openapi.service.auth;

public abstract class Auth {

  /**
   * 获取token类型
   *
   * @return token类型，默认返回 Bearer
   */
  public String tokenType() {
    return "Bearer";
  }

  /**
   * 获取token
   *
   * @return token
   */
  public abstract String token();
}
