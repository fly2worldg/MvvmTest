package org.fxd.mvvmtest.data

import kotlinx.coroutines.delay
import org.fxd.mvvmtest.data.model.User

class UserRepository {

    // 模拟网络请求
    suspend fun fetchUser(userId: String): User {
        delay(1500) // 模拟网络延迟
        return User(
            id = userId,
            name = "张三",
            email = "zhangsan@example.com",
            avatarUrl = "https://example.com/avatar.jpg",
            bio = "Android 开发者，热爱 Compose"
        )
    }

    // 模拟更新操作
    suspend fun updateBio(userId: String, newBio: String): Boolean {
        delay(800)
        return true // 模拟成功
    }
}