package com.solus.finalprojectsocialmedia.config;

import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.SpringAnnotationScanner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class SocketIOConfig {
    @Value("${socketIoHost}")
    private String host;
    @Value("${socketIoPort}")
    private Integer port;

    @Bean
    public SocketIOServer socketIoServer () {
        Configuration config = new Configuration();
        config.setHostname(host);
        config.setPort(port);

        config.setAllowHeaders("*");
        config.setOrigin("*");

        return new SocketIOServer(config);
    }

    @Bean
    public SpringAnnotationScanner springAnnotationScanner(SocketIOServer socketServer) {
        return new SpringAnnotationScanner(socketServer);
    }



}
