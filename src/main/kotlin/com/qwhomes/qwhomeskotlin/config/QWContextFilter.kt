package com.qwhomes.qwhomeskotlin.config

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class QWContextFilter: OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            val authHeader = request.getHeader("Authorization")
            if (authHeader?.startsWith("Bearer ") == true){

            }
        } finally {
            QWContext.clear()
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        return super.shouldNotFilter(request)
    }
}