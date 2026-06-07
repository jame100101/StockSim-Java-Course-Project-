package client.net;

public class Session {
    // 保存当前登录用户，后续如果接 Socket 服务端，可以直接从这里取用户信息
    private static String username;
    private static String role;

    public static String getUsername() {
        return username;
    }

    public static void setUsername(String username) {
        Session.username = username;
    }

    public static String getRole() {
        return role;
    }

    public static void setRole(String role) {
        Session.role = role;
    }

    public static void clear() {
        username = null;
        role = null;
    }
}
