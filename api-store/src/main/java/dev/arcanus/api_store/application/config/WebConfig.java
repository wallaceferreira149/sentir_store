//package dev.arcanus.api_store.application.config;
//
//import dev.arcanus.api_store.legacy.comum.CurrentUserArgumentResolver;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.method.support.HandlerMethodArgumentResolver;
//import org.springframework.web.servlet.config.annotation.CorsRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//import java.util.List;
//
//@Configuration
//public class WebConfig implements WebMvcConfigurer {
//
//    private final List<String> origens;
//
//    public WebConfig(@Value("${app.cors.origens}") String origens) {
//        this.origens = List.of(origens.split(",")).stream().map(String::trim).filter(s -> !s.isEmpty()).toList();
//    }
//
//    @Override
//    public void addCorsMappings(CorsRegistry registry) {
//        registry.addMapping("/api/**")
//                .allowedOrigins(origens.toArray(String[]::new))
//                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
//                .allowedHeaders("*")
//                .exposedHeaders("Location")
//                .allowCredentials(true)
//                .maxAge(3600);
//    }
//
//    @Override
//    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
//        resolvers.add(new CurrentUserArgumentResolver());
//    }
//}
