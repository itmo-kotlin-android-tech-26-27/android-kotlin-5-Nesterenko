package ru.performanceugc.lr3.domain.model

enum class OrderMessageKind(val label: String?) {
    TEXT(null),
    SUBMISSION("Работа на согласовании"),
    APPROVAL("Работа утверждена"),
    REVISION("Запрошены правки"),
}
