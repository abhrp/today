package com.abhrp.today

class Greeting {
    fun greeting(): String {
        return "Hello, ${Platform().platform}!"
    }
}