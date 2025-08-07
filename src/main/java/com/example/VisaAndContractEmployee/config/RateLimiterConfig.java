
/**
 *
 * @author stl_sdd_phonesavanh
 */
package com.example.VisaAndContractEmployee.config;

import com.example.VisaAndContractEmployee.ratelimiter.IpRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimiterConfig {

    @Bean
    public IpRateLimiter ipRateLimiter() {
        return new IpRateLimiter(5, 10_000);
    }
}
