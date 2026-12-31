package com.example.c39b.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.c39b.model.UserModel
import com.example.c39b.repo.UserRepo

class UserViewModel(val userRepo: UserRepo) : ViewModel() {
private val _loading = MutableLiveData<Boolean>();
    val loading :MutableLiveData<Boolean> get()= _loading

    private  val _users= MutableLiveData<UserModel?>()
    val users: MutableLiveData<UserModel?> get()= _users

    private  val _allusers= MutableLiveData<List<UserModel>?>()
    val allusers: MutableLiveData<List<UserModel>?> get()= _allusers


    fun login(email: String,password: String,callback:(Boolean, String)-> Unit)
    {
        _loading.postValue(true)
        try {
            userRepo.login(email,password){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
_loading.postValue(false)
        }

    }
    //auth
    fun register(email: String,password: String,callback: (Boolean, String, String) -> Unit)
    {
        _loading.postValue(true)
        try {
            userRepo.register(email,password){
                    success,msg,userID->
                callback(success,msg,userID)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }
    //database
    fun addUserToDatabase(id: String,model: UserModel,callback: (Boolean, String) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.addUserToDatabase(id, model){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }
    fun editprofile(id: String,model: UserModel,callback: (Boolean, String) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.editprofile(id,model){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }
    fun deleteuser(id: String,callback:(Boolean, String)-> Unit){
        _loading.postValue(true)
        try {
            userRepo.deleteuser(id){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }
    fun getUserById(id: String,callback: (Boolean, String, UserModel?) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.getUserById(id){
                    success,msg,user->
                if(success){
                    _users.postValue(user)
                    
                }
            }
        }
        finally {
            _loading.postValue(false)
        }
    }

    fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.getAllUser(){
                    success,msg,user->
                if(success){
                    _allusers.postValue(user)

                }
            }
        }
        finally {
            _loading.postValue(false)
        }
    }
    fun logout(callback: (Boolean, String) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.logout(){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }

    fun forgetPassword(email: String,callback: (Boolean, String) -> Unit){
        _loading.postValue(true)
        try {
            userRepo.forgetPassword(email){
                    success,msg->
                callback(success,msg)
            }
        }
        finally {
            _loading.postValue(false)
        }
    }




}