package client.net;

public class ClientSocket {
    // 当前项目先使用 Swing 客户端直连 MySQL，保证课设功能稳定可演示
    // 如果后续要升级标准 C/S，可以在这里封装 Socket 连接、发送请求、接收响应
    private String host = "127.0.0.1";
    private int port = 8888;

    public ClientSocket() {
    }

    public ClientSocket(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
