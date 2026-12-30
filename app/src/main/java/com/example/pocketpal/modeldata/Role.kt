package com.example.pocketpal.modeldata

enum class Role {
    USER, ADMIN;

    companion object {
        fun from(value: String?): Role? = entries.find { it.name == value }
    }
}