package com.abhrp.today.data

class Greeting {
    fun greeting(): String {
        return "Hello, ${Platform().platform}!"
    }
}