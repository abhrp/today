package com.abhrp.today.cache

class Greeting {
    fun greeting(): String {
        return "Hello, ${Platform().platform}!"
    }
}