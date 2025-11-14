package com.manish.webviewdemo.extension


fun String.cleanFileName(): String {
    val parts = this.split(".")
    if (parts.size <= 2) return this // no duplicate extension

    val last = parts.last()               // extension
    val secondLast = parts[parts.size - 2]

    return if (secondLast.equals(last, ignoreCase = true)) {
        // remove duplicated extension
        parts.dropLast(1).joinToString(".")
    } else {
        this
    }
}