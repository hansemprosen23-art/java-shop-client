package com.javashop.client.net;

import com.javashop.common.net.Request;
import com.javashop.common.net.Response;

import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Properties;

public class SocketClient {
    private static String host = "localhost";
    private static int port = 8888;
    
    static {
        try (InputStream in = SocketClient.class.getClassLoader().getResourceAsStream("client.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                host = props.getProperty("server.host", "localhost");
                port = Integer.parseInt(props.getProperty("server.port", "8888"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Response sendRequest(Request request) {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
            
            out.writeObject(request);
            out.flush();
            
            return (Response) in.readObject();
        } catch (Exception e) {
            // e.printStackTrace();
            return Response.error("Connection error: " + e.getMessage());
        }
    }
}
