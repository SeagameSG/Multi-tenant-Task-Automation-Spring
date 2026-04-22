package com.project.rmtae.rmtask_automation_engine.config;

import com.project.rmtae.rmtask_automation_engine.service.RedisDispatchSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {

    @Bean
    @ConditionalOnProperty(name = "app.dispatch.redis-enabled", havingValue = "true")
    RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory,
                                                                RedisDispatchSubscriber subscriber,
                                                                @Value("${app.dispatch.redis-topic:automation.jobs}") String topicName) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(subscriber, new ChannelTopic(topicName));
        return container;
    }
}

