package com.qwhomes.qwhomeskotlin.config

import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity

@EnableMethodSecurity
@EnableWebSecurity
@Configuration
class SecurityConfig {


}