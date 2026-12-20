package karypov.dolotbek.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminShopBlockInterceptor adminShopBlock;

    public WebConfig(AdminShopBlockInterceptor adminShopBlock) {
        this.adminShopBlock = adminShopBlock;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // эти страницы относятся к магазину
        registry.addInterceptor(adminShopBlock)
                .addPathPatterns("/", "/product/**", "/cart", "/cart/**", "/checkout");
    }
}