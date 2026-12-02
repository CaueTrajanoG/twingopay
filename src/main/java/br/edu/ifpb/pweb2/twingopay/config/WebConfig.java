package br.edu.ifpb.pweb2.twingopay.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final BloqueioInterceptor bloqueioInterceptor;

    public WebConfig(BloqueioInterceptor bloqueioInterceptor) {
        this.bloqueioInterceptor = bloqueioInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(bloqueioInterceptor)
                .excludePathPatterns("/login", "/logout", "/error", "/*.svg", "/*.png", "/favicon.ico");
    }
}