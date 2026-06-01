package unam.mx.repository

import kotlinx.coroutines.flow.Flow
import unam.mx.database.UserDao
import unam.mx.database.UserEntity

class UserRepository(private val userDao: UserDao) {
    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }
    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }
    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }
    suspend fun deleteAllUsers(){
        userDao.deleteAllUsers()
    }
}