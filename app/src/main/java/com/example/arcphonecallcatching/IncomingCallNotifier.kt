package com.example.arcphonecallcatching

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object IncomingCallNotifier {
    private val _incomingNumbers = MutableStateFlow<List<String>>(emptyList())
    val incomingNumbers: StateFlow<List<String>> = _incomingNumbers

    fun notifyNumber(number: String?) {
        number ?: return
        val list = _incomingNumbers.value.toMutableList()
        list.add(0, number)  // новый звонок наверх
        _incomingNumbers.value = list
    }
}