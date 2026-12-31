package com.example.c39b.repo

import com.example.c39b.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

val auth: FirebaseAuth = FirebaseAuth.getInstance()

val database: FirebaseDatabase= FirebaseDatabase.getInstance()

val ref: DatabaseReference = database.getReference("users");

class UserRepoImpl : UserRepo{
    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
       auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
           if (task.isSuccessful) {
               val userId = auth.currentUser?.uid
               if (userId != null) {
                   ref.child(userId).child("password").setValue(password).addOnCompleteListener {
                       callback(true, "Login successfully")
                   }
               } else {
                   callback(true, "Login successfully")
               }
           } else {
               callback(false, "${task.exception?.message ?: task.exception}")
           }
       }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener {
            if(it.isSuccessful){
                callback(true,"Registered successfully","${auth.currentUser?.uid}")
            }
            else{
                callback(false,"${it.exception}","")
            }
        }    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful){
                callback(true,"User added successfully")
            }
            else{
                callback(false,"${it.exception}")
            }
        }
    }

    override fun editprofile(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful){
                callback(true,"Profile updated successfully")
            }
            else{
                callback(false,"${it.exception}")
            }
        }
    }

    override fun deleteuser(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener {
            if(it.isSuccessful){
                callback(true,"User deleted successfully")
            }
            else{
                callback(false,"${it.exception}")
            }
        }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
       ref.child(id).addValueEventListener(object : ValueEventListener {
           override fun onDataChange(snapshot: DataSnapshot) {
               if(snapshot.exists()){
                   val users= snapshot.getValue(UserModel::class.java)

                   if(users != null){
                       callback(true,"Data fetched",users)
                   }
               }
           }

           override fun onCancelled(error: DatabaseError) {
               callback(false,error.message,null)
           }
       })
    }

    override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()){
                    var _allUsers = mutableListOf<UserModel>()

                    for(data in snapshot.children){
                        val users = data.getValue(UserModel::class.java)
                        if (users != null){
                            _allUsers.add(users)
                        }
                        callback(true,"Fetched",_allUsers)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }



    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
auth.signOut();
            callback(true,"Logout successful")
        }
        catch (e: Exception){
            callback(false,"${e.message}")

        }
    }

    override fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener {
            if(it.isSuccessful){
                callback(true,"Email sent to $email")
            }
            else{
                callback(false,"${it.exception}")

            }
        }
    }
}