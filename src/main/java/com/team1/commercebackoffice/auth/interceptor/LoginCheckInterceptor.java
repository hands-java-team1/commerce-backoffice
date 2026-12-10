package com.team1.commercebackoffice.auth.interceptor;

import com.team1.commercebackoffice.auth.constant.SessionConst;
import com.team1.commercebackoffice.common.exception.ErrorCode;
import com.team1.commercebackoffice.common.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // CORS preflight 요청은 세션 검사를 건너뛴다.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionConst.ADMIN_ID) == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        return true;
    }
}
