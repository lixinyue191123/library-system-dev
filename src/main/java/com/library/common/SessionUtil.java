package com.library.common;

import jakarta.servlet.http.HttpSession;

/**
 * 登录会话存取工具。
 * session 中存放：
 *   LOGIN_ID    当前用户/管理员 ID
 *   LOGIN_NAME  显示名
 *   ROLE        reader / admin
 */
public final class SessionUtil {

    public static final String LOGIN_ID = "loginId";
    public static final String LOGIN_NAME = "loginName";
    public static final String ROLE = "role";

    public static final String ROLE_READER = "reader";
    public static final String ROLE_ADMIN = "admin";

    private SessionUtil() {
    }

    public static void setLogin(HttpSession session, Long id, String name, String role) {
        session.setAttribute(LOGIN_ID, id);
        session.setAttribute(LOGIN_NAME, name);
        session.setAttribute(ROLE, role);
    }

    public static Long getLoginId(HttpSession session) {
        Object id = session.getAttribute(LOGIN_ID);
        return id == null ? null : (Long) id;
    }

    public static String getLoginName(HttpSession session) {
        Object name = session.getAttribute(LOGIN_NAME);
        return name == null ? null : (String) name;
    }

    public static String getRole(HttpSession session) {
        Object role = session.getAttribute(ROLE);
        return role == null ? null : (String) role;
    }

    public static boolean isLogin(HttpSession session) {
        return getLoginId(session) != null;
    }

    public static boolean isAdmin(HttpSession session) {
        return ROLE_ADMIN.equals(getRole(session));
    }

    public static void logout(HttpSession session) {
        session.removeAttribute(LOGIN_ID);
        session.removeAttribute(LOGIN_NAME);
        session.removeAttribute(ROLE);
        session.invalidate();
    }
}
