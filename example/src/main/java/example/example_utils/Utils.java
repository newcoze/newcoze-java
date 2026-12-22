package example.example_utils;

import com.coze.openapi.service.auth.TokenAuth;
import com.coze.openapi.service.config.Consts;
import com.coze.openapi.service.service.CozeAPI;

public class Utils {
  public static CozeAPI getCozeAPIFromEnv() {
    String token = System.getenv("NEWCOZE_API_TOKEN");
    if (token == null || token.isEmpty()) {
      token = System.getenv("COZE_API_TOKEN");
    }
    String baseURL = System.getenv("NEWCOZE_API_BASE");
    if (baseURL == null || baseURL.isEmpty()) {
      baseURL = Consts.COZE_CN_BASE_URL;
    }
    return new CozeAPI.Builder().auth(new TokenAuth(token)).baseURL(baseURL).build();
  }
}
