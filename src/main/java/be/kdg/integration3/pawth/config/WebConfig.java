package be.kdg.integration3.pawth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/dogs/presets/**")
                .addResourceLocations("classpath:/static/images/dogs/presets/");

        registry.addResourceHandler("/images/dogs/**")
                .addResourceLocations("file:/opt/pawth/uploads/images/dogs/");
    }

}