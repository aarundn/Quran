package com.example.quran

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import java.lang.reflect.Proxy

fun contextWithPreferences(saved: MutableMap<String, String?> = mutableMapOf()): Context = object : ContextWrapper(null) {
    override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fakePreferences(saved)
}

private fun fakePreferences(saved: MutableMap<String, String?>): SharedPreferences {
    val editor = fake<SharedPreferences.Editor> { proxy, name, args ->
        if (name == "putString") saved[args[0] as String] = args[1] as String?
        if (name == "putString") proxy else null
    }
    return fake { _, name, args -> if (name == "getString") saved[args[0]] ?: args[1] else editor }
}

private inline fun <reified T> fake(crossinline answer: (proxy: Any, name: String, args: Array<Any?>) -> Any?): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { proxy, method, args ->
        answer(proxy, method.name, args ?: emptyArray())
    } as T
