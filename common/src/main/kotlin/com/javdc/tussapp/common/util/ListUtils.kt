package com.javdc.tussapp.common.util

fun <T> Iterable<T>.areAllTheSame(): Boolean =
    this.distinct().size == 1
