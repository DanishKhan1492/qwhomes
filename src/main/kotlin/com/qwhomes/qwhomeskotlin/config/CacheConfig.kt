package com.qwhomes.qwhomeskotlin.config

import com.github.benmanes.caffeine.cache.Caffeine
import io.jsonwebtoken.lang.Objects
import org.springframework.cache.CacheManager
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CacheConfig {

    @Bean
    fun cacheManager(): CacheManager {
        val cacheManager: CaffeineCacheManager = CaffeineCacheManager("jwtBlacklistCache")
        cacheManager.setCaffeine(caffeineBuilder())
        return cacheManager
    }

    fun caffeineBuilder(): Caffeine<Any, Any> {
        return Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(1, java.util.concurrent.TimeUnit.HOURS)
    }
}