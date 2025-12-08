package com.qwhomes.qwhomeskotlin

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
    fromApplication<QwhomesKotlinApplication>().with(TestcontainersConfiguration::class).run(*args)
}
