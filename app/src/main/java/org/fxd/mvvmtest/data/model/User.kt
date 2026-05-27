package org.fxd.mvvmtest.data.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val bio: String = ""
)