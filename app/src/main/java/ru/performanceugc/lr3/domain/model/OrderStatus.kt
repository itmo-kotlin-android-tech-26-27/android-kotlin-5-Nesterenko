package ru.performanceugc.lr3.domain.model

enum class OrderStatus(val label: String) {
    IN_PROGRESS("В работе"),
    IN_REVIEW("На согласовании"),
    CHANGES_REQUESTED("На правках"),
    APPROVED("Утверждён"),
}
